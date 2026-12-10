package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Member;

public class MemberDAO implements Repository<Member> {

    public void add(Member member) {
        String sql = "INSERT INTO members (name, email, password, due_alert, new_alert) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, member.getName());
            ps.setString(2, member.getEmail());
            ps.setString(3, member.getPassword());
            ps.setBoolean(4, member.isDueAlert());
            ps.setBoolean(5, member.isNewAlert());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                member.setId(keys.getInt(1));
            }
        } catch (SQLException e) {
            throw new DataException("Could not add member", e);
        }
    }

    public Member findById(int id) {
        String sql = "SELECT * FROM members WHERE id = ?";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return map(rs);
            }
            return null;
        } catch (SQLException e) {
            throw new DataException("Could not find member", e);
        }
    }

    public Member findByEmail(String email) {
        String sql = "SELECT * FROM members WHERE LOWER(email) = LOWER(?)";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return map(rs);
            }
            return null;
        } catch (SQLException e) {
            throw new DataException("Could not find member", e);
        }
    }

    public List<Member> findAll() {
        List<Member> list = new ArrayList<>();
        String sql = "SELECT * FROM members ORDER BY id";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            throw new DataException("Could not read members", e);
        }
        return list;
    }

    public void update(Member member) {
        String sql = "UPDATE members SET name = ?, email = ?, password = ?, due_alert = ?, new_alert = ? WHERE id = ?";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, member.getName());
            ps.setString(2, member.getEmail());
            ps.setString(3, member.getPassword());
            ps.setBoolean(4, member.isDueAlert());
            ps.setBoolean(5, member.isNewAlert());
            ps.setInt(6, member.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataException("Could not update member", e);
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM members WHERE id = ?";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataException("Could not delete member", e);
        }
    }

    public void addNotification(int memberId, String message) {
        String sql = "INSERT INTO notifications (member_id, message) VALUES (?, ?)";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            ps.setString(2, message);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataException("Could not save notification", e);
        }
    }

    public List<String> getNotifications(int memberId) {
        return readStrings("SELECT message FROM notifications WHERE member_id = ? ORDER BY id", memberId);
    }

    public void clearNotifications(int memberId) {
        runDelete("DELETE FROM notifications WHERE member_id = ?", memberId);
    }

    public void addSearch(int memberId, String text) {
        String sql = "INSERT INTO search_history (member_id, search_text) VALUES (?, ?)";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            ps.setString(2, text);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataException("Could not save search", e);
        }
    }

    public List<String> getSearches(int memberId) {
        return readStrings("SELECT search_text FROM search_history WHERE member_id = ? ORDER BY id", memberId);
    }

    private List<String> readStrings(String sql, int memberId) {
        List<String> list = new ArrayList<>();
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(rs.getString(1));
            }
        } catch (SQLException e) {
            throw new DataException("Could not read data", e);
        }
        return list;
    }

    private void runDelete(String sql, int memberId) {
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataException("Could not delete data", e);
        }
    }

    private Member map(ResultSet rs) throws SQLException {
        return new Member(rs.getInt("id"), rs.getString("name"), rs.getString("email"),
                rs.getString("password"), rs.getBoolean("due_alert"), rs.getBoolean("new_alert"));
    }
}
