package com.mycompany.projectfinal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.List;

import static com.mycompany.projectfinal.TestData.*;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("BorrowingService - return, renew, fines, overdue")
class BorrowingServiceFeaturesTest {

    private List<Book> books;
    private List<Member> members;
    private List<Borrowing> borrowings;
    private BorrowingService service;
    private Book dune;
    private Member alice;

    @BeforeEach
    void setUp() {
        dune = book("111", "Dune", "Frank Herbert", Book.BookGenre.FICTION, 2);
        books = listOf(dune, book("222", "Cosmos", "Carl Sagan", Book.BookGenre.SCIENCE, 1));
        alice = member("MEM1001", "Alice Smith");
        members = listOf(alice, member("MEM1002", "Bob Jones"));
        borrowings = listOf();
        service = new BorrowingService(books, members, borrowings);
    }

    

    @Test
    @DisplayName("borrow creates an ACTIVE record and updates copies and member count")
    void borrowUpdatesState() {
        Borrowing b = service.borrow("111", "MEM1001", new Date(), daysFromNow(14));

        assertEquals(Borrowing.BorrowingStatus.ACTIVE, b.getStatus());
        assertEquals(1, dune.getAvailableCopies());
        assertEquals(1, alice.getBorrowedBooksCount());
        assertEquals(1, borrowings.size());
    }

    @Test
    @DisplayName("borrow rejects a due date before the borrow date")
    void borrowRejectsBadDates() {
        assertThrows(IllegalArgumentException.class,
                () -> service.borrow("111", "MEM1001", new Date(), daysFromNow(-3)));
        assertEquals(2, dune.getAvailableCopies());
    }

    @Test
    @DisplayName("borrow rejects a second loan of the same book to the same member")
    void borrowRejectsDuplicateOpenLoan() {
        service.borrow("111", "MEM1001", new Date(), daysFromNow(14));
        assertThrows(IllegalStateException.class,
                () -> service.borrow("111", "MEM1001", new Date(), daysFromNow(14)));
        assertEquals(1, dune.getAvailableCopies());
    }

    @Test
    @DisplayName("the 5-book limit is enforced")
    void borrowLimitEnforced() {
        alice.setBorrowedBooksCount(5);
        assertThrows(IllegalStateException.class,
                () -> service.borrow("111", "MEM1001", new Date(), daysFromNow(14)));
    }

    @Test
    @DisplayName("borrow fails for unknown book or member")
    void borrowUnknown() {
        assertThrows(IllegalArgumentException.class,
                () -> service.borrow("nope", "MEM1001", new Date(), daysFromNow(14)));
        assertThrows(IllegalArgumentException.class,
                () -> service.borrow("111", "nope", new Date(), daysFromNow(14)));
    }

    @Test
    @DisplayName("borrow ids stay unique after a record is deleted")
    void borrowIdsUniqueAfterDelete() {
        Borrowing first = service.borrow("111", "MEM1001", new Date(), daysFromNow(14));
        Borrowing second = service.borrow("222", "MEM1001", new Date(), daysFromNow(14));
        service.deleteRecord(first.getBorrowingId());

        Borrowing third = service.borrow("111", "MEM1002", new Date(), daysFromNow(14));

        assertNotEquals(second.getBorrowingId(), third.getBorrowingId());
        assertEquals("BOR1003", third.getBorrowingId());
    }

    
    @Test
    @DisplayName("returning on time charges no fine and restores counts")
    void returnOnTime() {
        Borrowing b = service.borrow("111", "MEM1001", new Date(), daysFromNow(14));

        double fine = service.returnBook(b.getBorrowingId(), new Date());

        assertEquals(0.0, fine, 0.0001);
        assertEquals(Borrowing.BorrowingStatus.RETURNED, b.getStatus());
        assertNotNull(b.getReturnDate());
        assertEquals(2, dune.getAvailableCopies());
        assertEquals(0, alice.getBorrowedBooksCount());
        assertTrue(b.isFinePaid());
    }

