package util;

import model.Livro;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class CrossrefClient {
    private static final String API_URL = "https://api.crossref.org";
    private static final int TIMEOUT_MILLIS = 8000;
    private static final int MAX_RESPONSE_CHARS = 1_000_000;

    private CrossrefClient() {}

    public static Livro buscarPorISBN(String isbn) throws IOException {
        String clean = IsbnUtils.clean(isbn);
        if (clean.isEmpty()) return null;
        String url = API_URL + "/works?filter=isbn:" + encode(clean) + "&rows=5";
        Map<?, ?> root = requisitar(url);
        Map<?, ?> message = asObject(root.get("message"));
        List<?> items = asArray(message.get("items"));
        if (items == null) return null;
        for (Object item : items) {
            Livro book = parseWork(asObject(item), clean);
            if (book != null) return book;
        }
        return null;
    }

    public static Livro buscarPorDOI(String doi) throws IOException {
        String clean = normalizarDOI(doi);
        if (clean.isEmpty()) return null;
        Map<?, ?> root;
        try {
            root = requisitar(API_URL + "/works/" + encodeDOI(clean));
        } catch (CrossrefHttpException ex) {
            if (ex.statusCode == 404) return null;
            throw ex;
        }
        Livro book = parseWork(asObject(asObject(root).get("message")), clean);
        if (book != null) book.setIsbn("");
        return book;
    }

    static Livro parseWork(Map<?, ?> work, String fallbackIsbn) {
        if (work == null) return null;
        String title = primeiroTexto(asArray(work.get("title")));
        if (title == null) title = primeiroTexto(asArray(work.get("subtitle")));
        if (title == null) return null;
        title = limparHtml(title);

        Livro book = new Livro();
        book.setIsbn(fallbackIsbn == null ? "" : fallbackIsbn);
        book.setTitle(title);
        book.setAuthors(joinAuthors(asArray(work.get("author"))));
        book.setEditoraCatalogo(string(work.get("publisher")));
        book.setGeneroCatalogo(primeiroTexto(asArray(work.get("subject"))));
        book.setIdioma(mapLanguage(string(work.get("language"))));

        int year = publishedYear(work);
        if (year > 0) book.setPublishYear(year);
        return book;
    }

    static Livro parseResponse(String response, String isbn) throws IOException {
        Object parsed;
        try {
            parsed = new GoogleBooksClient.JsonParser(response).parse();
        } catch (IllegalArgumentException ex) {
            throw new IOException("Resposta inválida da Crossref.", ex);
        }
        Map<?, ?> root = asObject(parsed);
        Map<?, ?> message = asObject(root.get("message"));
        List<?> items = asArray(message.get("items"));
        if (items == null) return null;
        for (Object item : items) {
            Livro book = parseWork(asObject(item), isbn);
            if (book != null) return book;
        }
        return null;
    }

    private static Map<?, ?> requisitar(String url) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) URI.create(url).toURL().openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(TIMEOUT_MILLIS);
        connection.setReadTimeout(TIMEOUT_MILLIS);
        connection.setRequestProperty("Accept", "application/json");
        connection.setRequestProperty("User-Agent",
            "ConectaLivros/1.0 (https://example.org; mailto:contato@example.org)");
        try {
            int status = connection.getResponseCode();
            InputStream stream = status >= 200 && status < 300
                ? connection.getInputStream() : connection.getErrorStream();
            String response = stream == null ? "" : lerResposta(stream);
            if (status < 200 || status >= 300) {
                throw new CrossrefHttpException(status,
                    "Crossref retornou HTTP " + status + ".");
            }
            try {
                return asObject(new GoogleBooksClient.JsonParser(response).parse());
            } catch (IllegalArgumentException ex) {
                throw new IOException("Resposta inválida da Crossref.", ex);
            }
        } finally {
            connection.disconnect();
        }
    }

    private static String lerResposta(InputStream stream) throws IOException {
        StringBuilder response = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            char[] buffer = new char[4096];
            int count;
            while ((count = reader.read(buffer)) != -1) {
                if (response.length() + count > MAX_RESPONSE_CHARS) {
                    throw new IOException("Resposta da Crossref excedeu o limite permitido.");
                }
                response.append(buffer, 0, count);
            }
        }
        return response.toString();
    }

    private static int publishedYear(Map<?, ?> work) {
        Map<?, ?> published = asObject(work.get("published"));
        List<?> dateParts = asArray(asObject(published).get("date-parts"));
        if (dateParts == null) published = asObject(work.get("published-print"));
        dateParts = asArray(asObject(published).get("date-parts"));
        if (dateParts == null) published = asObject(work.get("published-online"));
        dateParts = asArray(asObject(published).get("date-parts"));
        if (dateParts == null || dateParts.isEmpty()) return 0;
        List<?> first = asArray(dateParts.get(0));
        if (first == null || first.isEmpty() || !(first.get(0) instanceof Number)) return 0;
        return ((Number) first.get(0)).intValue();
    }

    private static String joinAuthors(List<?> authors) {
        if (authors == null || authors.isEmpty()) return null;
        List<String> names = new ArrayList<>();
        for (Object value : authors) {
            Map<?, ?> author = asObject(value);
            String given = string(author.get("given"));
            String family = string(author.get("family"));
            String name = family;
            if (given != null && family != null) name = given + " " + family;
            else if (given != null) name = given;
            if (name != null && !name.isBlank()) names.add(name);
        }
        return names.isEmpty() ? null : String.join(", ", names);
    }

    public static String normalizarDOI(String doi) {
        if (doi == null) return "";
        String value = doi.trim();
        value = value.replaceFirst("(?i)^https?://(dx\\.)?doi\\.org/", "");
        value = value.replaceFirst("(?i)^doi:\\s*", "");
        return value.trim();
    }

    public static boolean isDOI(String value) {
        if (value == null) return false;
        String doi = normalizarDOI(value);
        return doi.matches("^10\\.\\d{4,9}/\\S+$");
    }

    private static String mapLanguage(String language) {
        if (language == null) return null;
        return switch (language.toLowerCase(Locale.ROOT)) {
            case "pt", "pt-br" -> "Português";
            case "en", "en-us" -> "Inglês";
            case "es", "es-es" -> "Espanhol";
            case "fr", "fr-fr" -> "Francês";
            case "ja", "ja-jp" -> "Japonês";
            default -> language;
        };
    }

    private static String primeiroTexto(List<?> values) {
        if (values == null) return null;
        for (Object value : values) {
            if (value instanceof String text && !text.isBlank()) return text.trim();
        }
        return null;
    }

    private static String encode(String value) {
        return java.net.URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private static String encodeDOI(String doi) {
        String[] segments = doi.split("/", -1);
        StringBuilder encoded = new StringBuilder();
        for (int i = 0; i < segments.length; i++) {
            if (i > 0) encoded.append('/');
            encoded.append(java.net.URLEncoder.encode(segments[i], StandardCharsets.UTF_8)
                .replace("+", "%20"));
        }
        return encoded.toString();
    }

    private static String limparHtml(String value) {
        String texto = value
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&amp;", "&")
            .replace("&#39;", "'")
            .replace("&quot;", "\"");
        texto = texto.replaceAll("<[^>]*>", "");
        return texto.replaceAll("\\s+", " ").trim();
    }

    private static String string(Object value) {
        return value instanceof String text ? text : null;
    }

    private static Map<?, ?> asObject(Object value) {
        return value instanceof Map<?, ?> map ? map : Map.of();
    }

    private static List<?> asArray(Object value) {
        return value instanceof List<?> list ? list : null;
    }

    private static final class CrossrefHttpException extends IOException {
        private final int statusCode;

        private CrossrefHttpException(int statusCode, String message) {
            super(message);
            this.statusCode = statusCode;
        }
    }
}
