
package org.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class MemberTest {

    Member member;

    @BeforeEach
    void setUp() {
        member = new Member(
                "M101",
                "Iffath",
                "iffath@gmail.com",
                "01712345678",
                Member.MemberType.STUDENT,
                new Date()
        );
    }

    // ASSERTIONS

    @Test
    void testMemberCreation() {
        assertAll(
                () -> assertEquals("M101", member.getMemberId()),
                () -> assertEquals("Iffath", member.getName()),
                () -> assertEquals("iffath@gmail.com", member.getEmail()),
                () -> assertEquals("01712345678", member.getPhone()),
                () -> assertEquals(Member.MemberType.STUDENT, member.getMemberType()),
                () -> assertEquals(0, member.getBorrowedBooksCount()),
                () -> assertNotNull(member.getRegistrationDate())
        );
    }

    @Test
    void testSetters() {
        member.setName("John");
        member.setEmail("john@gmail.com");
        member.setPhone("01812345678");
        member.setMemberType(Member.MemberType.FACULTY);

        assertEquals("John", member.getName());
        assertEquals("john@gmail.com", member.getEmail());
        assertEquals("01812345678", member.getPhone());
        assertEquals(Member.MemberType.FACULTY, member.getMemberType());
    }

    @Test
    void testIncrementBorrowedCount() {
        member.incrementBorrowedCount();

        assertEquals(1, member.getBorrowedBooksCount());
        assertTrue(member.getBorrowedBooksCount() > 0);
    }

    @Test
    void testDecrementBorrowedCount() {
        member.setBorrowedBooksCount(3);

        member.decrementBorrowedCount();

        assertEquals(2, member.getBorrowedBooksCount());
    }

    @Test
    void testDecrementAtZero() {
        member.decrementBorrowedCount();

        assertEquals(0, member.getBorrowedBooksCount());
        assertFalse(member.getBorrowedBooksCount() < 0);
    }

    @Test
    void testMemberToString() {
        assertEquals("Iffath (M101)", member.toString());
    }

    // PARAMETERIZED TESTING - VALUE SOURCE

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3, 5})
    void testIncrementBorrowedCount(int count) {

        member.setBorrowedBooksCount(count - 1);

        member.incrementBorrowedCount();

        assertEquals(count, member.getBorrowedBooksCount());
    }

    // PARAMETERIZED TESTING - CSV SOURCE

    @ParameterizedTest
    @CsvSource({
            "1, 0",
            "2, 1",
            "3, 2",
            "5, 4"
    })
    void testDecrementBorrowedCountWithDifferentValues(
            int initial, int expected) {

        member.setBorrowedBooksCount(initial);

        member.decrementBorrowedCount();

        assertEquals(expected, member.getBorrowedBooksCount());
    }
}
