package com.mycompany.projectfinal;

import java.util.Date;

public class FineCalculator {
    private static final double RATE_PER_DAY = 0.50;

    public double calculateFine(Borrowing b, Date asOf) {
        if (b.getStatus() == Borrowing.BorrowingStatus.RETURNED) return 0.0;
        if (!asOf.after(b.getDueDate())) return 0.0;
        long days = (asOf.getTime() - b.getDueDate().getTime()) / (1000L*60*60*24);
        return days * RATE_PER_DAY;
    }
}
