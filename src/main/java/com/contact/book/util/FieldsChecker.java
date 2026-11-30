package com.contact.book.util;

public class FieldsChecker {

    public void checkFor_10_Digit_PhoneNumber(String number) throws InvalidEnteryException {
        long actualNumber;
        try {
            actualNumber = Long.parseLong(number);
        } catch (NumberFormatException e) {
            throw new InvalidEnteryException("Invalid Input type -> " + e);
        }

        if (number.length() != 10 || actualNumber <= 0)
            throw new InvalidEnteryException("Invalid Number Length for Number : " + number);
    }

    public void checkFor_Name(String name) throws InvalidEnteryException {
        name = name.trim();
        if (name == null || name.isBlank())
            throw new InvalidEnteryException("Invalid Entery For Name : " + name);
    }
}
