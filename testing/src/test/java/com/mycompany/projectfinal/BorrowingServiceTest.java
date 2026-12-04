package com.mycompany.projectfinal;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class BorrowingServiceMockitoTest {

    @Mock List<Book> books;
    @Mock List<Member> members;
    @Mock List<Borrowing> borrowings;
    @Mock Book book;
    @Mock Member member;

    private BorrowingService service;

    @BeforeEach
    void setUp() {
        service= new BorrowingService(books, members, borrowings);
    }

    @Test
    @DisplayName("Borrow throws when no copies available")
    void borrowThrowsWhenNoCopies() {
        when(books.stream()).thenReturn(Stream.of(book));
        when(book.getIsbn()).thenReturn("978");
        when(book.getAvailableCopies()).thenReturn(0);

        assertThrows(IllegalStateException.class,
            () -> service.borrow("978","M1", new Date(), new Date()));

        verify(book, never()).borrowCopy();
        verify(members, never()).stream();
    }

    @Test
    @DisplayName("Successful borrow updates book, member, and borrowings")
    void successfulBorrow() {
        when(books.stream()).thenReturn(Stream.of(book));
        when(book.getIsbn()).thenReturn("978");
        when(book.getAvailableCopies()).thenReturn(2);
        when(members.stream()).thenReturn(Stream.of(member));
        when(member.getMemberId()).thenReturn("M1");
        when(member.canBorrow()).thenReturn(true);
        when(borrowings.size()).thenReturn(0);

        Borrowing result= service.borrow("978","M1", new Date(), new Date());

        verify(book).borrowCopy();
        verify(member).incrementBorrowedCount();
        verify(borrowings).add(any(Borrowing.class));
        assertNotNull(result);
        assertEquals("978", result.getBookIsbn());
    }
}