package com.contact.repository;

import com.contact.model.Contact;
import com.contact.util.InvalidEnteryException;
import com.mysql.cj.xdevapi.Statement;

import io.github.cdimascio.dotenv.Dotenv;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;

public class ContactStorageDAO {

    private static final Dotenv dotenv = Dotenv.load();
    private static final String DB_URL = dotenv.get("DB_URL");
    private static final String DB_USER = dotenv.get("DB_USER");
    private static final String DB_PASSWORD = dotenv.get("DB_PASSWORD");

    static {
        if (DB_URL == null || DB_USER == null || DB_PASSWORD == null) {
            System.out.println("Please Initilize your .env file");
            System.out.println("Fill the requird DB_URL, DB_USER, DB_PASSWORD");
        }
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    public boolean addContact(Contact contact) throws SQLException, InvalidEnteryException {
        String sql = "INSERT INTO contacts(name,number) VALUES(?,?)";

        try (Connection connection = getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, contact.getName());
            preparedStatement.setLong(2, contact.getNumber());
            int count = preparedStatement.executeUpdate();

            if (count <= 0) {
                Contact contact2 = searchContact(count);
                if (contact2 != null)
                    System.out.println("The Number is Associated With Name : " + contact2.getName());
            }
            return count > 0;
        }
    }

    public Map<Long, Contact> getAllContacts() throws SQLException {
        Map<Long, Contact> contactEnterys = new HashMap<>();

        String sql = "SELECT * FROM contact";
        try (Connection connection = getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(sql);
                ResultSet results = preparedStatement.executeQuery();) {
            for (int line = 0; results.next(); line++) {
                String name = results.getString(1);
                long number = results.getLong(2);
                try {
                    Contact contact = new Contact(name, number);
                    contactEnterys.put(number, contact);
                } catch (InvalidEnteryException e) {
                    System.out.println("Invalid entery fount on line number : " + line);
                }
            }
        }
        return new HashMap<>(contactEnterys);
    }

    public Contact searchContact(long number) throws SQLException, InvalidEnteryException {

        String sql = "SELECT * FROM contacts WHERE number=?";
        Contact contact = null;

        try (Connection connection = getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setLong(1, number);
            try (ResultSet results = preparedStatement.executeQuery()) {
                if (results.next())
                    try {
                        contact = new Contact(results.getString(1), results.getLong(2));
                    } catch (InvalidEnteryException e) {
                        throw new InvalidEnteryException("Invalid Entery Found , " + e);
                    }
            }
            return contact;
        }
    }

    public boolean deleteContact(long number) throws SQLException, NoSuchElementException {

        String sql = "DELETE FROM contacts WHERE number=%?%";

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
