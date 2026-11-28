package com.mycompany.projectfinal;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("FileManager Tests")
class FileManagerTest {

    @TempDir
    Path tempDir;

    private String originalUserDir;

    @BeforeEach
    void setUp() {
        
        originalUserDir = System.getProperty("user.dir");
        System.setProperty("user.dir", tempDir.toString());
    }

    @AfterEach
    void tearDown() {
        System.setProperty("user.dir", originalUserDir);
    }

    @Test
    @DisplayName("Saving and loading books round-trips data")
    void testSaveAndLoadBooks() {
        Book b1 = new Book("1", "Book One", "Author A",
                           Book.BookGenre.FICTION, new Date(), 3);
        Book b2 = new Book("2", "Book Two", "Author B",
                           Book.BookGenre.SCIENCE, new Date(), 5);

        List<Book> books = new ArrayList<>();
        books.add(b1);
        books.add(b2);

        FileManager.saveBooks(books);
        List<Book> loaded = FileManager.loadBooks();

        assertEquals(2, loaded.size());
        assertEquals("Book One", loaded.get(0).getTitle());
        assertEquals("Author B", loaded.get(1).getAuthor());
    }

    @Test
    @DisplayName("Loading from non-existent file returns empty list")
    void testLoadNonExistent() {
        List<Book> books = FileManager.loadBooks();
        assertNotNull(books);
        assertTrue(books.isEmpty());
    }

    @Test
    @DisplayName("Saving and loading members round-trips data")
    void testSaveAndLoadMembers() {
        Member m = new Member("M1", "Bob", "bob@t.com", "123",
                              Member.MemberType.FACULTY, new Date());
        List<Member> members = new ArrayList<>();
        members.add(m);

        FileManager.saveMembers(members);
        List<Member> loaded = FileManager.loadMembers();

        assertEquals(1, loaded.size());
        assertEquals("Bob", loaded.get(0).getName());
    }

    @Test
    @DisplayName("Saving and loading borrowings round-trips data")
    void testSaveAndLoadBorrowings() {
        Borrowing b = new Borrowing("B1", "978", "M1",
                                    new Date(), new Date());
        List<Borrowing> borrowings = new ArrayList<>();
        borrowings.add(b);

        FileManager.saveBorrowings(borrowings);
        List<Borrowing> loaded = FileManager.loadBorrowings();

        assertEquals(1, loaded.size());
        assertEquals("B1", loaded.get(0).getBorrowingId());
    }
}