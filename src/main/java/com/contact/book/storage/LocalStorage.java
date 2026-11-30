package com.contact.book.storage;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

import com.contact.book.model.Contact;

public class LocalStorage {
    private static final String CSV = "LocalContacts.csv";
    private static final String DIR = "data";

    private static boolean createDirIfNotExist() throws IOException {
        File file = new File(DIR);

        if (!file.exists() && !file.mkdirs())
            throw new IOException("Fail to Initialize local directory");

        return file.isDirectory();
    }

    public static void saveContactsLocally(List<Contact> contacts) throws IOException {

        if (!createDirIfNotExist()) {
            throw new IOException("path is not a valid Directory");
        }

        File file = new File(DIR + "/" + CSV);
        if (!file.exists() && !file.createNewFile()) {
            throw new IOException("Could not create file: " + file.getPath());
        }

        try (FileWriter writer = new FileWriter(file, false)) {
            String newLine = System.lineSeparator();
            writer.write("Name, Number " + newLine);
            if (contacts.isEmpty()) {
                System.out.println("There not records");
                return;
            }
            for (Contact contact : contacts) {
                String name = contact.getName().replace("\"", "\"\"");
                writer.write("\"" + name + "\"" + ", " + contact.getNumber() + newLine);
            }
            System.out.println("Contacts Are Saved Locally");
        }
    }
}
