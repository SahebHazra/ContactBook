package com.contact.book;

import com.contact.book.model.Contact;
import com.contact.book.repository.ContactStorageDAO;
import com.contact.book.service.ContactService;
import com.contact.book.util.InvalidEnteryException;
import com.mysql.cj.exceptions.UnableToConnectException;

import java.io.EOFException;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class App {
    private static boolean isEnd;
    private static ContactService service;
    private static final Scanner sc = new Scanner(System.in);

    public static void menu() {
        System.out.println("--------------------------------------");
        System.out.println("1. Add a new contact.");
        System.out.println("2. View all contacts.");
        System.out.println("3. Search for contact");
        System.out.println("4. Update contact details.");
        System.out.println("5. Delete a contact.");
        System.out.println("6. Save contacts in a text file.");
        System.out.println("7. Exit.");
    }

    public static void main(String args[]) {
        try {
            ContactStorageDAO contactStorageDAO = new ContactStorageDAO();
            service = new ContactService(contactStorageDAO);
        } catch (Exception e) {
            System.out.println(e);
        }

        if (service == null) {
            System.out.println("Contact Service has Not Initialized");
            return;
        }

        while (!isEnd) {
            menu();
            System.out.print("\nChoose : ");
            try {
                String option = sc.nextLine().trim();
                runMenu(option);
            } catch (InvalidEnteryException e) {
                System.out.println(e);
            } catch (SQLException e) {
                System.out.println("Server Data Handeling Exception : " + e.getMessage());
            } catch (NoSuchElementException | EOFException e) {
                System.out.println("Program Tarmineted Forcefully : " + e.getMessage());
                return;
            } catch (IOException e) {
                System.out.println("File System Error : " + e.getMessage());
            } catch (Exception e) {
                e.printStackTrace();
                return;
            }
        }

    }

    public static String takeInput(String message) {
        System.out.print(message);
        String input = sc.nextLine();
        return input;
    }

    public static long getInputOfLong(String message) {
        int turn = 1;
        for (; turn < 4; turn++) {
            try {
                if (turn > 1)
                    System.out.print("Try " + turn + " : ");
                return Long.parseLong(takeInput(message));
            } catch (NumberFormatException e) {
                System.out.println("Invalid Input type -> " + e);
            }
        }
        System.out.println("Enterd wrong input " + (turn - 1) + " times");
        return Long.MIN_VALUE;
    }

    public static void runMenu(String option)
            throws InvalidEnteryException, SQLException, IOException {
        switch (option) {
            case "1" -> {
                String name = takeInput("Enter Name : ");
                Long number = getInputOfLong("Enter Number : ");
                if (number == Long.MIN_VALUE)
                    return;
                service.addContact(name, number);
            }

            case "2" -> {
                List<Contact> contacts = service.getAllContacts();
                if (contacts.isEmpty()) {
                    System.out.println("No contacts available.");
                } else {
                    System.out.println("Avilable Contacts are -> ");
                    int i = 1;
                    for (Contact contact : contacts) {
                        System.out.println((i++) + " : " + contact);
                    }
                }
            }

            case "3" -> {
                System.out.println("1. Search by Name");
                System.out.println("2: Search by Number ");
                String type = takeInput("TYPE : ");

                if (type.equals("1")) {
                    String name = takeInput("Enter Name : ");
                    service.searchForName(name);
                } else if (type.equals("2")) {
                    Long number = getInputOfLong("Enter Number : ");
                    if (number == Long.MIN_VALUE)
                        return;
                    service.searchForNumber(number);
                } else
                    System.out.println("Not a Valid Type");
            }

            case "4" -> {
                System.out.println("1. Update the Name");
                System.out.println("2: Update the Number ");
                String type = takeInput("TYPE : ");

                if (!type.equals("1") && !type.equals("2")) {
                    System.out.println("Not a Valid Type");
                    return;
                }

                Long oldNumber = getInputOfLong("Enter oldNumber : ");
                if (oldNumber == Long.MIN_VALUE)
                    return;

                if (type.equals("1")) {
                    String name = takeInput("Enter Name : ");
                    service.updateName(name, oldNumber);
                } else if (type.equals("2")) {
                    Long newNumber = getInputOfLong("Enter newNumber : ");
                    if (newNumber == Long.MIN_VALUE)
                        return;
                    service.updateNumber(oldNumber, newNumber);
                }
            }

            case "5" -> {
                Long number = getInputOfLong("Enter Number : ");
                if (number == Long.MIN_VALUE)
                    return;
                service.deleteContact(number);
            }

            case "6" -> service.saveContactsLocally();

            case "7" -> {
                try {
                    service.saveContactsLocally();
                    System.out.println("Good Bye!");
                    isEnd = true;
                } catch (SQLException e) {
                    throw new UnableToConnectException(e);
                }
            }

            default -> System.out.println("Pleace Enter between [1-7] ");
        }
    }
}