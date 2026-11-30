# ContactBook

A command-line contact management application built with **Java 17**, **Maven**, and **MySQL**. Contacts are stored in MySQL, and the application can export them to a local CSV file.

## Features

- Add a contact with a name and a 10-digit phone number.
- View all saved contacts.
- Search contacts by name or phone number.
  - A complete 10-digit number performs an exact search.
  - A shorter number performs a partial (contains) search.
- Update a contact's name or phone number.
- Delete a contact by phone number.
- Export contacts to `data/LocalContacts.csv`.
- Validate contact names and phone numbers before database operations.
- Use prepared statements for SQL queries.

## Technology

- Java 17
- Maven
- MySQL
- JDBC (MySQL Connector/J)
- dotenv-java for loading database settings from `.env`
- JUnit 5 for unit tests

## Project structure

```text
src/
├── main/
│   ├── java/com/contact/book/
│   │   ├── App.java
│   │   ├── model/
│   │   │   └── Contact.java
│   │   ├── repository/
│   │   │   └── ContactStorageDAO.java
│   │   ├── service/
│   │   │   └── ContactService.java
│   │   ├── storage/
│   │   │   └── LocalStorage.java
│   │   └── util/
│   │       ├── FieldsChecker.java
│   │       └── InvalidEnteryException.java
│   └── resources/
│       └── schema.sql
└── test/
    └── java/com/contact/book/
        ├── model/
        │   └── ContactTest.java
        └── util/
            └── FieldsCheckerTest.java
```

The application uses a simple layered structure:

- **model** — represents a contact.
- **repository** — handles MySQL access through JDBC.
- **service** — coordinates validation and contact operations.
- **storage** — exports contact data to CSV.
- **util** — contains input validation and the custom validation exception.

## Requirements

- JDK 17 or newer
- Maven
- MySQL Server

Check the installed versions:

```bash
java -version
mvn -version
mysql --version
```

## Database setup

1. Start your MySQL server.
2. Run the SQL script from the project root:

   ```bash
   mysql -u YOUR_USER_NAME -p < src/main/resources/schema.sql
   ```

   The script creates the `contactdb` database and the `contacts` table. The phone number column is unique.

3. Copy the example environment file:

   ```bash
   cp .env.example .env
   ```

4. Edit `.env` and provide your local MySQL credentials:

   ```dotenv
   DB_URL=jdbc:mysql://localhost:3306/contactdb
   DB_USER=YOUR_USER_NAME
   DB_PASSWORD=YOUR_USER_PASSWORD
   ```

Keep `.env` private. It is ignored by Git; do not commit real database credentials.

## Build and run

From the project root:

```bash
mvn clean package
mvn exec:java
```

The application displays a menu in the terminal. Follow the prompts to manage contacts.

## Run tests

Run the automated unit tests with:

```bash
mvn test
```

The current unit tests cover contact construction and setters, name validation, and phone-number validation. They do not require a running MySQL server. Database repository operations are not integration-tested by this test suite.

## CSV export

Choose the export option in the application menu to write contacts to:

```text
data/LocalContacts.csv
```

The `data/` directory is ignored by Git so exported personal contact data is not accidentally committed.

## Notes

- Phone numbers are stored as strings, not numeric values, so leading zeroes are preserved.
- A complete 10-character number is treated as an exact lookup; other nonblank input is treated as a partial search.
- Partial searches use a contains pattern and may scan the contacts table as the dataset grows.
