package com.contact.book.util;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class FieldsCheckerTest {

    private FieldsChecker checker;

    @BeforeEach
    void setUp() {
        checker = new FieldsChecker();
    }

    @Test
    void acceptsNonBlankName() {
        assertDoesNotThrow(() -> checker.checkFor_Name("Saheb"));
    }

    @Test
    void rejectsNullNameWithValidationException() {
        assertThrows(InvalidEnteryException.class, () -> checker.checkFor_Name(null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void rejectsBlankName(String name) {
        assertThrows(InvalidEnteryException.class, () -> checker.checkFor_Name(name));
    }

    @Test
    void acceptsTenDigitPhoneNumber() {
        assertDoesNotThrow(() -> checker.checkFor_10_Digit_PhoneNumber("9876543210"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"123456789", "12345678901", "12345abcd0", "0000000000"})
    void rejectsInvalidPhoneNumbers(String number) {
        assertThrows(InvalidEnteryException.class,
                () -> checker.checkFor_10_Digit_PhoneNumber(number));
    }

    @Test
    void rejectsNullPhoneNumberWithValidationException() {
        assertThrows(InvalidEnteryException.class,
                () -> checker.checkFor_10_Digit_PhoneNumber(null));
    }
}
