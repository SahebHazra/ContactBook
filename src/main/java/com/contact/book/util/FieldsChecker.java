package com.contact.book.util;

public class FieldsChecker {

    public void checkFor_10_Digit_PhoneNumber(long number) throws InvalidEnteryException {
        int length = Long.toString(number).length();
        if (length != 10 || number <= 0)
            throw new InvalidEnteryException("Invalid Number Length,  : " + number);
    }

    public void checkFor_Name(String name) throws InvalidEnteryException {
        name = name.trim();
        if (name == null || name.isBlank())
            throw new InvalidEnteryException("Invalid Entery For Name : " + name);
    }
}
