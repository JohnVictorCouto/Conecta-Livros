package util;

import model.Livro;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GoogleBooksClientTest {
    private static final String ISBN = "9780306406157";

    @Test
    void parsesGoogleBooksResponseOnlyWhenIsbnMatches() throws Exception {
        String response = "{\"items\":[{\"volumeInfo\":{"
            + "\"title\":\"Book title\",\"authors\":[\"Writer One\",\"Writer Two\"],"
            + "\"publisher\":\"Publisher\",\"publishedDate\":\"2020-05-01\","
            + "\"language\":\"en\",\"industryIdentifiers\":["
            + "{\"type\":\"ISBN_13\",\"identifier\":\"978-0-306-40615-7\"}],"
            + "\"imageLinks\":{\"thumbnail\":\"http://example.test/cover.jpg\"}}}]}";

        Livro book = GoogleBooksClient.parseResponse(response, ISBN);

        assertEquals("Book title", book.getTitle());
        assertEquals("Writer One, Writer Two", book.getAuthors());
        assertEquals("Publisher", book.getEditoraCatalogo());
        assertEquals(2020, book.getPublishYear());
        assertEquals("Inglês", book.getIdioma());
        assertEquals("https://example.test/cover.jpg", book.getCover());
    }

    @Test
    void ignoresGoogleBooksResultsForDifferentIsbn() throws Exception {
        String response = "{\"items\":[{\"volumeInfo\":{\"title\":\"Wrong book\","
            + "\"industryIdentifiers\":[{\"type\":\"ISBN_13\",\"identifier\":\"9780306406158\"}]}}]}";

        assertNull(GoogleBooksClient.parseResponse(response, ISBN));
    }

    @Test
    void parsesOpenLibraryMetadataAndRejectsMalformedJson() throws Exception {
        String response = "{\"title\":\"Open Library title\",\"publish_date\":\"1998\","
            + "\"publishers\":[\"Example Press\"],\"subjects\":[\"History\"],"
            + "\"languages\":[{\"key\":\"/languages/eng\"}],\"covers\":[123]}";

        Livro book = GoogleBooksClient.parseOpenLibraryResponse(response, ISBN);

        assertEquals("Open Library title", book.getTitle());
        assertEquals("Example Press", book.getEditoraCatalogo());
        assertEquals("History", book.getGeneroCatalogo());
        assertEquals(1998, book.getPublishYear());
        assertEquals("Inglês", book.getIdioma());
        assertEquals("https://covers.openlibrary.org/b/id/123-M.jpg", book.getCover());
        assertThrows(java.io.IOException.class,
            () -> GoogleBooksClient.parseOpenLibraryResponse("{invalid", ISBN));
    }
}