    @Test
    @DisplayName("returning late stores the fine (0.50 per full day)")
    void returnLateChargesFine() {
        Borrowing b = service.borrow("111", "MEM1001", daysFromNow(-20), daysFromNow(-10));

        double fine = service.returnBook(b.getBorrowingId(), new Date());

        assertEquals(5.0, fine, 0.0001);
        assertEquals(5.0, b.getFineAmount(), 0.0001);
        assertFalse(b.isFinePaid());
    }

    @Test
    @DisplayName("a loan cannot be returned twice")
    void returnTwice() {
        Borrowing b = service.borrow("111", "MEM1001", new Date(), daysFromNow(14));
        service.returnBook(b.getBorrowingId(), new Date());

        assertThrows(IllegalStateException.class,
                () -> service.returnBook(b.getBorrowingId(), new Date()));
        assertEquals(2, dune.getAvailableCopies());
    }

    @Test
    @DisplayName("returning an unknown record fails")
    void returnUnknown() {
        assertThrows(IllegalArgumentException.class, () -> service.returnBook("BOR9999", new Date()));
    }

   

    @Test
    @DisplayName("renew extends the due date and counts the renewal")
    void renewExtendsDueDate() {
        Date due = daysFromNow(5);
        Borrowing b = service.borrow("111", "MEM1001", new Date(), due);

        Date newDue = service.renew(b.getBorrowingId(), 7, new Date());

        assertEquals(daysFrom(due, 7), newDue);
        assertEquals(newDue, b.getDueDate());
        assertEquals(1, b.getRenewalCount());
    }

    @Test
    @DisplayName("a loan can be renewed at most twice")
    void renewLimit() {
        Borrowing b = service.borrow("111", "MEM1001", new Date(), daysFromNow(5));
        service.renew(b.getBorrowingId(), 7, new Date());
        service.renew(b.getBorrowingId(), 7, new Date());

        assertThrows(IllegalStateException.class, () -> service.renew(b.getBorrowingId(), 7, new Date()));
        assertEquals(Borrowing.MAX_RENEWALS, b.getRenewalCount());
    }

    @Test
    @DisplayName("overdue loans cannot be renewed")
    void renewOverdue() {
        Borrowing b = service.borrow("111", "MEM1001", daysFromNow(-20), daysFromNow(-2));
        Date dueBefore = b.getDueDate();

        assertThrows(IllegalStateException.class, () -> service.renew(b.getBorrowingId(), 7, new Date()));
        assertEquals(dueBefore, b.getDueDate());
        assertEquals(0, b.getRenewalCount());
    }

    @Test
    @DisplayName("returned loans cannot be renewed")
    void renewReturned() {
        Borrowing b = service.borrow("111", "MEM1001", new Date(), daysFromNow(5));
        service.returnBook(b.getBorrowingId(), new Date());

        assertThrows(IllegalStateException.class, () -> service.renew(b.getBorrowingId(), 7, new Date()));
    }

    @Test
    @DisplayName("renew needs a positive number of days")
    void renewInvalidDays() {
        Borrowing b = service.borrow("111", "MEM1001", new Date(), daysFromNow(5));
        assertThrows(IllegalArgumentException.class, () -> service.renew(b.getBorrowingId(), 0, new Date()));
        assertThrows(IllegalArgumentException.class, () -> service.renew(b.getBorrowingId(), -4, new Date()));
    }

    
    @Test
    @DisplayName("paying a fine marks it paid")
    void payFine() {
        Borrowing b = service.borrow("111", "MEM1001", daysFromNow(-20), daysFromNow(-10));
        service.returnBook(b.getBorrowingId(), new Date());

        service.payFine(b.getBorrowingId());

        assertTrue(b.isFinePaid());
        assertFalse(service.hasUnpaidFines("MEM1001"));
    }

    @Test
    @DisplayName("paying twice, or paying when there is no fine, is rejected")
    void payFineInvalid() {
        Borrowing onTime = service.borrow("222", "MEM1002", new Date(), daysFromNow(14));
        service.returnBook(onTime.getBorrowingId(), new Date());
        assertThrows(IllegalStateException.class, () -> service.payFine(onTime.getBorrowingId()));

        Borrowing late = service.borrow("111", "MEM1001", daysFromNow(-20), daysFromNow(-10));
        service.returnBook(late.getBorrowingId(), new Date());
        service.payFine(late.getBorrowingId());
        assertThrows(IllegalStateException.class, () -> service.payFine(late.getBorrowingId()));
    }

