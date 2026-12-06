# Library Management System

A desktop Library Management System built with **Java Swing**. It manages books, members, and borrowing records through a tabbed graphical interface, and saves data to local files. No database or external libraries are needed.

## Features

- **Login screen** with a purple-themed interface
- **Book management**: add, edit, delete, and search by ISBN, title, or author
- **Member management**: add, edit, and delete members (IDs are suggested automatically, e.g. `MEM1001`)
- **Borrowing management**: issue a book to a member, record returns, and delete records
- **Availability tracking**: available copies and each member's borrowed-book count update automatically on borrow and return
- **Validation**:
  - Duplicate ISBNs and Member IDs are rejected
  - Total copies must be greater than 0
  - The due date must be after the borrow date
  - A member with active borrowings cannot be deleted
- **Service layer** with reusable search, borrowing, and fine-calculation logic
- **File-based storage** using Java serialization

## Tech Stack

| Component | Technology |
|-----------|------------|
| Language | Java 9 or higher |
| GUI | Swing / AWT |
| Storage | Java object serialization (`.dat` files) |
| Package | `org.example` |

## Project Structure

```
org.example
├── LibraryTest.java           # Application launcher (main entry point)
├── LoginForm.java             # Login screen
├── LibraryManagementGUI.java  # Main window with Books, Members, Borrowings tabs
├── Book.java                  # Book model
├── Member.java                # Member model
├── Borrowing.java             # Borrowing record model
├── FileManager.java           # Saves and loads data to .dat files
├── BookSearchService.java     # Book search logic
├── BorrowingService.java      # Borrowing logic and rule checks
└── FineCalculator.java        # Overdue fine calculation
```

## Data Models

| Class | Fields |
|-------|--------|
| `Book` | ISBN, title, author, genre, publication date, total copies, available copies |
| `Member` | Member ID, name, email, phone, member type, registration date, borrowed books count |
| `Borrowing` | Borrowing ID, book ISBN, member ID, borrow date, due date, return date, status |

**Enums**

- **Book genre:** `FICTION`, `NON_FICTION`, `SCIENCE`, `HISTORY`, `BIOGRAPHY`, `FANTASY`, `MYSTERY`, `ROMANCE`
- **Member type:** `STUDENT`, `FACULTY`, `REGULAR`, `PREMIUM`
- **Borrowing status:** `ACTIVE`, `RETURNED`, `OVERDUE`

## Services

### `BookSearchService`
- `searchByKeyword(keyword)`: case-insensitive match on title or author. Returns an empty list for a blank keyword.
- `searchByGenre(genre)`: returns all books of a genre.

### `BorrowingService`
`borrow(isbn, memberId, borrowDate, dueDate)` creates a borrowing record after checking that:
- the book and member exist
- at least one copy is available
- the member has not reached the **5-book limit**

It then updates the book's available copies and the member's borrowed count.

### `FineCalculator`
Charges **0.50 per overdue day**.

- Returned books are never fined.
- No fine is charged until the due date has passed.
- Fines count whole days between the due date and the check date.

```
fine = overdue days × 0.50
```

## Getting Started

### Prerequisites

- Java JDK 9 or higher
- An IDE (IntelliJ IDEA, Eclipse, NetBeans) or a terminal with `javac`

### Installation

```bash
git clone https://github.com/iffath-chy/Library-Management-System.git
cd Library-Management-System
```

### Run

**In an IDE:** open the project and run `LibraryTest.java`.

**From the terminal** (adjust the source path to match your folder layout):

```bash
javac -d out src/main/java/org/example/*.java
java -cp out org.example.LibraryTest
```

## Usage

1. Start the app and log in.

   | Username | Password |
   |----------|----------|
   | `admin` | `admin123` |

2. Use the three tabs:
   - **Books**: add, edit, delete, search, and refresh the book list
   - **Members**: manage library members
   - **Borrowings**: issue books (default loan period is 14 days) and return them
3. Save your work with **File → Save Data**.
4. Reload saved data with **File → Load Data**.

> **Important:** Changes are **not saved automatically**. Use **File → Save Data** before closing, or your changes will be lost.

## Data Storage

Data is saved in the folder where the app is run:

| File | Contents |
|------|----------|
| `books.dat` | All books |
| `members.dat` | All members |
| `borrowings.dat` | All borrowing records |

The files are created on first save and loaded automatically at startup. Delete them to reset the system.

## Known Limitations

- Login uses fixed demo credentials, not a user database.
- Serialized `.dat` files are not human-readable and can break if the model classes change.
- The GUI has its own borrow and search logic and does not yet use `BorrowingService`, `BookSearchService`, or `FineCalculator`. As a result, the 5-book limit is not enforced in the interface.
- Editing a book's total copies resets its available copies to the new total, even if some copies are currently borrowed.
- Borrowing IDs are generated from the record count (`BOR` + count + 1001), so deleting a record can produce a duplicate ID later.
- The `OVERDUE` status exists, but the Borrowings table does not update it or show fines yet.

## Future Improvements

- Connect the GUI to the service classes so the borrow limit, search, and fines work in the interface
- Secure authentication with hashed passwords and multiple users
- Switch to a database (SQLite or MySQL)
- Auto-save on exit
- Add real unit tests with JUnit
- Due-date reminders and reports

## Author

**mone-esha** · [GitHub](· [GitHub](https://github.com/mone-esha))
**iffath-chy** · [GitHub](https://github.com/iffath-chy)

## License

This project is licensed under the [MIT License](LICENSE).
