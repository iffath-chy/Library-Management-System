package com.mycompany.projectfinal;


import java.util.Date;
import java.util.List;

public class BorrowingService {
    private final List<Book> books;
    private final List<Member> members;
    private final List<Borrowing> borrowings;

    public BorrowingService(List<Book> books, List<Member> members, List<Borrowing> borrowings) {
        this.books = books; this.members = members; this.borrowings = borrowings;
    }

    public Borrowing borrow(String isbn, String memberId, Date borrowDate, Date dueDate) {
        Book book = findBook(isbn);
        Member member = findMember(memberId);
        if (book == null || member == null)
            throw new IllegalArgumentException("Book or member not found");
        if (book.getAvailableCopies() <= 0)
            throw new IllegalStateException("No copies available");
        if (!member.canBorrow())
            throw new IllegalStateException("Borrow limit reached");

        book.borrowCopy();
        member.incrementBorrowedCount();
        Borrowing b = new Borrowing("BOR" + (borrowings.size() + 1001),
                isbn, memberId, borrowDate, dueDate);
        borrowings.add(b);
        return b;
    }

    private Book findBook(String isbn) {
        return books.stream().filter(b -> b.getIsbn().equals(isbn)).findFirst().orElse(null);
    }
    private Member findMember(String id) {
        return members.stream().filter(m -> m.getMemberId().equals(id)).findFirst().orElse(null);
    }
}