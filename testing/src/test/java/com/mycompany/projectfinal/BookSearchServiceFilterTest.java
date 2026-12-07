package com.mycompany.projectfinal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BookSearchServiceFilterTest {

    private BookSearchService service;

    private Book book1;
    private Book book2;
    private Book book3;

    @BeforeEach
    void setUp() {

        book1 = new Book(
                "ISBN101", "Java Programming",
                "James Gosling",
                Book.BookGenre.SCIENCE,
                new Date(), 3
        );

        book2 = new Book(
                "ISBN102", "Python Basics",
                "Guido Rossum",
                Book.BookGenre.SCIENCE,
                new Date(), 2
        );

        book3 = new Book(
                "ISBN103", "History of Bangladesh",
                "Rahim Ahmed",
                Book.BookGenre.HISTORY,
                new Date(), 2
        );

        // Make book2 unavailable
        book2.borrowCopy();
        book2.borrowCopy();

        List<Book> books = Arrays.asList(
                book1, book2, book3
        );

        service = new BookSearchService(books);
    }

    @ParameterizedTest
    @CsvSource({
            "Java, 1",
            "Gosling, 1",
            "ISBN102, 1",
            "python, 1",
            "History, 1",
            "unknown, 0"
    })
    void testFilterByKeyword(String keyword, int expected) {

        List<Book> result =
                service.filter(keyword, null, false);

        assertEquals(expected, result.size());
    }

    @Test
    void testFilterWithBlankKeyword() {

        List<Book> result =
                service.filter("", null, false);

        assertEquals(3, result.size());
    }

    @Test
    void testFilterWithNullKeyword() {

        List<Book> result =
                service.filter(null, null, false);

        assertEquals(3, result.size());
    }

    @Test
    void testFilterByGenre() {

        List<Book> result =
                service.filter(
                        null,
                        Book.BookGenre.SCIENCE,
                        false
                );

        assertEquals(2, result.size());

        assertTrue(result.contains(book1));
        assertTrue(result.contains(book2));
    }

    @Test
    void testFilterAvailableBooksOnly() {

        List<Book> result =
                service.filter(null, null, true);

        assertEquals(2, result.size());

        assertFalse(result.contains(book2));
    }

    @Test
    void testCombineAllFilters() {

        List<Book> result =
                service.filter(
                        "java",
                        Book.BookGenre.SCIENCE,
                        true
                );

        assertEquals(1, result.size());
        assertEquals("ISBN101",
                result.get(0).getIsbn());
    }

    @Test
    void testNoBookMatchesAllFilters() {

        List<Book> result =
                service.filter(
                        "python",
                        Book.BookGenre.HISTORY,
                        true
                );

        assertTrue(result.isEmpty());
    }

    @Test
    void testNullGenreReturnsAllMatchingGenres() {

        List<Book> result =
                service.filter(
                        null,
                        null,
                        false
                );

        assertEquals(3, result.size());
    }
}
