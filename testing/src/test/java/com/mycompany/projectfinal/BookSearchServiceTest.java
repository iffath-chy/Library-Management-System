package com.mycompany.projectfinal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.EmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
        import static org.mockito.Mockito.*;

public class BookSearchServiceTest {
    
    @ParameterizedTest
    @CsvSource({
            "harry, 1",
            "HARRY, 1",
            "potter, 1",
            "rowling, 1",
            "tolkien, 1",
            "unknown, 0"
    })
    void testSearchByKeyword(String keyword, int expectedCount) {

        Book book1 = mock(Book.class);
        when(book1.getTitle()).thenReturn("Harry Potter");
        when(book1.getAuthor()).thenReturn("J.K. Rowling");

        Book book2 = mock(Book.class);
        when(book2.getTitle()).thenReturn("The Hobbit");
        when(book2.getAuthor()).thenReturn("J.R.R. Tolkien");

        BookSearchService service =
                new BookSearchService(List.of(book1, book2));

        List<Book> result = service.searchByKeyword(keyword);

        assertEquals(expectedCount, result.size());
    }

    // 2. PARAMETERIZED TESTING: NULL AND EMPTY KEYWORDS
    @ParameterizedTest
    @NullSource
    @EmptySource
    @ValueSource(strings = {" ", "   "})
    void testSearchByEmptyKeyword(String keyword) {

        BookSearchService service =
                new BookSearchService(List.of());

        List<Book> result = service.searchByKeyword(keyword);

        assertTrue(result.isEmpty());
    }

    // 3. ASSERTION TESTING + MOCKITO: SEARCH BY GENRE
    @Test
    void testSearchByGenre() {

        Book.BookGenre genre = Book.BookGenre.values()[0];

        Book book1 = mock(Book.class);
        when(book1.getGenre()).thenReturn(genre);

        Book book2 = mock(Book.class);
        when(book2.getGenre()).thenReturn(null);

        BookSearchService service =
                new BookSearchService(List.of(book1, book2));

        List<Book> result = service.searchByGenre(genre);

        assertEquals(1, result.size());
        assertEquals(book1, result.get(0));
    }

    // 4. ASSERTION TESTING: NULL GENRE
    @Test
    void testSearchByNullGenre() {

        BookSearchService service =
                new BookSearchService(List.of());

        List<Book> result = service.searchByGenre(null);

        assertTrue(result.isEmpty());
    }

    // 5. MOCKITO VERIFICATION
    @Test
    void testMockitoVerification() {

        Book book = mock(Book.class);

        when(book.getTitle()).thenReturn("Clean Code");
        when(book.getAuthor()).thenReturn("Robert Martin");

        BookSearchService service =
                new BookSearchService(List.of(book));

        List<Book> result = service.searchByKeyword("clean");

        assertEquals(1, result.size());

        verify(book).getTitle();
    }
}
