package com.mycompany.projectfinal;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Date;

class BookCopiesTest {

    private Book book;

    @BeforeEach
    void setUp() {
        book = new Book(
                "ISBN101",
                "Java Programming",
                "James Gosling",
                Book.BookGenre.SCIENCE,
                new Date(),
                5
        );
    }

    @Test
    void testInitialCopies() {
        assertEquals(5, book.getTotalCopies());
        assertEquals(5, book.getAvailableCopies());
        assertEquals(0, book.getBorrowedCopies());
        assertTrue(book.isAvailable());
    }

    @Test
    void testBorrowOneCopy() {
        book.borrowCopy();

        assertEquals(4, book.getAvailableCopies());
        assertEquals(1, book.getBorrowedCopies());
        assertTrue(book.isAvailable());
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3, 4, 5})
    void testBorrowMultipleCopies(int numberOfCopies) {

        for (int i = 0; i < numberOfCopies; i++) {
            book.borrowCopy();
        }

        assertEquals(5 - numberOfCopies,
                book.getAvailableCopies());

        assertEquals(numberOfCopies,
                book.getBorrowedCopies());
    }

    @Test
    void testBorrowWhenNoCopiesAvailable() {

        for (int i = 0; i < 5; i++) {
            book.borrowCopy();
        }

        book.borrowCopy();

        assertEquals(0, book.getAvailableCopies());
        assertFalse(book.isAvailable());
    }

    @Test
    void testReturnOneCopy() {

        book.borrowCopy();
        book.returnCopy();

        assertEquals(5, book.getAvailableCopies());
        assertEquals(0, book.getBorrowedCopies());
    }

    @Test
    void testCannotReturnMoreThanTotalCopies() {

        book.returnCopy();

        assertEquals(5, book.getAvailableCopies());
    }

    @Test
    void testIncreaseTotalCopiesWhileSomeAreBorrowed() {

        book.borrowCopy();
        book.borrowCopy();

        book.setTotalCopies(7);

        assertEquals(7, book.getTotalCopies());
        assertEquals(5, book.getAvailableCopies());
        assertEquals(2, book.getBorrowedCopies());
    }

    @Test
    void testDecreaseTotalCopiesWhileSomeAreBorrowed() {

        book.borrowCopy();
        book.borrowCopy();

        book.setTotalCopies(3);

        assertEquals(3, book.getTotalCopies());
        assertEquals(1, book.getAvailableCopies());
        assertEquals(2, book.getBorrowedCopies());
    }
}
