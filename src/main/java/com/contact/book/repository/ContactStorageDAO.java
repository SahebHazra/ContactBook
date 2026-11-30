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

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    public boolean addContact(Contact contact) throws SQLException {
        String sql = "INSERT INTO contacts(name,number) VALUES(?,?)";

        try (Connection connection = getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, contact.getName());
            preparedStatement.setString(2, contact.getNumber());
            return preparedStatement.executeUpdate() > 0;
        }
    }

    private List<Contact> getContactsListOf(PreparedStatement preparedStatement) throws SQLException {
        List<Contact> contactList = new ArrayList<>();
        try (ResultSet results = preparedStatement.executeQuery()) {
            for (int line = 0; results.next(); line++) {
                try {
                    Contact newContact = new Contact(results.getString("name"), results.getString("number"));
                    contactList.add(newContact);
                } catch (InvalidEnteryException e) {
                    System.out.println("Invalid entery fount on line number : " + line);
                }
            }
        }
        return contactList;
    }

    public List<Contact> getAllContacts() throws SQLException {
        String sql = "SELECT * FROM contacts";
        try (Connection connection = getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(sql);) {
            return getContactsListOf(preparedStatement);
        }
    }

    public List<Contact> searchContactForNumber(String number) throws SQLException {
        if (number == null || number.isBlank())
            return List.of();

        number = number.trim();
        boolean isLengthEqual10 = number.length() == 10;
        String sql = "SELECT * FROM contacts WHERE number" + ((isLengthEqual10) ? " = ? " : " LIKE ? ");

        try (Connection connection = getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setString(1, (isLengthEqual10) ? number : "%" + number + "%");
            return getContactsListOf(preparedStatement);
        }
    }

    public List<Contact> searchContactForName(String name) throws SQLException {
        String sql = "SELECT * FROM contacts WHERE name LIKE ?";
        try (Connection connection = getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, "%" + name.trim() + "%");
            return getContactsListOf(preparedStatement);
        }
    }

    public boolean updateName(String newName, String number) throws SQLException {
        String sql = "UPDATE contacts SET name=? WHERE number=?";
        try (Connection connection = getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(sql);) {
            preparedStatement.setString(1, newName.trim());
            preparedStatement.setString(2, number);

            return preparedStatement.executeUpdate() > 0;
        }
    }

    public boolean updateNumber(String oldNumber, String newNumber) throws SQLException {
        String sql = "UPDATE contacts SET number=? WHERE number=?";
        try (Connection connection = getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(sql);) {
            preparedStatement.setString(1, newNumber);
            preparedStatement.setString(2, oldNumber);

            return preparedStatement.executeUpdate() > 0;
        }
    }

    public boolean deleteContact(String number) throws SQLException, NoSuchElementException {
        String sql = "DELETE FROM contacts WHERE number=?";

        try (Connection connection = getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, number);
            int count = preparedStatement.executeUpdate();
            return count > 0;
        }
    }

}
