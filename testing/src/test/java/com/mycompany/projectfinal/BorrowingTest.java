package com.mycompany.projectfinal;

import org.junit.jupiter.api.*;
import java.util.Calendar;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Borrowing Tests")
class BorrowingTest {

    private Borrowing borrowing;
    private Date borrowDate;
    private Date futureDueDate;

    @BeforeEach
    void setUp() {
        borrowDate= new Date();
        Calendar cal= Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, 14);
        futureDueDate= cal.getTime();

        borrowing = new Borrowing("BOR1001", "978-123", "MEM1001",
                                  borrowDate, futureDueDate);
    }

    @Test
    @DisplayName("Constructor sets status to ACTIVE")
    void testConstructor() {
        assertEquals("BOR1001", borrowing.getBorrowingId());
        assertEquals("978-123", borrowing.getBookIsbn());
        assertEquals("MEM1001", borrowing.getMemberId());
        assertEquals(borrowDate, borrowing.getBorrowDate());
        assertEquals(futureDueDate, borrowing.getDueDate());
        assertEquals(Borrowing.BorrowingStatus.ACTIVE, borrowing.getStatus());
        assertNull(borrowing.getReturnDate());
    }

    @Test
    @DisplayName("returnBook sets return date and RETURNED status")
    void testReturnBook() {
        borrowing.returnBook();
        assertNotNull(borrowing.getReturnDate());
        assertEquals(Borrowing.BorrowingStatus.RETURNED, borrowing.getStatus());
    }

    @Test
    @DisplayName("isOverdue returns false when due date is in future")
    void testIsOverdueFalse() {
        assertFalse(borrowing.isOverdue());
    }

    @Test
    @DisplayName("isOverdue returns true when due date has passed")
    void testIsOverdueTrue() {
        Calendar cal= Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, -1); 
        borrowing.setDueDate(cal.getTime());

        assertTrue(borrowing.isOverdue());
    }

    @Test
    @DisplayName("isOverdue returns false after book is returned")
    void testIsOverdueAfterReturn() {
        Calendar cal= Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, -1);
        borrowing.setDueDate(cal.getTime());

        borrowing.returnBook();
        assertFalse(borrowing.isOverdue()); 
    }

    @Test
    @DisplayName("toString contains IDs")
    void testToString() {
        String s= borrowing.toString();
        assertTrue(s.contains("BOR1001"));
        assertTrue(s.contains("978-123"));
        assertTrue(s.contains("MEM1001"));
    }
}