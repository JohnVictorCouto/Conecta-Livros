package util;

import model.Livro;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class CrossrefClientTest {
    @Test
    void normalizesDoiValues() {
        assertEquals("10.1234/example", CrossrefClient.normalizarDOI("https://doi.org/10.1234/example"));
        assertEquals("10.1234/example", CrossrefClient.normalizarDOI("doi:10.1234/example"));
        assertEquals("10.1234/example", CrossrefClient.normalizarDOI("10.1234/example"));
        assertEquals("10.66221/cekc1r93",
            CrossrefClient.normalizarDOI("https://dx.doi.org/10.66221/cekc1r93"));
        assertEquals("", CrossrefClient.normalizarDOI(null));
        assertEquals(true, CrossrefClient.isDOI("https://doi.org/10.66221/cekc1r93"));
        assertEquals(true, CrossrefClient.isDOI("10.66221/cekc1r93"));
        assertEquals(false, CrossrefClient.isDOI("9780306406157"));
    }

    @Test
    void parsesCrossrefWorkMetadata() {
        Map<String, Object> work = Map.of(
            "title", java.util.List.of("Crossref Book"),
            "publisher", "Academic Press",
            "language", "en",
            "subject", java.util.List.of("Computer Science"),
            "author", java.util.List.of(Map.of("given", "Ada", "family", "Lovelace")),
            "published-print", Map.of("date-parts", java.util.List.of(
                java.util.List.of(2024, 3, 15))));

        Livro book = CrossrefClient.parseWork(work, "9781234567890");

        assertEquals("Crossref Book", book.getTitle());
        assertEquals("Ada Lovelace", book.getAuthors());
        assertEquals("Academic Press", book.getEditoraCatalogo());
        assertEquals("Inglês", book.getIdioma());
        assertEquals("Computer Science", book.getGeneroCatalogo());
        assertEquals(2024, book.getPublishYear());
        assertEquals("9781234567890", book.getIsbn());
    }

    @Test
    void rejectsWorkWithoutTitle() {
        assertNull(CrossrefClient.parseWork(Map.of("publisher", "Unknown"), "9781234567890"));
    }

    @Test
    void removesHtmlMarkupFromCrossrefTitle() {
        Map<String, Object> work = Map.of(
            "title", java.util.List.of("&lt;b&gt;MODELAGEM NUMÉRICA &amp; ANÁLISE&lt;/b&gt;"));

        Livro book = CrossrefClient.parseWork(work, "");

        assertEquals("MODELAGEM NUMÉRICA & ANÁLISE", book.getTitle());
    }
}
