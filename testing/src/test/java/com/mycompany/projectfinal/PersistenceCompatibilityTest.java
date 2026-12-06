package com.mycompany.projectfinal;

import org.junit.jupiter.api.Test;

import java.io.ObjectStreamClass;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class PersistenceCompatibilityTest {

    @Test
    void testSaveAndLoadBooks() {

        Book book = new Book(
                "ISBN101",
                "Java Programming",
                "James Gosling",
                Book.BookGenre.SCIENCE,
                new Date(),
                5
        );

        book.borrowCopy();

        FileManager.saveBooks(
                Collections.singletonList(book)
        );

        List<Book> loadedBooks = FileManager.loadBooks();

        assertEquals(1, loadedBooks.size());

        Book loaded = loadedBooks.get(0);

        assertEquals("ISBN101", loaded.getIsbn());
        assertEquals("Java Programming", loaded.getTitle());
        assertEquals("James Gosling", loaded.getAuthor());
        assertEquals(Book.BookGenre.SCIENCE, loaded.getGenre());
        assertEquals(5, loaded.getTotalCopies());
        assertEquals(4, loaded.getAvailableCopies());
    }

    @Test
    void testSaveAndLoadMembers() {

        Member member = new Member(
                "MEM1001",
                "Ali",
                "ali@gmail.com",
                "01712345678",
                Member.MemberType.STUDENT,
                new Date()
        );

        member.incrementBorrowedCount();

        FileManager.saveMembers(
                Collections.singletonList(member)
        );

        List<Member> loadedMembers = FileManager.loadMembers();

        assertEquals(1, loadedMembers.size());

        Member loaded = loadedMembers.get(0);

        assertEquals("MEM1001", loaded.getMemberId());
        assertEquals("Ali", loaded.getName());
        assertEquals("ali@gmail.com", loaded.getEmail());
        assertEquals(Member.MemberType.STUDENT, loaded.getMemberType());
        assertEquals(1, loaded.getBorrowedBooksCount());
    }

    @Test
    void testSaveAndLoadBorrowings() {

        Borrowing borrowing = new Borrowing(
                "BOR1001",
                "ISBN101",
                "MEM1001",
                new Date(),
                new Date(System.currentTimeMillis() + 86400000L * 14)
        );

        borrowing.setRenewalCount(1);
        borrowing.setFineAmount(2.50);

        FileManager.saveBorrowings(
                Collections.singletonList(borrowing)
        );

        List<Borrowing> loadedBorrowings =
                FileManager.loadBorrowings();

        assertEquals(1, loadedBorrowings.size());

        Borrowing loaded = loadedBorrowings.get(0);

        assertEquals("BOR1001", loaded.getBorrowingId());
        assertEquals("ISBN101", loaded.getBookIsbn());
        assertEquals("MEM1001", loaded.getMemberId());
        assertEquals(Borrowing.BorrowingStatus.ACTIVE, loaded.getStatus());
        assertEquals(1, loaded.getRenewalCount());
        assertEquals(2.50, loaded.getFineAmount(), 0.001);
    }

    @Test
    void testBookSerialVersionUID() {

        long actual = ObjectStreamClass.lookup(Book.class)
                .getSerialVersionUID();

        assertEquals(4002460273878678386L, actual);
    }

    @Test
    void testMemberSerialVersionUID() {

        long actual = ObjectStreamClass.lookup(Member.class)
                .getSerialVersionUID();

        assertEquals(-2716675252166365130L, actual);
    }

    @Test
    void testBorrowingSerialVersionUID() {

        long actual = ObjectStreamClass.lookup(Borrowing.class)
                .getSerialVersionUID();

        assertEquals(-7440060675531546155L, actual);
    }
}
