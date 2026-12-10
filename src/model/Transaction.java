package model;

import java.time.LocalDate;

public class Transaction extends LibraryItem {
    private int bookId;
    private int memberId;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private int fine;

    public Transaction(int id, int bookId, int memberId, LocalDate borrowDate, LocalDate dueDate, LocalDate returnDate, int fine) {
        super(id);
        this.bookId = bookId;
        this.memberId = memberId;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.fine = fine;
    }

    public Transaction(int bookId, int memberId, LocalDate borrowDate, LocalDate dueDate) {
        this(0, bookId, memberId, borrowDate, dueDate, null, 0);
    }

    public int getBookId() { return bookId; }
    public int getMemberId() { return memberId; }
    public LocalDate getBorrowDate() { return borrowDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public int getFine() { return fine; }

    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }
    public void setFine(int fine) { this.fine = fine; }

    public boolean isReturned() {
        return returnDate != null;
    }

    public String describe() {
        String returned = returnDate == null ? "Not returned" : returnDate.toString();
        return String.format("%-5d %-7d %-7d %-12s %-12s %-13s %d", id, bookId, memberId, borrowDate, dueDate, returned, fine);
    }

    public static String header() {
        return String.format("%-5s %-7s %-7s %-12s %-12s %-13s %s", "TxID", "BookID", "Member", "Borrowed", "Due", "Returned", "Fine");
    }
}
