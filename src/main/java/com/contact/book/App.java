package com.contact.book;

import com.contact.book.repository.ContactStorageDAO;
import com.contact.book.service.ContactService;
import com.contact.book.util.InvalidEnteryException;

import java.io.EOFException;
import java.io.IOException;
import java.sql.SQLException;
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
            } catch (NumberFormatException | InvalidEnteryException e) {
                System.out.println("Invalid Input : " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("Server Data Handeling Exception : " + e);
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

    public static void runMenu(String option)
            throws InvalidEnteryException, NumberFormatException, SQLException, IOException {
        switch (option) {
            case "1" -> {
                String name = takeInput("Enter Name : ");
                Long number = Long.parseLong(takeInput("Enter Number : "));
                service.addContact(name, number);
            }

            case "2" -> {
                var contacts = service.getAllContacts();
                if (contacts.isEmpty()) {
                    System.out.println("No contacts available.");
                } else {
                    System.out.println("Avilable Contacts are -> ");
                    contacts.forEach(System.out::println);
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
                    Long number = Long.parseLong(takeInput("Enter Number : "));
                    service.searchForNumber(number);
                } else
                    System.out.println("Not a Valid Type");
            }

            case "4" -> {
                System.out.println("1. Update the Name");
                System.out.println("2: Update the Number ");
                String type = takeInput("TYPE : ");

                if (type != "1" && type != "2") {
                    System.out.println("Not a Valid Type");
                    return;
                }
                Long OGNumber = Long.parseLong(takeInput("Enter originalNumber : "));
                if (type.equals("1")) {
                    String name = takeInput("Enter newName : ");
                    service.updateName(name, OGNumber);

                } else if (type.equals("2")) {
                    Long newNumber = Long.parseLong(takeInput("Enter newNumber : "));
                    service.updateNumber(OGNumber, newNumber);
                }
            }

            case "5" -> {
                Long number = Long.parseLong(takeInput("Enter Number : "));
                service.deleteContact(number);
            }

            case "6" -> service.saveContactsLocally();

            case "7" -> {
                try {
                    service.saveContactsLocally();
                    System.out.println("Good Bye!");
                    isEnd = true;
                } catch (SQLException e) {
                    throw new RuntimeException("Fail to Save " + e);
                }
            }

            default -> System.out.println("Pleace Enter between [1-7] ");
        }
    }
}