package service;

import dao.BookDAO;
import dao.MemberDAO;
import dao.TransactionDAO;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import model.Book;
import model.Member;
import model.Transaction;

public class LibraryService {
    public static final int LOAN_DAYS = 14;
    public static final int FINE_PER_DAY = 2;
    public static final int MAX_BOOKS = 3;

    private BookDAO bookDAO = new BookDAO();
    private MemberDAO memberDAO = new MemberDAO();
    private TransactionDAO transactionDAO = new TransactionDAO();

    public boolean checkLibrarian(String id, String password) {
        return id.equals("admin") && password.equals("admin123");
    }

    public Member loginMember(String email, String password) {
        Member member = memberDAO.findByEmail(email);
        if (member != null && member.getPassword().equals(password)) {
            return member;
        }
        return null;
    }

    public Book addBook(String title, String author, String isbn, String genre) {
        Book book = new Book(title, author, isbn, genre);
        bookDAO.add(book);
        return book;
    }

    public Book getBook(int id) {
        return bookDAO.findById(id);
    }

    public void editBook(int id, String title, String author, String isbn, String genre) throws LibraryException {
        Book book = bookDAO.findById(id);
        if (book == null) {
            throw new LibraryException("Book ID " + id + " not found.");
        }
        if (!title.isEmpty()) book.setTitle(title);
        if (!author.isEmpty()) book.setAuthor(author);
        if (!isbn.isEmpty()) book.setIsbn(isbn);
        if (!genre.isEmpty()) book.setGenre(genre);
        bookDAO.update(book);
    }

    public void deleteBook(int id) throws LibraryException {
        Book book = bookDAO.findById(id);
        if (book == null) {
            throw new LibraryException("Book ID " + id + " not found.");
        }
        if (!book.isAvailable()) {
            throw new LibraryException("This book is issued, so it cannot be deleted.");
        }
        bookDAO.delete(id);
    }

    public List<Book> getAllBooks() {
        return bookDAO.findAll();
    }

    public List<Book> getAvailableBooks() {
        return bookDAO.findAvailable();
    }

    public List<Book> searchBooks(Member member, String field, String keyword) {
        memberDAO.addSearch(member.getId(), field + ": " + keyword);
        List<Book> found = new ArrayList<>();
        for (Book book : bookDAO.findAll()) {
            if (book.matches(field, keyword)) {
                found.add(book);
            }
        }
        return found;
    }

    public Member registerMember(String name, String email, String password) throws LibraryException {
        checkEmail(email, 0);
        checkPassword(password);
        Member member = new Member(name, email, password);
        memberDAO.add(member);
        return member;
    }

    public Member getMember(int id) {
        return memberDAO.findById(id);
    }

    public List<Member> getAllMembers() {
        return memberDAO.findAll();
    }

    public void editMember(int id, String name, String email, String password) throws LibraryException {
        Member member = memberDAO.findById(id);
        if (member == null) {
            throw new LibraryException("Member ID " + id + " not found.");
        }
        updateProfile(member, name, email, password);
    }

    public void updateProfile(Member member, String name, String email, String password) throws LibraryException {
        if (!email.isEmpty()) checkEmail(email, member.getId());
        if (!password.isEmpty()) checkPassword(password);
        if (!name.isEmpty()) member.setName(name);
        if (!email.isEmpty()) member.setEmail(email);
        if (!password.isEmpty()) member.setPassword(password);
        memberDAO.update(member);
    }

    public void deleteMember(int id) throws LibraryException {
        if (memberDAO.findById(id) == null) {
            throw new LibraryException("Member ID " + id + " not found.");
        }
        if (transactionDAO.findActiveByMember(id).size() > 0) {
            throw new LibraryException("This member still has borrowed books.");
        }
        memberDAO.delete(id);
    }

    public void saveAlertSettings(Member member, boolean dueAlert, boolean newAlert) {
        member.setDueAlert(dueAlert);
        member.setNewAlert(newAlert);
        memberDAO.update(member);
    }

    public List<String> readNotifications(Member member) {
        List<String> messages = memberDAO.getNotifications(member.getId());
        memberDAO.clearNotifications(member.getId());
        return messages;
    }

    public int countNotifications(Member member) {
        return memberDAO.getNotifications(member.getId()).size();
    }

    public List<String> getSearchHistory(Member member) {
        return memberDAO.getSearches(member.getId());
    }

    public synchronized Transaction borrowBook(int memberId, int bookId) throws LibraryException {
        return borrowBook(memberId, bookId, LocalDate.now());
    }