    @Test
    @DisplayName("a member with an unpaid fine cannot borrow until it is paid")
    void unpaidFineBlocksBorrowing() {
        Borrowing late = service.borrow("111", "MEM1001", daysFromNow(-20), daysFromNow(-10));
        service.returnBook(late.getBorrowingId(), new Date());

        assertThrows(IllegalStateException.class,
                () -> service.borrow("222", "MEM1001", new Date(), daysFromNow(14)));

        service.payFine(late.getBorrowingId());
        assertNotNull(service.borrow("222", "MEM1001", new Date(), daysFromNow(14)));
    }

    @Test
    @DisplayName("outstanding fines add unpaid fines and fines still accruing")
    void outstandingFines() {
        Borrowing returnedLate = service.borrow("111", "MEM1001", daysFromNow(-20), daysFromNow(-10));
        service.returnBook(returnedLate.getBorrowingId(), new Date());          
        service.borrow("222", "MEM1002", daysFromNow(-10), daysFromNow(-4)); 

        assertEquals(7.0, service.totalOutstandingFines(new Date()), 0.0001);

        service.payFine(returnedLate.getBorrowingId());
        assertEquals(2.0, service.totalOutstandingFines(new Date()), 0.0001);
    }

    

    @Test
    @DisplayName("refreshOverdueStatuses flags only late open loans")
    void refreshOverdue() {
        Borrowing late = service.borrow("111", "MEM1001", daysFromNow(-20), daysFromNow(-2));
        Borrowing fine = service.borrow("222", "MEM1002", new Date(), daysFromNow(10));

        int changed = service.refreshOverdueStatuses(new Date());

        assertEquals(1, changed);
        assertEquals(Borrowing.BorrowingStatus.OVERDUE, late.getStatus());
        assertEquals(Borrowing.BorrowingStatus.ACTIVE, fine.getStatus());
        assertEquals(0, service.refreshOverdueStatuses(new Date()), "second run changes nothing");
        assertEquals(1, service.getOverdueLoans(new Date()).size());
    }

    @Test
    @DisplayName("an OVERDUE loan can still be returned and then becomes RETURNED")
    void returnOverdueLoan() {
        Borrowing late = service.borrow("111", "MEM1001", daysFromNow(-20), daysFromNow(-2));
        service.refreshOverdueStatuses(new Date());

        service.returnBook(late.getBorrowingId(), new Date());

        assertEquals(Borrowing.BorrowingStatus.RETURNED, late.getStatus());
        assertEquals(2, dune.getAvailableCopies());
    }

    

    @Test
    @DisplayName("loan queries by member and book")
    void queries() {
        Borrowing b = service.borrow("111", "MEM1001", new Date(), daysFromNow(14));

        assertTrue(service.hasOpenLoans("MEM1001"));
        assertFalse(service.hasOpenLoans("MEM1002"));
        assertTrue(service.bookHasOpenLoans("111"));
        assertFalse(service.bookHasOpenLoans("222"));
        assertEquals(1, service.getLoansForMember("MEM1001").size());

        service.returnBook(b.getBorrowingId(), new Date());
        assertFalse(service.hasOpenLoans("MEM1001"));
        assertEquals(1, service.getLoansForMember("MEM1001").size(), "history is kept");
    }

    @Test
    @DisplayName("deleting an open loan puts the copy back; deleting a returned one leaves counts alone")
    void deleteRecord() {
        Borrowing open = service.borrow("111", "MEM1001", new Date(), daysFromNow(14));
        service.deleteRecord(open.getBorrowingId());
        assertEquals(2, dune.getAvailableCopies());
        assertEquals(0, alice.getBorrowedBooksCount());
        assertTrue(borrowings.isEmpty());

        Borrowing closed = service.borrow("111", "MEM1001", new Date(), daysFromNow(14));
        service.returnBook(closed.getBorrowingId(), new Date());
        service.deleteRecord(closed.getBorrowingId());
        assertEquals(2, dune.getAvailableCopies(), "must not exceed total copies");
        assertEquals(0, alice.getBorrowedBooksCount());
    }
}
