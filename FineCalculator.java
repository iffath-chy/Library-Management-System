package com.mycompany.projectfinal;

import java.util.Date;

public class FineCalculator {
    private static final double RATE_PER_DAY = 0.50;
    private static final long MILLIS_PER_DAY = 1000L * 60 * 60 * 24;

    public static double getRatePerDay() {
        return RATE_PER_DAY;
    }

    /** Fine for a loan that is still out, as of the given date. Returned loans are never fined here. */
    public double calculateFine(Borrowing b, Date asOf) {
        if (b.getStatus() == Borrowing.BorrowingStatus.RETURNED) return 0.0;
        return fineBetween(b.getDueDate(), asOf);
    }

    /** Fine for the period between a due date and the date the book came back (or is being checked). */
    public double fineBetween(Date dueDate, Date endDate) {
        if (dueDate == null || endDate == null || !endDate.after(dueDate)) return 0.0;
        long days = (endDate.getTime() - dueDate.getTime()) / MILLIS_PER_DAY;
        return days * RATE_PER_DAY;
    }

    /** Fine owed on a loan: the recorded fine for returned loans, the running fine for open ones. */
    public double currentFine(Borrowing b, Date asOf) {
        if (b.getStatus() == Borrowing.BorrowingStatus.RETURNED) {
            return b.getFineAmount();
        }
        return calculateFine(b, asOf);
    }
}
