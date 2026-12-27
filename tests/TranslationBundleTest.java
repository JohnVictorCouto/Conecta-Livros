package util;

import org.junit.jupiter.api.Test;
import view.ComponenteUI;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TranslationBundleTest {
    private static final Pattern PLACEHOLDER = Pattern.compile("\\{\\d+}");
    private static final List<Locale> SUPPORTED_LOCALES = List.of(
        Locale.forLanguageTag("pt-BR"),
        Locale.forLanguageTag("en-US"),
        Locale.forLanguageTag("es-ES"),
        Locale.forLanguageTag("fr-FR"),
        Locale.forLanguageTag("ja-JP")
    );

    private static final List<String> REQUIRED_KEYS = List.of(
        "nav.borrowers", "nav.reservations", "nav.admin_accounts",
        "borrowers.title", "borrowers.load_error", "reservations.title",
        "reservations.status.aguardando", "reservations.status.disponivel",
        "admin_accounts.title", "admin_accounts.load_error", "audit.title",
        "dashboard.reservations_waiting", "dashboard.upcoming_returns",
        "books_form.search_error_detail",
        "state.borrowed", "state.unavailable",
        "auth.login.subtitle", "auth.signup.subtitle", "auth.verification.subtitle",
        "auth.verify_code", "auth.forgot_password", "auth.reset.email_title",
        "auth.reset.email_subtitle", "auth.reset.generic_message", "auth.reset.send_code",
        "auth.reset.complete_title", "auth.reset.complete_subtitle", "auth.reset.code_label",
        "auth.reset.complete", "auth.reset.success",
        "work.type_label", "work.type_book", "work.type_article", "work.doi_placeholder",
        "search.doi_value"
    );

    @Test
    void allSupportedLocalesContainEveryAdministrativeAndApiTranslation() {
        for (Locale locale : SUPPORTED_LOCALES) {
            ResourceBundle bundle = ResourceBundle.getBundle(
                "bundles.messages", locale,
                ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES));
            for (String key : REQUIRED_KEYS) {
                try {
                    assertFalse(bundle.getString(key).isBlank(), locale + " has an empty translation: " + key);
                } catch (MissingResourceException ex) {
                    throw new AssertionError(locale + " is missing translation: " + key, ex);
                }
            }
        }
    }

    @Test
    void allBundlesHaveExactlyTheSameKeysAndPlaceholders() throws IOException {
        List<Path> files;
        try (Stream<Path> paths = Files.list(Path.of("bundles"))) {
            files = paths.filter(path -> path.getFileName().toString().startsWith("messages_"))
                .filter(path -> path.toString().endsWith(".properties"))
                .sorted()
                .toList();
        }
        assertEquals(5, files.size());

        Set<String> referenceKeys = null;
        for (Path file : files) {
            Set<String> keys = keys(file);
            if (referenceKeys == null) {
                referenceKeys = keys;
            } else {
                assertEquals(referenceKeys, keys, file + " must contain exactly the reference keys");
            }
            for (String line : Files.readAllLines(file)) {
                if (line.isBlank() || line.startsWith("#") || !line.contains("=")) continue;
                String key = line.substring(0, line.indexOf('='));
                String referenceValue = Files.readAllLines(files.get(0)).stream()
                    .filter(referenceLine -> referenceLine.startsWith(key + "="))
                    .findFirst()
                    .orElse("");
                assertEquals(placeholders(referenceValue), placeholders(line),
                    file + " has mismatched placeholders for " + key);
            }
        }
    }

    @Test
    void bundlesHaveNoDuplicateOrEmptyValues() throws IOException {
        try (Stream<Path> paths = Files.list(Path.of("bundles"))) {
            List<Path> files = paths.filter(path -> path.getFileName().toString().startsWith("messages_"))
                .filter(path -> path.toString().endsWith(".properties"))
                .toList();
            for (Path file : files) {
                Set<String> seen = new HashSet<>();
                for (String line : Files.readAllLines(file)) {
                    if (line.isBlank() || line.startsWith("#")) continue;
                    assertTrue(line.contains("="), file + " contains a malformed line: " + line);
                    String key = line.substring(0, line.indexOf('='));
                    String value = line.substring(line.indexOf('=') + 1);
                    assertTrue(seen.add(key), file + " contains duplicate key: " + key);
                    assertFalse(value.isBlank(), file + " contains an empty value for " + key);
                }
            }
        }
    }

    @Test
    void formatsDatesAndTimesByActiveLocale() {
        Tradutor.definirIdioma(Locale.forLanguageTag("pt-BR"));
        assertFalse(Tradutor.formatarData(LocalDate.of(2026, 12, 26)).isBlank());
        assertFalse(Tradutor.formatarHora(LocalTime.of(22, 30)).isBlank());
        assertFalse(Tradutor.formatarDataHora(
            LocalDateTime.of(2026, 12, 26, 22, 30)).isBlank());
    }

    @Test
    void truncatesLongLabelsAndPreservesCompleteText() {
        String complete = "Um título bibliográfico extremamente longo";
        String truncated = ComponenteUI.truncar(complete, 20);

        assertTrue(truncated.length() <= 20);
        assertTrue(truncated.endsWith("…"));
        assertEquals("", ComponenteUI.truncar(null, 20));
        assertEquals("Curto", ComponenteUI.truncar(" Curto ", 20));
    }

    private static Set<String> keys(Path file) throws IOException {
        Set<String> keys = new HashSet<>();
        for (String line : Files.readAllLines(file)) {
            if (!line.isBlank() && !line.startsWith("#") && line.contains("=")) {
                keys.add(line.substring(0, line.indexOf('=')));
            }
        }
        return keys;
    }

    private static Set<String> placeholders(String line) {
        Set<String> placeholders = new HashSet<>();
        Matcher matcher = PLACEHOLDER.matcher(line);
        while (matcher.find()) placeholders.add(matcher.group());
        return placeholders;
    }
}
