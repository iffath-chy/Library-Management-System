package com.mycompany.projectfinal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.Instant;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class LibraryStatisticsTest {

    private LibraryStatistics statistics;

    private List<Book> books;
    private List<Member> members;
    private List<Borrowing> borrowings;

    private Date asOf;

    private Date date(String value) {
        return Date.from(Instant.parse(value));
    }

    @BeforeEach
    void setUp() {

        asOf = date("2026-12-07T00:00:00Z");

        Book book1 = new Book(
                "B101", "Java",
                "James",
                Book.BookGenre.SCIENCE,
                asOf, 5
        );

        Book book2 = new Book(
                "B102", "Python",
                "Guido",
                Book.BookGenre.SCIENCE,
                asOf, 3
        );

        Book book3 = new Book(
                "B103", "History",
                "Rahim",
                Book.BookGenre.HISTORY,
                asOf, 2
        );

        book1.borrowCopy();
        book1.borrowCopy();
        book2.borrowCopy();

        books = Arrays.asList(
                book1, book2, book3
        );

        Member member1 = new Member(
                "MEM1001", "Ali",
                "ali@gmail.com", "01712345678",
                Member.MemberType.STUDENT, asOf
        );

        Member member2 = new Member(
                "MEM1002", "Sara",
                "sara@gmail.com", "01812345678",
                Member.MemberType.FACULTY, asOf
        );

        members = Arrays.asList(member1, member2);

        // Active loan: due tomorrow
        Borrowing loan1 = new Borrowing(
                "BOR1001", "B101", "MEM1001",
                date("2026-12-01T00:00:00Z"),
                date("2026-12-08T00:00:00Z")
        );

        // Overdue loan: due two days ago
        Borrowing loan2 = new Borrowing(
                "BOR1002", "B101", "MEM1001",
                date("2026-11-25T00:00:00Z"),
                date("2026-12-05T00:00:00Z")
        );

        // Returned loan with unpaid fine
        Borrowing loan3 = new Borrowing(
                "BOR1003", "B102", "MEM1002",
                date("2026-11-01T00:00:00Z"),
                date("2026-11-10T00:00:00Z")
        );

        loan3.returnBook(date("2026-11-15T00:00:00Z"));
        loan3.setFineAmount(2.50);
        loan3.setFinePaid(false);

        // Returned loan with paid fine
        Borrowing loan4 = new Borrowing(
                "BOR1004", "B102", "MEM1002",
                date("2026-10-01T00:00:00Z"),
                date("2026-10-10T00:00:00Z")
        );

        loan4.returnBook(date("2026-10-15T00:00:00Z"));
        loan4.setFineAmount(2.50);
        loan4.setFinePaid(true);

        borrowings = Arrays.asList(
                loan1, loan2, loan3, loan4
        );

        statistics = new LibraryStatistics(
                books, members, borrowings, asOf
        );
    }

    @Test
    void testTotalTitles() {
        assertEquals(3, statistics.totalTitles());
    }

    @Test
    void testTotalCopies() {
        assertEquals(10, statistics.totalCopies());
    }

    @Test
    void testAvailableCopies() {
        assertEquals(7, statistics.availableCopies());
    }

    @Test
    void testTotalMembers() {
        assertEquals(2, statistics.totalMembers());
    }

    @Test
    void testActiveLoans() {
        assertEquals(2, statistics.activeLoans());
    }

    @Test
    void testOverdueLoans() {
        assertEquals(1, statistics.overdueLoans());
    }

    @Test
    void testDueSoon() {
        assertEquals(1, statistics.dueSoon(2));
    }

    @Test
    void testOutstandingFines() {

        // Two days overdue = 1.00
        // Returned unpaid fine = 2.50
        // Paid fine is not outstanding

        assertEquals(
                3.50,
                statistics.outstandingFines(),
                0.001
        );
    }

    @Test
    void testFinesCollected() {
        assertEquals(
                2.50,
                statistics.finesCollected(),
                0.001
        );
    }

    @Test
    void testUtilisationPercent() {

        // 3 borrowed out of 10 total copies

        assertEquals(
                30.0,
                statistics.utilisationPercent(),
                0.001
        );
    }

    @Test
    void testMostBorrowedBooks() {

        List<Map.Entry<Book, Integer>> result =
                statistics.mostBorrowedBooks(2);

        assertEquals(2, result.size());

        assertEquals("B101",
                result.get(0).getKey().getIsbn());

        assertEquals(2, result.get(0).getValue());

        assertEquals("B102",
                result.get(1).getKey().getIsbn());

        assertEquals(2, result.get(1).getValue());
    }

    @Test
    void testMostActiveMembers() {

        List<Map.Entry<Member, Integer>> result =
                statistics.mostActiveMembers(2);

        assertEquals(2, result.size());

        assertEquals("MEM1001",
                result.get(0).getKey().getMemberId());

        assertEquals(2, result.get(0).getValue());
    }

    @Test
    void testTitlesByGenre() {

        Map<Book.BookGenre, Integer> result =
                statistics.titlesByGenre();

        assertEquals(2,
                result.get(Book.BookGenre.SCIENCE));

        assertEquals(1,
                result.get(Book.BookGenre.HISTORY));

        assertEquals(0,
                result.get(Book.BookGenre.FANTASY));
    }

    @Test
    void testOverdueList() {

        List<Borrowing> result =
                statistics.overdueList();

        assertEquals(1, result.size());

        assertEquals(
                "BOR1002",
                result.get(0).getBorrowingId()
        );
    }

    @ParameterizedTest
    @CsvSource({
            "0, 0",
            "1, 1",
            "2, 1",
            "7, 1",
            "30, 1"
    })
    void testDueSoonWithDifferentDayRanges(
            int days, int expected) {

        assertEquals(
                expected,
                statistics.dueSoon(days)
        );
    }

    @Test
    void testZeroCopiesUtilisation() {

        LibraryStatistics emptyStatistics =
                new LibraryStatistics(
                        Collections.emptyList(),
                        Collections.emptyList(),
                        Collections.emptyList(),
                        asOf
                );

        assertEquals(
                0.0,
                emptyStatistics.utilisationPercent(),
                0.001
        );
    }
}
