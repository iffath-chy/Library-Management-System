package com.mycompany.projectfinal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class InputValidatorTest {

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            " ",
            "     ",
            "\t",
            "\n"
    })
    void testBlankStrings(String input) {

        assertTrue(InputValidator.isBlank(input));
    }

    @Test
    void testNullIsBlank() {

        assertTrue(InputValidator.isBlank(null));
    }

    @Test
    void testNonBlankString() {

        assertFalse(
                InputValidator.isBlank("Iffath")
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "user@gmail.com",
            "student@yahoo.com",
            "abc123@outlook.com",
            "first.last@gmail.com",
            "user+test@gmail.com"
    })
    void testValidEmails(String email) {

        assertTrue(
                InputValidator.isValidEmail(email)
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "invalidemail",
            "user@gmail",
            "@gmail.com",
            "user@.com",
            "user@gmail.c",
            "user name@gmail.com"
    })
    void testInvalidEmails(String email) {

        assertFalse(
                InputValidator.isValidEmail(email)
        );
    }

    @Test
    void testNullEmail() {

        assertFalse(
                InputValidator.isValidEmail(null)
        );
    }

    @Test
    void testEmailWithSpaces() {

        assertTrue(
                InputValidator.isValidEmail(
                        " user@gmail.com "
                )
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "01712345678",
            "+8801712345678",
            "018-1234-5678",
            "017 1234 5678",
            "(017) 12345678"
    })
    void testValidPhoneNumbers(String phone) {

        assertTrue(
                InputValidator.isValidPhone(phone)
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "12345",
            "1234567890123456",
            "abcdefghijk",
            "0171234abc",
            "",
            "++8801712345678"
    })
    void testInvalidPhoneNumbers(String phone) {

        assertFalse(
                InputValidator.isValidPhone(phone)
        );
    }

    @Test
    void testNullPhone() {

        assertFalse(
                InputValidator.isValidPhone(null)
        );
    }

    @Test
    void testPhoneWithExactlySevenDigits() {

        assertTrue(
                InputValidator.isValidPhone("1234567")
        );
    }

    @Test
    void testPhoneWithExactlyFifteenDigits() {

        assertTrue(
                InputValidator.isValidPhone("123456789012345")
        );
    }
}
