package com.contact.book.repository;

import com.contact.book.model.Contact;
import com.contact.book.util.InvalidEnteryException;

import io.github.cdimascio.dotenv.Dotenv;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import javax.management.RuntimeErrorException;

public class ContactStorageDAO {

    private static final Dotenv dotenv = Dotenv.load();
    private static final String DB_URL = dotenv.get("DB_URL");
    private static final String DB_USER = dotenv.get("DB_USER");
    private static final String DB_PASSWORD = dotenv.get("DB_PASSWORD");

    static {
        if (DB_URL == null || DB_USER == null || DB_PASSWORD == null) {
            throw new IllegalStateException(
                    "Missing database configuration in .env");
        }
    }

    private Connection getConnection() {
        try {
            return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean addContact(Contact contact) throws SQLException, InvalidEnteryException {
        String sql = "INSERT INTO contacts(name,number) VALUES(?,?)";

        try (Connection connection = getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, contact.getName());
            preparedStatement.setLong(2, contact.getNumber());
            int count = preparedStatement.executeUpdate();

            if (count <= 0) {
                for (Contact foundContact : searchContactForNumber(contact.getNumber())) {
                    System.out.println("The Number is Associated With Name : " + foundContact);
                }
            }
            return count > 0;
        }
    }

    private List<Contact> getContactsListOf(PreparedStatement preparedStatement) throws SQLException {
        List<Contact> contactList = new ArrayList<>();
        try (ResultSet results = preparedStatement.executeQuery()) {
            for (int line = 0; results.next(); line++) {
                try {
                    Contact newContact = new Contact(results.getString(1), results.getLong(2));
                    contactList.add(newContact);
                } catch (InvalidEnteryException e) {
                    System.out.println("Invalid entery fount on line number : " + line);
                }
            }
        }
        return contactList;
    }

    public List<Contact> getAllContacts() throws SQLException {
        String sql = "SELECT * FROM contact";
        try (Connection connection = getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(sql);
                ResultSet results = preparedStatement.executeQuery();) {
            return getContactsListOf(preparedStatement);
        }
    }

    public List<Contact> searchContactForNumber(long number) throws SQLException {
        String sql = "SELECT * FROM contacts WHERE number=%?%";
        try (Connection connection = getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setLong(1, number);
            return getContactsListOf(preparedStatement);
        }
    }

    public List<Contact> searchContactForName(String name) throws SQLException {
        String sql = "SELECT * FROM contacts WHERE name=%?%";
        try (Connection connection = getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, name);
            return getContactsListOf(preparedStatement);
        }
    }

    public boolean updateName(String newName, long number) throws SQLException {
        String sql = "ALTER TABLE contacts SET name=? WHERE number=?";
        try (Connection connection = getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(sql);) {
            preparedStatement.setString(1, newName);
            preparedStatement.setLong(2, number);

            return preparedStatement.executeUpdate() > 0;
        }
    }

    public boolean updateNumber(long oldNumber, long newNumber) throws SQLException {
        String sql = "ALTER TABLE contacts SET number=? WHERE number=?";
        try (Connection connection = getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(sql);) {
            preparedStatement.setLong(1, newNumber);
            preparedStatement.setLong(2, oldNumber);

            return preparedStatement.executeUpdate() > 0;
        }
    }

    public boolean deleteContact(long number) throws SQLException, NoSuchElementException {
        String sql = "DELETE FROM contacts WHERE number=?";

        try (Connection connection = getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setLong(1, number);
            int count = preparedStatement.executeUpdate();

            boolean condition = count > 0;
            if (condition) {
                System.out.println(count + " : Contact Deleted");
            } else
                System.out.println("Failed to Delete");

            return condition;
        }
    }

}
