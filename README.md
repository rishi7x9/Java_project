# Online Library Management System

CLI library system in Java. Data is stored in an embedded H2 database using JDBC.
No database installation needed. The driver is in `lib/h2.jar`.

## Run

Needs JDK 11 or newer.

Windows: double-click `run.bat`

Mac/Linux: `./run.sh`

Manual:

    javac -d out -cp "lib/*" <all .java files in src>
    java -cp "out;lib/*" Main        (Windows)
    java -cp "out:lib/*" Main        (Mac/Linux)

The database file is created in `data/` on the first run. Delete the `data` folder contents to reset.

Librarian login: admin / admin123

Member login: member@test.com / 1234

## Rules

14 days loan, Rs 2 per day fine, max 3 books per member.

## Structure

| Package | Files | Job |
|---|---|---|
| model | LibraryItem, Book, Member, Transaction, Searchable, Notifiable | Data classes, inheritance and interfaces |
| dao | Repository, BookDAO, MemberDAO, TransactionDAO, Database, DataException | Database access with JDBC |
| service | LibraryService, NotificationService, LibraryException, BookNotAvailableException | Business rules and background tasks |
| (root) | Main | Menus only |

## Concepts used

- **JDBC:** `DriverManager`, `PreparedStatement`, `ResultSet`, generated keys, try-with-resources. Tables: books, members, transactions, notifications, search_history (with foreign keys).
- **DAO layer:** `Repository<T>` interface implemented by `BookDAO`, `MemberDAO`, `TransactionDAO`.
- **Inheritance:** abstract `LibraryItem` is the parent of `Book`, `Member`, `Transaction`. `LibraryException` is the parent of `BookNotAvailableException`.
- **Polymorphism:** `describe()` is abstract in `LibraryItem` and each subclass prints itself differently. `Main.show()` prints any list of items through the parent type.
- **Interfaces:** `Searchable` (implemented by `Book`), `Notifiable` (implemented by `Member`).
- **Multithreading:** `NotificationService` uses an `ExecutorService` (fixed pool of 4 threads). Each notification is a `Runnable` task. Delivery counts use `ConcurrentHashMap` and `AtomicInteger`.
- **Synchronization:** `borrowBook` and `returnBook` in `LibraryService` are `synchronized`, so two threads cannot issue the same book.
- **Exceptions:** custom checked exceptions for business rules, a runtime `DataException` for database errors.
- **Collections:** `List`, `ArrayList`, `ConcurrentHashMap`.
