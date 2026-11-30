package com.contact.book.model;

import com.contact.book.util.*;

public class Contact {
    private String name;
    private String number;
    private static FieldsChecker checker;

    static {
        checker = new FieldsChecker();
    }

    public Contact(String name, String number) throws InvalidEnteryException {
        setName(name);
        setNumber(number);
    }

    public void setName(String name) throws InvalidEnteryException {
        checker.checkFor_Name(name);
        this.name = name;
    }

    public void setNumber(String number) throws InvalidEnteryException {
        checker.checkFor_10_Digit_PhoneNumber(number);
        this.number = number;
    }

    public String getName() {
        return name;
    }

    public String getNumber() {
        return number;
    }

    @Override
    public String toString() {
        return name + " : " + number;
    }
}
