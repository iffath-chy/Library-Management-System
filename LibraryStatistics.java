package com.mycompany.projectfinal;

import java.util.*;
import java.util.stream.Collectors;

/** Read-only summary figures for the dashboard. */
public class LibraryStatistics {
    private final List<Book> books;
    private final List<Member> members;
    private final List<Borrowing> borrowings;
    private final Date asOf;
    private final FineCalculator fineCalculator = new FineCalculator();

    public LibraryStatistics(List<Book> books, List<Member> members, List<Borrowing> borrowings, Date asOf) {
        this.books = books;
        this.members = members;
        this.borrowings = borrowings;
        this.asOf = asOf;
    }

    public int totalTitles() { return books.size(); }

    public int totalCopies() { return books.stream().mapToInt(Book::getTotalCopies).sum(); }

    public int availableCopies() { return books.stream().mapToInt(Book::getAvailableCopies).sum(); }

    public int totalMembers() { return members.size(); }

    public int activeLoans() {
        return (int) borrowings.stream().filter(Borrowing::isOpen).count();
    }

    public int overdueLoans() {
        return (int) borrowings.stream().filter(b -> b.isOverdue(asOf)).count();
    }

    /** Loans that fall due within the next {@code days} days (overdue loans excluded). */
    public int dueSoon(int days) {
        long limit = asOf.getTime() + days * 24L * 60 * 60 * 1000;
        return (int) borrowings.stream()
                .filter(Borrowing::isOpen)
                .filter(b -> !b.getDueDate().before(asOf) && b.getDueDate().getTime() <= limit)
                .count();
    }

    /** Fines on returned-but-unpaid loans plus fines accruing on loans still out. */
    public double outstandingFines() {
        double total = 0;
        for (Borrowing b : borrowings) {
            if (b.getStatus() == Borrowing.BorrowingStatus.RETURNED) {
                if (!b.isFinePaid()) total += b.getFineAmount();
            } else {
                total += fineCalculator.calculateFine(b, asOf);
            }
        }
        return total;
    }

    public double finesCollected() {
        return borrowings.stream()
                .filter(b -> b.getFineAmount() > 0 && b.isFinePaid())
                .mapToDouble(Borrowing::getFineAmount).sum();
    }

    /** Percentage (0-100) of all copies that are currently on loan. */
    public double utilisationPercent() {
        int total = totalCopies();
        if (total == 0) return 0;
        return 100.0 * (total - availableCopies()) / total;
    }

    /** Most borrowed books of all time, highest first. Ties are broken by title. */
    public List<Map.Entry<Book, Integer>> mostBorrowedBooks(int limit) {
        Map<String, Integer> counts = new HashMap<>();
        for (Borrowing b : borrowings) counts.merge(b.getBookIsbn(), 1, Integer::sum);

        List<Map.Entry<Book, Integer>> result = new ArrayList<>();
        for (Book book : books) {
            int c = counts.getOrDefault(book.getIsbn(), 0);
            if (c > 0) result.add(new AbstractMap.SimpleEntry<>(book, c));
        }
        result.sort((a, b) -> {
            int cmp = Integer.compare(b.getValue(), a.getValue());
            return cmp != 0 ? cmp : String.valueOf(a.getKey().getTitle()).compareToIgnoreCase(String.valueOf(b.getKey().getTitle()));
        });
        return result.size() > limit ? new ArrayList<>(result.subList(0, limit)) : result;
    }

    /** Members with the most borrowings of all time, highest first. */
    public List<Map.Entry<Member, Integer>> mostActiveMembers(int limit) {
        Map<String, Integer> counts = new HashMap<>();
        for (Borrowing b : borrowings) counts.merge(b.getMemberId(), 1, Integer::sum);

        List<Map.Entry<Member, Integer>> result = new ArrayList<>();
        for (Member m : members) {
            int c = counts.getOrDefault(m.getMemberId(), 0);
            if (c > 0) result.add(new AbstractMap.SimpleEntry<>(m, c));
        }
        result.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));
        return result.size() > limit ? new ArrayList<>(result.subList(0, limit)) : result;
    }

    /** Number of titles per genre (genres with no books are included with 0). */
    public Map<Book.BookGenre, Integer> titlesByGenre() {
        Map<Book.BookGenre, Integer> map = new EnumMap<>(Book.BookGenre.class);
        for (Book.BookGenre g : Book.BookGenre.values()) map.put(g, 0);
        for (Book b : books) if (b.getGenre() != null) map.merge(b.getGenre(), 1, Integer::sum);
        return map;
    }

    /** Open loans that are past due, most overdue first. */
    public List<Borrowing> overdueList() {
        return borrowings.stream()
                .filter(b -> b.isOverdue(asOf))
                .sorted(Comparator.comparing(Borrowing::getDueDate))
                .collect(Collectors.toList());
    }
}
