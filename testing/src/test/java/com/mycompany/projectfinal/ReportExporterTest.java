package com.mycompany.projectfinal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Date;
import java.util.List;

import static com.mycompany.projectfinal.TestData.*;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ReportExporter")
class ReportExporterTest {

    private List<Book> books;
    private List<Member> members;
    private List<Borrowing> borrowings;
    private BorrowingService service;

    @BeforeEach
    void setUp() {
        books = listOf(book("111", "Dune, Messiah", "Frank \"F.\" Herbert", Book.BookGenre.FICTION, 2),
                       book("222", "Cosmos", "Carl Sagan", Book.BookGenre.SCIENCE, 1));
        members = listOf(member("MEM1001", "Alice Smith"));
        borrowings = listOf();
        service = new BorrowingService(books, members, borrowings);
    }

    @Test
    @DisplayName("books CSV has a header and one line per book, with commas and quotes escaped")
    void booksCsv() {
        String[] lines = ReportExporter.booksCsv(books).split("\n");

        assertEquals(3, lines.length);
        assertEquals("ISBN,Title,Author,Genre,Publication Date,Total Copies,Available Copies", lines[0]);
        assertTrue(lines[1].startsWith("111,\"Dune, Messiah\",\"Frank \"\"F.\"\" Herbert\",FICTION,"));
        assertTrue(lines[1].endsWith(",2,2"));
    }

    @Test
    @DisplayName("members CSV")
    void membersCsv() {
        String[] lines = ReportExporter.membersCsv(members).split("\n");
        assertEquals(2, lines.length);
        assertTrue(lines[1].startsWith("MEM1001,Alice Smith,alice.smith@example.com,0123456789,STUDENT,"));
        assertTrue(lines[1].endsWith(",0"));
    }

    @Test
    @DisplayName("borrowings CSV includes status, renewals and fine")
    void borrowingsCsv() {
        Borrowing late = service.borrow("111", "MEM1001", daysFromNow(-20), daysFromNow(-10));
        service.returnBook(late.getBorrowingId(), new Date());

        String[] lines = ReportExporter.borrowingsCsv(borrowings, new Date()).split("\n");

        assertEquals("Borrow ID,Book ISBN,Member ID,Borrow Date,Due Date,Return Date,Status,Renewals,Fine,Fine Paid",
                lines[0]);
        assertTrue(lines[1].contains(",RETURNED,0,5.00,No"), lines[1]);
    }

    @Test
    @DisplayName("overdue report lists only overdue loans with member, title and fine")
    void overdueReport() {
        service.borrow("111", "MEM1001", daysFromNow(-20), daysFromNow(-4));
        service.borrow("222", "MEM1001", new Date(), daysFromNow(10));

        String[] lines = ReportExporter.overdueReportCsv(books, members, borrowings, new Date()).split("\n");

        assertEquals(2, lines.length, "header + 1 overdue loan");
        assertTrue(lines[1].startsWith("BOR1001,MEM1001,Alice Smith,alice.smith@example.com,111,\"Dune, Messiah\","));
        assertTrue(lines[1].endsWith(",4,2.00"), lines[1]);
    }

    @Test
    @DisplayName("overdue report is just a header when nothing is overdue")
    void overdueReportEmpty() {
        assertEquals(1, ReportExporter.overdueReportCsv(books, members, borrowings, new Date()).split("\n").length);
    }

    @Test
    @DisplayName("values starting with = + - @ are neutralised against spreadsheet formula injection")
    void formulaInjection() {
        assertEquals("'=SUM(A1)", ReportExporter.escape("=SUM(A1)"));
        assertEquals("'@cmd", ReportExporter.escape("@cmd"));
        assertEquals("-5", ReportExporter.escape("-5"), "plain negative numbers are fine");
        assertEquals("", ReportExporter.escape(null));
    }

    @Test
    @DisplayName("write creates a UTF-8 file that starts with a BOM")
    void writeFile() throws Exception {
        File file = File.createTempFile("library-report", ".csv");
        try {
            ReportExporter.write(file, "a,b\n");
            String content = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
            assertEquals("﻿a,b\n", content);
        } finally {
            file.delete();
        }
    }
}
