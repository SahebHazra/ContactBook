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

    public void searchFor(String name) {
        System.out.println("Matched Enterys are");

        contactEntery.values().stream().filter(n -> n.getName().toLowerCase()
                .contains(name.toLowerCase())).forEach(System.out::println);
    }

    public void searchFor(long number) throws SQLException, InvalidEnteryException {
        if (contactEntery.containsKey(number)) {
            System.out.println("Found -> " + contactEntery.get(number));
        } else {
            System.out.println("Matched Enterys are");
            boolean notFound = true;
            for (Contact foundContact : contactStorageDAO.searchContact(number)) {
                notFound = false;
                System.out.println("The Number is Associated With Name : " + foundContact);
            }
            if (notFound)
                System.out.println("No matches Found!");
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

    public boolean deleteContact(String name) {
        searchFor(name);
        System.out.println("Try to Delete the Contact by it's Respective Number");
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
