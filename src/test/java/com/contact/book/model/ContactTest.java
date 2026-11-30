package com.contact.book.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.contact.book.util.InvalidEnteryException;
import org.junit.jupiter.api.Test;

class ContactTest {

    @Test
    void constructsContactWithValidValues() throws InvalidEnteryException {
        Contact contact = new Contact("Saheb", "9876543210");

        assertEquals("Saheb", contact.getName());
        assertEquals("9876543210", contact.getNumber());
    }

    @Test
    void trimsNameWhenCreatingContact() throws InvalidEnteryException {
        Contact contact = new Contact("  Saheb  ", "9876543210");

        assertEquals("Saheb", contact.getName());
    }

    @Test
    void rejectsInvalidName() {
        assertThrows(InvalidEnteryException.class,
                () -> new Contact("   ", "9876543210"));
    }

    @Test
    void rejectsInvalidPhoneNumber() {
        assertThrows(InvalidEnteryException.class,
                () -> new Contact("Saheb", "12345"));
    }

    @Test
    void settersUpdateContactValues() throws InvalidEnteryException {
        Contact contact = new Contact("Saheb", "9876543210");

        contact.setName("  Updated Name ");
        contact.setNumber("9123456780");

        assertEquals("Updated Name", contact.getName());
        assertEquals("9123456780", contact.getNumber());
    }
}
