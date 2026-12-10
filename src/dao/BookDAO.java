package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Book;

public class BookDAO implements Repository<Book> {

    public void add(Book book) {
        String sql = "INSERT INTO books (title, author, isbn, genre) VALUES (?, ?, ?, ?)";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, book.getTitle());
            ps.setString(2, book.getAuthor());
            ps.setString(3, book.getIsbn());
            ps.setString(4, book.getGenre());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                book.setId(keys.getInt(1));
            }
        } catch (SQLException e) {
            throw new DataException("Could not add book", e);
        }
    }

    public Book findById(int id) {
        String sql = "SELECT * FROM books WHERE id = ?";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return map(rs);
            }
            return null;
        } catch (SQLException e) {
            throw new DataException("Could not find book", e);
        }
    }

    public List<Book> findAll() {
        return query("SELECT * FROM books ORDER BY id");
    }

    public List<Book> findAvailable() {
        return query("SELECT * FROM books WHERE available = TRUE ORDER BY id");
    }

    public void update(Book book) {
        String sql = "UPDATE books SET title = ?, author = ?, isbn = ?, genre = ?, available = ?, borrow_count = ? WHERE id = ?";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, book.getTitle());
            ps.setString(2, book.getAuthor());
            ps.setString(3, book.getIsbn());
            ps.setString(4, book.getGenre());
            ps.setBoolean(5, book.isAvailable());
            ps.setInt(6, book.getBorrowCount());
            ps.setInt(7, book.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataException("Could not update book", e);
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM books WHERE id = ?";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataException("Could not delete book", e);
        }
    }

    private List<Book> query(String sql) {
        List<Book> list = new ArrayList<>();
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            throw new DataException("Could not read books", e);
        }
        return list;
    }

    private Book map(ResultSet rs) throws SQLException {
        return new Book(rs.getInt("id"), rs.getString("title"), rs.getString("author"),
                rs.getString("isbn"), rs.getString("genre"), rs.getBoolean("available"), rs.getInt("borrow_count"));
    }
}
