package com.contact.book.service;

import com.contact.book.model.Contact;
import com.contact.book.repository.ContactStorageDAO;
import com.contact.book.storage.LocalStorage;
import com.contact.book.util.InvalidEnteryException;

import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;

public class ContactService {
    private ContactStorageDAO contactStorageDAO;
    private static HashMap<Long, Contact> contactEntery;

    public ContactService(ContactStorageDAO contactStorageDAO) {
        this.contactStorageDAO = contactStorageDAO;
        contactEntery = new HashMap<>();
    }

    public void addContact(String name, long number) throws InvalidEnteryException, SQLException {
        if (name == null || name.isBlank())
            throw new InvalidEnteryException("Invalid Entery For Name : " + name);
        if (number <= 1000_000_000)
            throw new InvalidEnteryException("Invalid Entery For Number : " + number);

        Contact contact = new Contact(name, number);

        if (contactStorageDAO.addContact(contact)) {
            contactEntery.put(number, contact);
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
        if (contactEntery.containsKey(number)) {
            System.out.println("Found -> " + contactEntery.get(number));
        } else {
            searchFormDB(contactStorageDAO.searchContactForNumber(number));
        }
    }

    public void updateName(String name, long number) throws InvalidEnteryException, SQLException {

        if (number <= 1000_000_000) {
            System.out.println("Please check the number!");
        } else {
            if (contactStorageDAO.updateName(name, number)) {
                if (contactEntery.containsKey(number))
                    contactEntery.get(number).setName(name);
                System.out.println("The Name is Updated");
            } else {
                System.out.println("Fail to Update");
            }
        }
    }

    public void updateNumber(long oldNumber, long newNumber) throws InvalidEnteryException, SQLException {

        if ((oldNumber > 1000_000_000) && (newNumber > 1000_000_000)) {
            if (contactStorageDAO.updateNumber(oldNumber, newNumber)) {
                String name = contactEntery.get(oldNumber).getName();
                if (contactEntery.containsKey(oldNumber)) {
                    contactEntery.remove(oldNumber);
                    contactEntery.put(newNumber, new Contact(name, newNumber));
                }
                System.out.println("The Name is Updated");
            } else {
                System.out.println("Fail to Update");
            }
        } else {
            System.out.println("Please check the number!");
        }

    }

    public void deleteContact(long number) throws SQLException {
        if (number <= 1000_000_000) {
            System.out.println("Please check the number!");
        } else if (contactStorageDAO.deleteContact(number)) {
            if (contactEntery.containsKey(number)) {
                contactEntery.remove(number);
            }
            System.out.println("Contact is Deleted");
        } else {
            System.out.println("Fail to Deleted");
        }
    }

    public void saveContactsLocally() throws IOException, SQLException {
        LocalStorage.saveContactsLocally(getAllContacts());
    }
}
