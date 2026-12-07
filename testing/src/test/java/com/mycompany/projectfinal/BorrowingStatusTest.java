package com.mycompany.projectfinal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Date;

import static com.mycompany.projectfinal.TestData.daysFromNow;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Borrowing - OVERDUE status, renewals and fine fields")
class BorrowingStatusTest {

    private Borrowing loan(int dueInDays) {
        return new Borrowing("BOR1001", "978", "MEM1001", daysFromNow(-30), daysFromNow(dueInDays));
    }

    @Test
    @DisplayName("new loans have no renewals and no fine")
    void defaults() {
        Borrowing b = loan(5);
        assertEquals(0, b.getRenewalCount());
        assertEquals(0.0, b.getFineAmount(), 0.0001);
        assertFalse(b.isFinePaid());
        assertTrue(b.isOpen());
    }

    @Test
    @DisplayName("an OVERDUE loan is still open and still overdue")
    void overdueStatusIsOpen() {
        Borrowing b = loan(-3);
        b.setStatus(Borrowing.BorrowingStatus.OVERDUE);
        assertTrue(b.isOpen());
        assertTrue(b.isOverdue());
    }

    @Test
    @DisplayName("returnBook(date) records the given date")
    void returnWithDate() {
        Borrowing b = loan(-3);
        Date when = daysFromNow(-1);
        b.returnBook(when);
        assertEquals(when, b.getReturnDate());
        assertFalse(b.isOpen());
        assertFalse(b.isOverdue());
    }

    @Test
    @DisplayName("isOverdue(asOf) compares against the given date")
    void overdueAsOf() {
        Borrowing b = loan(5);
        assertFalse(b.isOverdue(new Date()));
        assertTrue(b.isOverdue(daysFromNow(6)));
    }

    @Test
    @DisplayName("canRenew is limited by renewal count and open status")
    void canRenew() {
        Borrowing b = loan(5);
        assertTrue(b.canRenew());
        b.setRenewalCount(Borrowing.MAX_RENEWALS);
        assertFalse(b.canRenew());

        Borrowing returned = loan(5);
        returned.returnBook();
        assertFalse(returned.canRenew());
    }
}
