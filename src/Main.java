import dao.DataException;
import dao.Database;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;
import model.Book;
import model.LibraryItem;
import model.Member;
import model.Transaction;
import service.LibraryException;
import service.LibraryService;
import service.NotificationService;

public class Main {
    private static LibraryService service = new LibraryService();
    private static NotificationService notifier = new NotificationService();
    private static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        try {
            Database.init();
            service.addSampleData();
            mainMenu();
        } catch (DataException e) {
            System.out.println("Database error: " + e.getMessage());
        } finally {
            notifier.shutdown();
        }
    }

    private static void mainMenu() {
        System.out.println("=== ONLINE LIBRARY MANAGEMENT SYSTEM ===");
        while (true) {
            System.out.println("\n--- MAIN MENU ---");
            System.out.println("1. Librarian login");
            System.out.println("2. Member login");
            System.out.println("3. Register as member");
            System.out.println("0. Exit");
            int choice = askInt("Choice: ");
            try {
                if (choice == 1) librarianLogin();
                else if (choice == 2) memberLogin();
                else if (choice == 3) register();
                else if (choice == 0) break;
                else System.out.println("Wrong choice");
            } catch (LibraryException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (DataException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        }
        System.out.println("Bye");
    }

    private static void register() throws LibraryException {
        String name = need("Name: ");
        String email = need("Email: ");
        String password = need("Password (min 4): ");
        Member m = service.registerMember(name, email, password);
        System.out.println("Registered. Your member ID is " + m.getId());
    }

    private static void librarianLogin() {
        String id = ask("Login ID: ");
        String password = ask("Password: ");
        if (!service.checkLibrarian(id, password)) {
            System.out.println("Wrong login");
            return;
        }
        while (true) {
            System.out.println("\n--- LIBRARIAN MENU ---");
            System.out.println("1. Add book");
            System.out.println("2. Edit book");
            System.out.println("3. Delete book");
            System.out.println("4. Show books");
            System.out.println("5. Add member");
            System.out.println("6. Edit member");
            System.out.println("7. Delete member");
            System.out.println("8. Show members");
            System.out.println("9. Issue book");
            System.out.println("10. Return book");
            System.out.println("11. Show transactions");
            System.out.println("12. Send notification (background threads)");
            System.out.println("13. Send due-date reminders to everyone");
            System.out.println("14. Report");
            System.out.println("0. Logout");
            int choice = askInt("Choice: ");
            try {
                if (choice == 1) addBook();
                else if (choice == 2) editBook();
                else if (choice == 3) deleteBook();
                else if (choice == 4) show(service.getAllBooks(), Book.header());
                else if (choice == 5) register();
                else if (choice == 6) editMember();
                else if (choice == 7) deleteMember();
                else if (choice == 8) show(service.getAllMembers(), Member.header());
                else if (choice == 9) issueBook();
                else if (choice == 10) returnBook();
                else if (choice == 11) show(service.getAllTransactions(), Transaction.header());
                else if (choice == 12) sendNotification();
                else if (choice == 13) sendReminders();
                else if (choice == 14) report();
                else if (choice == 0) return;
                else System.out.println("Wrong choice");
            } catch (LibraryException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (DataException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        }
    }

    private static void addBook() {
        String title = need("Title: ");
        String author = need("Author: ");
        String isbn = need("ISBN: ");
        String genre = need("Genre: ");
        Book book = service.addBook(title, author, isbn, genre);
        System.out.println("Book added. ID = " + book.getId());
    }

    private static void editBook() throws LibraryException {
        int id = askInt("Book ID: ");
        Book book = service.getBook(id);
        if (book == null) {
            System.out.println("Book not found");
            return;
        }
        System.out.println("Leave blank to keep old value");
        String title = ask("Title (" + book.getTitle() + "): ");
        String author = ask("Author (" + book.getAuthor() + "): ");
        String isbn = ask("ISBN (" + book.getIsbn() + "): ");
        String genre = ask("Genre (" + book.getGenre() + "): ");
        service.editBook(id, title, author, isbn, genre);
        System.out.println("Book updated");
    }

    private static void deleteBook() throws LibraryException {
        service.deleteBook(askInt("Book ID: "));
        System.out.println("Book deleted");
    }

    private static void editMember() throws LibraryException {
        int id = askInt("Member ID: ");
        Member m = service.getMember(id);
        if (m == null) {
            System.out.println("Member not found");
            return;
        }
        System.out.println("Leave blank to keep old value");
        String name = ask("Name (" + m.getName() + "): ");
        String email = ask("Email (" + m.getEmail() + "): ");
        String password = ask("Password: ");
        service.editMember(id, name, email, password);
        System.out.println("Member updated");
    }

    private static void deleteMember() throws LibraryException {
        service.deleteMember(askInt("Member ID: "));
        System.out.println("Member deleted");
    }

    private static void issueBook() throws LibraryException {
        int memberId = askInt("Member ID: ");
        int bookId = askInt("Book ID: ");
        Transaction t = service.borrowBook(memberId, bookId);
        System.out.println("Book issued. Due date: " + t.getDueDate());
    }

    private static void returnBook() throws LibraryException {
        int memberId = askInt("Member ID: ");
        int bookId = askInt("Book ID: ");
        printReturn(service.returnBook(memberId, bookId));
    }

    private static void sendNotification() throws LibraryException {
        System.out.println("1. Due date reminder  2. New arrival");
        int type = askInt("Type: ");
        if (type != 1 && type != 2) {
            System.out.println("Wrong type");
            return;
        }
        String message = need("Message: ");
        int memberId = askInt("Member ID (0 = all): ");
        int[] result = notifier.send(type, message, memberId);
        System.out.println("Sent to " + result[0] + " member(s), skipped " + result[1] + " (alerts off)");
    }

    private static void sendReminders() {
        int count = notifier.sendDueReminders(LocalDate.now());
        System.out.println(count + " reminder(s) sent");
    }

    private static void report() {
        System.out.println("\n=== REPORT " + LocalDate.now() + " ===");
        System.out.print(service.report(LocalDate.now()));
        System.out.println("Notifications sent this session: " + notifier.getTotalDelivered());
    }

    private static void memberLogin() throws LibraryException {
        String email = ask("Email: ");
        String password = ask("Password: ");
        Member member = service.loginMember(email, password);
        if (member == null) {
            System.out.println("Wrong login");
            return;
        }
        System.out.println("Welcome " + member.getName() + " (ID " + member.getId() + ")");
        for (String alert : service.getDueAlerts(member, LocalDate.now())) {
            System.out.println("! " + alert);
        }
        int waiting = service.countNotifications(member);
        if (waiting > 0) {
            System.out.println("You have " + waiting + " new notification(s). Choose option 8.");
        }
        memberMenu(member);
    }

    private static void memberMenu(Member member) {
        while (true) {
            System.out.println("\n--- MEMBER MENU ---");
            System.out.println("1. Search books");
            System.out.println("2. Borrow book");
            System.out.println("3. Return book");
            System.out.println("4. My history");
            System.out.println("5. My search history");
            System.out.println("6. Update profile");
            System.out.println("7. Notification settings");
            System.out.println("8. Read notifications");
            System.out.println("9. Show all books");
            System.out.println("0. Logout");
            int choice = askInt("Choice: ");
            try {
                if (choice == 1) search(member);
                else if (choice == 2) borrow(member);
                else if (choice == 3) giveBack(member);
                else if (choice == 4) show(service.getHistory(member.getId()), Transaction.header());
                else if (choice == 5) showSearches(member);
                else if (choice == 6) profile(member);
                else if (choice == 7) settings(member);
                else if (choice == 8) notifications(member);
                else if (choice == 9) show(service.getAllBooks(), Book.header());
                else if (choice == 0) return;
                else System.out.println("Wrong choice");
            } catch (LibraryException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (DataException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        }
    }

    private static void search(Member member) {
        System.out.println("1. Title  2. Author  3. Genre");
        int f = askInt("Search by: ");
        if (f < 1 || f > 3) {
            System.out.println("Wrong choice");
            return;
        }
        String[] fields = { "", "title", "author", "genre" };
        String keyword = need("Keyword: ");
        show(service.searchBooks(member, fields[f], keyword), Book.header());
    }

    private static void borrow(Member member) throws LibraryException {
        show(service.getAvailableBooks(), Book.header());
        int bookId = askInt("Book ID to borrow: ");
        Transaction t = service.borrowBook(member.getId(), bookId);
        System.out.println("Book borrowed. Return it by " + t.getDueDate());
    }

    private static void giveBack(Member member) throws LibraryException {
        List<Transaction> loans = service.getActiveLoans(member.getId());
        if (loans.isEmpty()) {
            System.out.println("You have no books to return");
            return;
        }
        show(loans, Transaction.header());
        int bookId = askInt("Book ID to return: ");
        printReturn(service.returnBook(member.getId(), bookId));
    }

    private static void showSearches(Member member) {
        List<String> list = service.getSearchHistory(member);
        if (list.isEmpty()) System.out.println("No searches yet");
        for (String s : list) System.out.println("- " + s);
    }

    private static void profile(Member member) throws LibraryException {
        System.out.println("Leave blank to keep old value");
        String name = ask("Name (" + member.getName() + "): ");
        String email = ask("Email (" + member.getEmail() + "): ");
        String password = ask("Password: ");
        service.updateProfile(member, name, email, password);
        System.out.println("Profile updated");
    }

    private static void settings(Member member) {
        boolean due = askYes("Due date alerts? (y/n): ");
        boolean newArrival = askYes("New arrival alerts? (y/n): ");
        service.saveAlertSettings(member, due, newArrival);
        System.out.println("Saved");
    }

    private static void notifications(Member member) {
        List<String> messages = service.readNotifications(member);
        if (messages.isEmpty()) System.out.println("No notifications");
        for (String m : messages) System.out.println("* " + m);
    }

    private static void show(List<? extends LibraryItem> items, String header) {
        if (items.isEmpty()) {
            System.out.println("Nothing found");
            return;
        }
        System.out.println(header);
        for (LibraryItem item : items) {
            System.out.println(item.describe());
        }
    }

    private static void printReturn(Transaction t) {
        System.out.println("Book returned");
        if (t.getFine() > 0) System.out.println("Late. Fine = Rs " + t.getFine());
        else System.out.println("No fine");
    }

    private static String ask(String text) {
        System.out.print(text);
        try {
            return sc.nextLine().trim();
        } catch (NoSuchElementException e) {
            notifier.shutdown();
            System.exit(0);
            return "";
        }
    }

    private static String need(String text) {
        String s = ask(text);
        while (s.isEmpty()) {
            System.out.println("Cannot be empty");
            s = ask(text);
        }
        return s;
    }

    private static int askInt(String text) {
        while (true) {
            try {
                return Integer.parseInt(ask(text));
            } catch (NumberFormatException e) {
                System.out.println("Enter a number");
            }
        }
    }

    private static boolean askYes(String text) {
        while (true) {
            String s = ask(text).toLowerCase();
            if (s.equals("y")) return true;
            if (s.equals("n")) return false;
            System.out.println("Type y or n");
        }
    }
}
