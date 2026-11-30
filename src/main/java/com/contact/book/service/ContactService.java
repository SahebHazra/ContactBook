package com.contact.book.service;

import com.contact.book.model.Contact;
import com.contact.book.repository.ContactStorageDAO;
import com.contact.book.storage.LocalStorage;
import com.contact.book.util.InvalidEnteryException;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class ContactService {
    private ContactStorageDAO contactStorageDAO;

    public ContactService(ContactStorageDAO contactStorageDAO) {
        this.contactStorageDAO = contactStorageDAO;
    }

    private void checkFor_10_Digit_PhoneNumber(long number) throws InvalidEnteryException {
        int length = Long.toString(number).length();
        if (length != 10)
            throw new InvalidEnteryException("Invalid Number Length,  : " + number);
    }

    public void addContact(String name, long number) throws InvalidEnteryException, SQLException {
        if (name == null || name.isBlank())
            throw new InvalidEnteryException("Invalid Entery For Name : " + name);
        checkFor_10_Digit_PhoneNumber(number);

        Contact contact = new Contact(name, number);
        if (contactStorageDAO.addContact(contact)) {
            System.out.println("Contact Added");
        } else
            System.out.println("Fail to add new Contact");
    }

    public List<Contact> getAllContacts() throws SQLException {
        return contactStorageDAO.getAllContacts();
    }

    private void searchFormDB(List<Contact> contacts) {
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
        searchFormDB(contactStorageDAO.searchContactForName(name));
    }

    public void searchForNumber(long number) throws SQLException, InvalidEnteryException {
        searchFormDB(contactStorageDAO.searchContactForNumber(number));
    }

    public void updateName(String name, long number) throws InvalidEnteryException, SQLException {

        checkFor_10_Digit_PhoneNumber(number);
        if (contactStorageDAO.updateName(name, number)) {
            System.out.println("The Name is Updated");
        } else {
            System.out.println("Fail to Update");
        }
    }

    public void updateNumber(long oldNumber, long newNumber) throws InvalidEnteryException, SQLException {

        checkFor_10_Digit_PhoneNumber(oldNumber);
        checkFor_10_Digit_PhoneNumber(newNumber);

        if (contactStorageDAO.updateNumber(oldNumber, newNumber)) {
            System.out.println("The Name is Updated");
        } else {
            System.out.println("Fail to Update");
        }

    }

    public void deleteContact(long number) throws SQLException, InvalidEnteryException {

        checkFor_10_Digit_PhoneNumber(number);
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