    public synchronized Transaction borrowBook(int memberId, int bookId, LocalDate today) throws LibraryException {
        if (memberDAO.findById(memberId) == null) {
            throw new LibraryException("Member ID " + memberId + " not found.");
        }
        Book book = bookDAO.findById(bookId);
        if (book == null) {
            throw new LibraryException("Book ID " + bookId + " not found.");
        }
        if (!book.isAvailable()) {
            throw new BookNotAvailableException("Sorry, '" + book.getTitle() + "' is already issued.");
        }
        if (transactionDAO.findActiveByMember(memberId).size() >= MAX_BOOKS) {
            throw new LibraryException("Limit reached. A member can borrow only " + MAX_BOOKS + " books.");
        }
        Transaction t = new Transaction(bookId, memberId, today, today.plusDays(LOAN_DAYS));
        transactionDAO.add(t);
        book.setAvailable(false);
        book.setBorrowCount(book.getBorrowCount() + 1);
        bookDAO.update(book);
        return t;
    }

    public synchronized Transaction returnBook(int memberId, int bookId) throws LibraryException {
        return returnBook(memberId, bookId, LocalDate.now());
    }

    public synchronized Transaction returnBook(int memberId, int bookId, LocalDate today) throws LibraryException {
        Transaction t = transactionDAO.findActive(memberId, bookId);
        if (t == null) {
            throw new LibraryException("This member has not borrowed that book.");
        }
        t.setReturnDate(today);
        t.setFine(calculateFine(t.getDueDate(), today));
        transactionDAO.update(t);
        Book book = bookDAO.findById(bookId);
        book.setAvailable(true);
        bookDAO.update(book);
        return t;
    }

    public int calculateFine(LocalDate dueDate, LocalDate returnDate) {
        long lateDays = ChronoUnit.DAYS.between(dueDate, returnDate);
        if (lateDays <= 0) {
            return 0;
        }
        return (int) lateDays * FINE_PER_DAY;
    }

    public List<Transaction> getAllTransactions() {
        return transactionDAO.findAll();
    }

    public List<Transaction> getHistory(int memberId) {
        return transactionDAO.findByMember(memberId);
    }

    public List<Transaction> getActiveLoans(int memberId) {
        return transactionDAO.findActiveByMember(memberId);
    }

    public int countLoans(int memberId) {
        return transactionDAO.findActiveByMember(memberId).size();
    }

    public List<String> getDueAlerts(Member member, LocalDate today) {
        List<String> alerts = new ArrayList<>();
        if (!member.isDueAlert()) {
            return alerts;
        }
        for (Transaction t : transactionDAO.findActiveByMember(member.getId())) {
            String title = bookDAO.findById(t.getBookId()).getTitle();
            long daysLeft = ChronoUnit.DAYS.between(today, t.getDueDate());
            if (daysLeft < 0) {
                alerts.add("OVERDUE by " + (-daysLeft) + " day(s): '" + title + "' (fine so far Rs " + (-daysLeft * FINE_PER_DAY) + ")");
            } else if (daysLeft <= 2) {
                alerts.add("Due in " + daysLeft + " day(s): '" + title + "' (due " + t.getDueDate() + ")");
            }
        }
        return alerts;
    }

    public String report(LocalDate today) {
        List<Book> books = bookDAO.findAll();
        int available = 0;
        for (Book b : books) {
            if (b.isAvailable()) available++;
        }
        int overdue = 0;
        int fines = 0;
        for (Transaction t : transactionDAO.findAll()) {
            fines += t.getFine();
            if (!t.isReturned() && t.getDueDate().isBefore(today)) overdue++;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Total books   : ").append(books.size()).append("\n");
        sb.append("Available     : ").append(available).append("\n");
        sb.append("Issued        : ").append(books.size() - available).append("\n");
        sb.append("Overdue       : ").append(overdue).append("\n");
        sb.append("Members       : ").append(memberDAO.findAll().size()).append("\n");
        sb.append("Fines (Rs)    : ").append(fines).append("\n");
        sb.append("Borrow trend:\n");
        for (Book b : books) {
            sb.append(String.format("%-28s ", b.getTitle()));
            for (int i = 0; i < b.getBorrowCount(); i++) {
                sb.append("#");
            }
            sb.append(" ").append(b.getBorrowCount()).append("\n");
        }
        return sb.toString();
    }

    public void addSampleData() {
        if (!bookDAO.findAll().isEmpty()) {
            return;
        }
        addBook("Head First Java", "Kathy Sierra", "9780596009205", "Programming");
        addBook("Clean Code", "Robert Martin", "9780132350884", "Programming");
        addBook("Wings of Fire", "APJ Abdul Kalam", "9788173711466", "Biography");
        addBook("The Alchemist", "Paulo Coelho", "9780061122415", "Fiction");
        memberDAO.add(new Member("Demo Member", "member@test.com", "1234"));
    }

    private void checkEmail(String email, int ownId) throws LibraryException {
        if (!email.contains("@") || !email.contains(".") || email.contains(" ")) {
            throw new LibraryException("Email is not valid.");
        }
        Member other = memberDAO.findByEmail(email);
        if (other != null && other.getId() != ownId) {
            throw new LibraryException("Email is already used.");
        }
    }

    private void checkPassword(String password) throws LibraryException {
        if (password.length() < 4) {
            throw new LibraryException("Password must be at least 4 characters.");
        }
    }
}
