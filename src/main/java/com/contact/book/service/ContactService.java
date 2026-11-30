package com.contact.book.service;

import com.contact.book.model.Contact;
import com.contact.book.repository.ContactStorageDAO;
import com.contact.book.storage.LocalStorage;
import com.contact.book.util.*;

import java.io.IOException;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

public class ContactService {
    private ContactStorageDAO contactStorageDAO;
    private FieldsChecker checker;

    public ContactService(ContactStorageDAO contactStorageDAO) {
        this.contactStorageDAO = contactStorageDAO;
        checker = new FieldsChecker();
    }

    public void addContact(String name, String number) throws InvalidEnteryException, SQLException {
        checker.checkFor_Name(name);
        checker.checkFor_10_Digit_PhoneNumber(number);

        Contact contact = new Contact(name, number);

        try {
            boolean condition = contactStorageDAO.addContact(contact);
            if (condition) {
                System.out.println("Contact Added");
            } else
                System.out.println("Fail to add new Contact");
        } catch (SQLIntegrityConstraintViolationException e) {
            if (e.getErrorCode() == 1062) {
                System.out.println("Duplicate Entery found ");
                System.out.print("The Number is Associated With Name ->");
                contactStorageDAO.searchContactForNumber(number).forEach(System.out::println);
            } else
                throw e;
        }

    }

    public List<Contact> getAllContacts() throws SQLException {
        return contactStorageDAO.getAllContacts();
    }

    private void printResults(List<Contact> contacts) {
        System.out.println("Matched Enterys are");
        int i = 0;
        for (Contact foundContact : contacts) {
            i++;
            System.out.println(i + ": " + foundContact);
        }
        if (i == 0)
            System.out.println("No matches Found!");
    }

    public void searchForName(String name) throws SQLException {
        printResults(contactStorageDAO.searchContactForName(name));
    }

    public void searchForNumber(String number) throws SQLException, InvalidEnteryException {
        printResults(contactStorageDAO.searchContactForNumber(number));
    }

    public void updateName(String name, String number) throws InvalidEnteryException, SQLException {

        checker.checkFor_Name(name);
        checker.checkFor_10_Digit_PhoneNumber(number);

        if (contactStorageDAO.updateName(name, number)) {
            System.out.println("The Name is Updated");
        } else {
            System.out.println("Fail to Update");
        }
    }

    public void updateNumber(String oldNumber, String newNumber) throws InvalidEnteryException, SQLException {

        checker.checkFor_10_Digit_PhoneNumber(oldNumber);
        checker.checkFor_10_Digit_PhoneNumber(newNumber);

        if (contactStorageDAO.updateNumber(oldNumber, newNumber)) {
            System.out.println("The Number is Updated");
        } else {
            System.out.println("Fail to Update");
        }

    }

    public void deleteContact(String number) throws SQLException, InvalidEnteryException {

        checker.checkFor_10_Digit_PhoneNumber(number);
        if (contactStorageDAO.deleteContact(number)) {
            System.out.println("Contact is Deleted");
        } else {
            System.out.println("Fail to Deleted");
        }
    }

    public void saveContactsLocally() throws IOException, SQLException {
        LocalStorage.saveContactsLocally(getAllContacts());
    }
}
