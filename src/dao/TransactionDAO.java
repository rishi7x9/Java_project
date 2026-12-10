package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.Transaction;

public class TransactionDAO implements Repository<Transaction> {

    public void add(Transaction t) {
        String sql = "INSERT INTO transactions (book_id, member_id, borrow_date, due_date) VALUES (?, ?, ?, ?)";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, t.getBookId());
            ps.setInt(2, t.getMemberId());
            ps.setDate(3, Date.valueOf(t.getBorrowDate()));
            ps.setDate(4, Date.valueOf(t.getDueDate()));
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                t.setId(keys.getInt(1));
            }
        } catch (SQLException e) {
            throw new DataException("Could not add transaction", e);
        }
    }

    public Transaction findById(int id) {
        List<Transaction> list = query("SELECT * FROM transactions WHERE id = ?", id);
        if (list.isEmpty()) {
            return null;
        }
        return list.get(0);
    }

    public List<Transaction> findAll() {
        return query("SELECT * FROM transactions ORDER BY id", null);
    }

    public List<Transaction> findByMember(int memberId) {
        return query("SELECT * FROM transactions WHERE member_id = ? ORDER BY id", memberId);
    }

    public List<Transaction> findActiveByMember(int memberId) {
        return query("SELECT * FROM transactions WHERE member_id = ? AND return_date IS NULL ORDER BY id", memberId);
    }

    public Transaction findActive(int memberId, int bookId) {
        List<Transaction> list = findActiveByMember(memberId);
        for (Transaction t : list) {
            if (t.getBookId() == bookId) {
                return t;
            }
        }
        return null;
    }

    public void update(Transaction t) {
        String sql = "UPDATE transactions SET due_date = ?, return_date = ?, fine = ? WHERE id = ?";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(t.getDueDate()));
            if (t.getReturnDate() == null) {
                ps.setNull(2, java.sql.Types.DATE);
            } else {
                ps.setDate(2, Date.valueOf(t.getReturnDate()));
            }
            ps.setInt(3, t.getFine());
            ps.setInt(4, t.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataException("Could not update transaction", e);
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM transactions WHERE id = ?";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataException("Could not delete transaction", e);
        }
    }

    private List<Transaction> query(String sql, Integer param) {
        List<Transaction> list = new ArrayList<>();
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (param != null) {
                ps.setInt(1, param);
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            throw new DataException("Could not read transactions", e);
        }
        return list;
    }

    private Transaction map(ResultSet rs) throws SQLException {
        Date returned = rs.getDate("return_date");
        LocalDate returnDate = null;
        if (returned != null) {
            returnDate = returned.toLocalDate();
        }
        return new Transaction(rs.getInt("id"), rs.getInt("book_id"), rs.getInt("member_id"),
                rs.getDate("borrow_date").toLocalDate(), rs.getDate("due_date").toLocalDate(), returnDate, rs.getInt("fine"));
    }
}
