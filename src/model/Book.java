package model;

public class Book extends LibraryItem implements Searchable {
    private String title;
    private String author;
    private String isbn;
    private String genre;
    private boolean available;
    private int borrowCount;

    public Book(int id, String title, String author, String isbn, String genre, boolean available, int borrowCount) {
        super(id);
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.genre = genre;
        this.available = available;
        this.borrowCount = borrowCount;
    }

    public Book(String title, String author, String isbn, String genre) {
        this(0, title, author, isbn, genre, true, 0);
    }

    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getIsbn() { return isbn; }
    public String getGenre() { return genre; }
    public boolean isAvailable() { return available; }
    public int getBorrowCount() { return borrowCount; }

    public void setTitle(String title) { this.title = title; }
    public void setAuthor(String author) { this.author = author; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public void setGenre(String genre) { this.genre = genre; }
    public void setAvailable(boolean available) { this.available = available; }
    public void setBorrowCount(int borrowCount) { this.borrowCount = borrowCount; }

    public boolean matches(String field, String keyword) {
        String text = genre;
        if (field.equals("title")) text = title;
        else if (field.equals("author")) text = author;
        return text.toLowerCase().contains(keyword.toLowerCase());
    }

    public String describe() {
        return String.format("%-4d %-28s %-20s %-14s %-12s %s", id, title, author, isbn, genre, available ? "Available" : "Issued");
    }

    public static String header() {
        return String.format("%-4s %-28s %-20s %-14s %-12s %s", "ID", "Title", "Author", "ISBN", "Genre", "Status");
    }
}
