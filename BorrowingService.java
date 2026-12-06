package com.mycompany.projectfinal;


import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

public class BorrowingService {
    public static final int DEFAULT_RENEWAL_DAYS = 7;

    private final List<Book> books;
    private final List<Member> members;
    private final List<Borrowing> borrowings;
    private final FineCalculator fineCalculator = new FineCalculator();

    public BorrowingService(List<Book> books, List<Member> members, List<Borrowing> borrowings) {
        this.books = books; this.members = members; this.borrowings = borrowings;
    }

    // ------------------------------------------------------------------ borrow

    public Borrowing borrow(String isbn, String memberId, Date borrowDate, Date dueDate) {
        Book book = findBook(isbn);
        Member member = findMember(memberId);
        if (book == null || member == null)
            throw new IllegalArgumentException("Book or member not found");
        if (borrowDate != null && dueDate != null && dueDate.before(borrowDate))
            throw new IllegalArgumentException("Due date must not be before the borrow date");
        if (book.getAvailableCopies() <= 0)
            throw new IllegalStateException("No copies available");
        if (!member.canBorrow())
            throw new IllegalStateException("Borrow limit reached");
        if (hasOpenLoanOfBook(memberId, isbn))
            throw new IllegalStateException("Member already has this book on loan");
        if (hasUnpaidFines(memberId))
            throw new IllegalStateException("Member has unpaid fines");

        book.borrowCopy();
        member.incrementBorrowedCount();
        Borrowing b = new Borrowing(nextBorrowingId(), isbn, memberId, borrowDate, dueDate);
        borrowings.add(b);
        return b;
    }

    // ------------------------------------------------------------------ return

    /**
     * Records the return of a book. Any late fine is calculated and stored on the record.
     * @return the fine charged (0.0 when returned on time)
     */
    public double returnBook(String borrowingId, Date returnDate) {
        Borrowing b = requireBorrowing(borrowingId);
        if (!b.isOpen())
            throw new IllegalStateException("This book has already been returned");

        double fine = fineCalculator.fineBetween(b.getDueDate(), returnDate);
        b.returnBook(returnDate);
        b.setFineAmount(fine);
        b.setFinePaid(fine == 0.0);

        Book book = findBook(b.getBookIsbn());
        if (book != null) book.returnCopy();
        Member member = findMember(b.getMemberId());
        if (member != null) member.decrementBorrowedCount();
        return fine;
    }

    // ------------------------------------------------------------------ renew

    /**
     * Extends the due date of an open loan. A loan can be renewed at most
     * {@link Borrowing#MAX_RENEWALS} times and never once it is overdue.
     * @return the new due date
     */
    public Date renew(String borrowingId, int extraDays, Date asOf) {
        if (extraDays <= 0)
            throw new IllegalArgumentException("Extension must be at least one day");
        Borrowing b = requireBorrowing(borrowingId);
        if (!b.isOpen())
            throw new IllegalStateException("Returned books cannot be renewed");
        if (b.isOverdue(asOf))
            throw new IllegalStateException("Overdue books cannot be renewed - return the book first");
        if (b.getRenewalCount() >= Borrowing.MAX_RENEWALS)
            throw new IllegalStateException("Renewal limit reached (" + Borrowing.MAX_RENEWALS + ")");

        Calendar cal = Calendar.getInstance();
        cal.setTime(b.getDueDate());
        cal.add(Calendar.DAY_OF_MONTH, extraDays);
        b.setDueDate(cal.getTime());
        b.setRenewalCount(b.getRenewalCount() + 1);
        return b.getDueDate();
    }

    // ------------------------------------------------------------------ fines

    /** Marks the fine on a returned loan as paid. */
    public void payFine(String borrowingId) {
        Borrowing b = requireBorrowing(borrowingId);
        if (b.getFineAmount() <= 0)
            throw new IllegalStateException("There is no fine on this record");
        if (b.isFinePaid())
            throw new IllegalStateException("The fine is already paid");
        b.setFinePaid(true);
    }

    /** True if the member has an unpaid fine on a returned loan. */
    public boolean hasUnpaidFines(String memberId) {
        return borrowings.stream().anyMatch(b -> b.getMemberId().equals(memberId)
                && b.getStatus() == Borrowing.BorrowingStatus.RETURNED
                && b.getFineAmount() > 0 && !b.isFinePaid());
    }

    /** Unpaid fines on returned loans plus fines still accruing on overdue loans. */
    public double totalOutstandingFines(Date asOf) {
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

    // ------------------------------------------------------------------ overdue

    /**
     * Flags open loans past their due date as OVERDUE.
     * @return how many loans changed status
     */
    public int refreshOverdueStatuses(Date asOf) {
        int changed = 0;
        for (Borrowing b : borrowings) {
            if (b.getStatus() == Borrowing.BorrowingStatus.ACTIVE && b.isOverdue(asOf)) {
                b.setStatus(Borrowing.BorrowingStatus.OVERDUE);
                changed++;
            }
        }
        return changed;
    }

    public List<Borrowing> getOverdueLoans(Date asOf) {
        return borrowings.stream().filter(b -> b.isOverdue(asOf)).collect(Collectors.toList());
    }

    // ------------------------------------------------------------------ queries

    public List<Borrowing> getLoansForMember(String memberId) {
        return borrowings.stream()
                .filter(b -> b.getMemberId().equals(memberId))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public boolean hasOpenLoans(String memberId) {
        return borrowings.stream().anyMatch(b -> b.getMemberId().equals(memberId) && b.isOpen());
    }

    public boolean hasOpenLoanOfBook(String memberId, String isbn) {
        return borrowings.stream().anyMatch(b -> b.getMemberId().equals(memberId)
                && b.getBookIsbn().equals(isbn) && b.isOpen());
    }

    public boolean bookHasOpenLoans(String isbn) {
        return borrowings.stream().anyMatch(b -> b.getBookIsbn().equals(isbn) && b.isOpen());
    }

    /**
     * Removes a loan record. If the book was still out, the copy is put back
     * on the shelf and the member's borrowed count is corrected.
     */
    public void deleteRecord(String borrowingId) {
        Borrowing b = requireBorrowing(borrowingId);
        if (b.isOpen()) {
            Book book = findBook(b.getBookIsbn());
            if (book != null) book.returnCopy();
            Member member = findMember(b.getMemberId());
            if (member != null) member.decrementBorrowedCount();
        }
        borrowings.remove(b);
    }

    public String nextBorrowingId() {
        List<String> ids = borrowings.stream().map(Borrowing::getBorrowingId).collect(Collectors.toList());
        return IdGenerator.next("BOR", ids, 1001);
    }

    public Borrowing findBorrowing(String id) {
        return borrowings.stream().filter(b -> b.getBorrowingId().equals(id)).findFirst().orElse(null);
    }

    private Borrowing requireBorrowing(String id) {
        Borrowing b = findBorrowing(id);
        if (b == null) throw new IllegalArgumentException("Borrowing record not found: " + id);
        return b;
    }

    private Book findBook(String isbn) {
        return books.stream().filter(b -> b.getIsbn().equals(isbn)).findFirst().orElse(null);
    }
    private Member findMember(String id) {
        return members.stream().filter(m -> m.getMemberId().equals(id)).findFirst().orElse(null);
    }
}
