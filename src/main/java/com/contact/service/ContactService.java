package com.contact.service;

import com.contact.model.Contact;
import com.contact.storage.ContactStorage;
import com.contact.util.InvalidEnteryException;
import com.contact.repository.ContactStorageDAO;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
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

    public List<Contact> getAllContacts() {
        return new ArrayList<>(contactEntery.values());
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



    
    public boolean updateName(String name, long number) throws InvalidEnteryException {
        if (contactEntery.containsKey(number)) {
            contactEntery.get(number).setName(name);
            // need to save and update

            return true;
        }
        return false;
    }

    public boolean updateNumber(long OGNumber, long newNumber) throws InvalidEnteryException {
        if (contactEntery.containsKey(OGNumber)) {
            String name = contactEntery.get(OGNumber).getName();
            contactEntery.put(newNumber, new Contact(name, newNumber));

            if (contactEntery.containsKey(newNumber)) {
                contactEntery.remove(OGNumber);
                // need to save and update

                return true;
            }
        }
        return false;
    }

    public boolean deleteContact(long number) {
        if (contactEntery.containsKey(number)) {
            contactEntery.remove(number);
            // need to update the records
            return true;
        }
        return false;
    }

    public void saveInTextFile() throws IOException {
        if (storage.saveInTextFile(getAllContacts()))
            System.out.println("Contacts are Saved In a Local Text_Eile");
    }
}
