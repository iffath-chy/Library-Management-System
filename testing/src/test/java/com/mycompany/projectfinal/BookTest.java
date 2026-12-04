
package org.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class BookTest {

    Book book;

    @BeforeEach
    void setUp() {
        book = new Book(
                "101",
                "Java Programming",
                "James Gosling",
                Book.BookGenre.SCIENCE,
                new Date(),
                5
        );
    }

    // ASSERTIONS

    @Test
    void testBookCreation() {
        assertAll(
                () -> assertEquals("101", book.getIsbn()),
                () -> assertEquals("Java Programming", book.getTitle()),
                () -> assertEquals("James Gosling", book.getAuthor()),
                () -> assertEquals(Book.BookGenre.SCIENCE, book.getGenre()),
                () -> assertEquals(5, book.getTotalCopies()),
                () -> assertEquals(5, book.getAvailableCopies()),
                () -> assertNotNull(book.getPublicationDate())
        );
    }

    @Test
    void testSetters() {
        book.setTitle("Python Programming");
        book.setAuthor("John Smith");

        assertEquals("Python Programming", book.getTitle());
        assertEquals("John Smith", book.getAuthor());
        assertNotEquals("Java Programming", book.getTitle());
    }

    @Test
    void testBorrowCopy() {
        book.borrowCopy();

        assertEquals(4, book.getAvailableCopies());
        assertTrue(book.getAvailableCopies() > 0);
    }

    @Test
    void testReturnCopy() {
        book.borrowCopy();
        book.returnCopy();

        assertEquals(5, book.getAvailableCopies());
    }

    @Test
    void testBorrowWhenNoCopiesAvailable() {
        book.setAvailableCopies(0);

        assertDoesNotThrow(() -> book.borrowCopy());
        assertEquals(0, book.getAvailableCopies());
    }

    @Test
    void testReturnWhenAllCopiesAvailable() {
        book.setAvailableCopies(5);

        book.returnCopy();

        assertEquals(5, book.getAvailableCopies());
    }

    // PARAMETERIZED TESTING - VALUE SOURCE

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3, 5})
    void testBorrowDifferentCopies(int copies) {

        book.setTotalCopies(copies);
        book.borrowCopy();

        assertEquals(copies - 1, book.getAvailableCopies());
    }

    // PARAMETERIZED TESTING - CSV SOURCE

    @ParameterizedTest
    @CsvSource({
            "1, 0",
            "2, 1",
            "3, 2",
            "5, 4"
    })
    void testBorrowWithDifferentValues(int total, int expected) {

        book.setTotalCopies(total);
        book.borrowCopy();

        assertEquals(expected, book.getAvailableCopies());
    }
}
