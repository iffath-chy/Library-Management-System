package com.mycompany.projectfinal;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/** Writes library data as CSV files that open in Excel or any spreadsheet. */
public final class ReportExporter {
    private ReportExporter() {}

    public static String booksCsv(List<Book> books) {
        StringBuilder sb = new StringBuilder("ISBN,Title,Author,Genre,Publication Date,Total Copies,Available Copies\n");
        for (Book b : books) {
            row(sb, b.getIsbn(), b.getTitle(), b.getAuthor(), b.getGenre(), date(b.getPublicationDate()),
                    b.getTotalCopies(), b.getAvailableCopies());
        }
        return sb.toString();
    }

    public static String membersCsv(List<Member> members) {
        StringBuilder sb = new StringBuilder("Member ID,Name,Email,Phone,Type,Registration Date,Books Borrowed\n");
        for (Member m : members) {
            row(sb, m.getMemberId(), m.getName(), m.getEmail(), m.getPhone(), m.getMemberType(),
                    date(m.getRegistrationDate()), m.getBorrowedBooksCount());
        }
        return sb.toString();
    }

    public static String borrowingsCsv(List<Borrowing> borrowings, Date asOf) {
        FineCalculator fc = new FineCalculator();
        StringBuilder sb = new StringBuilder(
                "Borrow ID,Book ISBN,Member ID,Borrow Date,Due Date,Return Date,Status,Renewals,Fine,Fine Paid\n");
        for (Borrowing b : borrowings) {
            double fine = fc.currentFine(b, asOf);
            row(sb, b.getBorrowingId(), b.getBookIsbn(), b.getMemberId(), date(b.getBorrowDate()),
                    date(b.getDueDate()), date(b.getReturnDate()), b.getStatus(), b.getRenewalCount(),
                    String.format("%.2f", fine), fine > 0 ? (b.isFinePaid() ? "Yes" : "No") : "");
        }
        return sb.toString();
    }

    /** Overdue loans with member and book details and the fine accrued so far. */
    public static String overdueReportCsv(List<Book> books, List<Member> members,
                                          List<Borrowing> borrowings, Date asOf) {
        FineCalculator fc = new FineCalculator();
        StringBuilder sb = new StringBuilder(
                "Borrow ID,Member ID,Member Name,Email,Book ISBN,Book Title,Due Date,Days Overdue,Fine\n");
        for (Borrowing b : borrowings) {
            if (!b.isOverdue(asOf)) continue;
            Member m = members.stream().filter(x -> x.getMemberId().equals(b.getMemberId())).findFirst().orElse(null);
            Book book = books.stream().filter(x -> x.getIsbn().equals(b.getBookIsbn())).findFirst().orElse(null);
            long days = (asOf.getTime() - b.getDueDate().getTime()) / (1000L * 60 * 60 * 24);
            row(sb, b.getBorrowingId(), b.getMemberId(), m == null ? "" : m.getName(), m == null ? "" : m.getEmail(),
                    b.getBookIsbn(), book == null ? "" : book.getTitle(), date(b.getDueDate()), days,
                    String.format("%.2f", fc.calculateFine(b, asOf)));
        }
        return sb.toString();
    }

    public static void write(File file, String csv) throws IOException {
        // BOM so Excel detects UTF-8 correctly
        Files.write(file.toPath(), ("﻿" + csv).getBytes(StandardCharsets.UTF_8));
    }

    /** Quotes a value if it contains a comma, quote or line break; embedded quotes are doubled. */
    static String escape(Object value) {
        if (value == null) return "";
        String s = String.valueOf(value);
        // Neutralise spreadsheet formula injection
        if (!s.isEmpty() && "=+-@".indexOf(s.charAt(0)) >= 0 && !s.matches("-?[0-9.]+")) {
            s = "'" + s;
        }
        if (s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }

    private static void row(StringBuilder sb, Object... values) {
        for (int i = 0; i < values.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(escape(values[i]));
        }
        sb.append('\n');
    }

    private static String date(Date d) {
        return d == null ? "" : new SimpleDateFormat("yyyy-MM-dd").format(d);
    }
}

