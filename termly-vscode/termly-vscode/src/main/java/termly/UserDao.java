package termly;
import org.mindrot.jbcrypt.BCrypt;   // jBCrypt dependency
import java.sql.*;
import java.util.*;

public class UserDao {
    /** Saves a new student. Returns false if the email already exists. */
    public boolean register(String name, String email, String phone, String password) throws SQLException {
        String sql = "INSERT INTO users(name,email,phone,password_hash) VALUES(?,?,?,?)";
        try (Connection c = DBUtil.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, email.toLowerCase());
            ps.setString(3, phone);
            ps.setString(4, BCrypt.hashpw(password, BCrypt.gensalt(12)));
            ps.executeUpdate();
            return true;
        } catch (SQLIntegrityConstraintViolationException dup) {
            return false;
        }
    }

    /** Checks email and password. Returns {id, name, role} or null when they don't match. */
    public String[] login(String email, String password) throws SQLException {
        String sql = "SELECT id,name,role,password_hash FROM users WHERE email=?";
        try (Connection c = DBUtil.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email.toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && BCrypt.checkpw(password, rs.getString("password_hash")))
                    return new String[]{rs.getString("id"), rs.getString("name"), rs.getString("role")};
            }
        }
        return null;
    }

    public void updateProfile(int userId, String name, String phone) throws SQLException {
        try (Connection c = DBUtil.get(); PreparedStatement ps = c.prepareStatement("UPDATE users SET name=?, phone=? WHERE id=?")) {
            ps.setString(1, name); ps.setString(2, phone); ps.setInt(3, userId);
            ps.executeUpdate();
        }
    }

    /** Needs the current password. Returns false when it doesn't match. */
    public boolean changePassword(int userId, String current, String next) throws SQLException {
        try (Connection c = DBUtil.get(); PreparedStatement ps = c.prepareStatement("SELECT password_hash FROM users WHERE id=?")) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (!rs.next() || !BCrypt.checkpw(current, rs.getString(1))) return false;
        }
        try (Connection c = DBUtil.get(); PreparedStatement ps = c.prepareStatement("UPDATE users SET password_hash=? WHERE id=?")) {
            ps.setString(1, BCrypt.hashpw(next, BCrypt.gensalt(12))); ps.setInt(2, userId);
            return ps.executeUpdate() == 1;
        }
    }

    /** Removes a student; registrations and complaints go too (ON DELETE CASCADE). Admin accounts are never deleted here. */
    public boolean delete(int userId) throws SQLException {
        try (Connection c = DBUtil.get(); PreparedStatement ps = c.prepareStatement("DELETE FROM users WHERE id=? AND role='STUDENT'")) {
            ps.setInt(1, userId);
            return ps.executeUpdate() == 1;
        }
    }

    /** The signed-in user as sent to the browser (never includes the password hash). */
    public Map<String, Object> find(int id) throws SQLException {
        String sql = "SELECT id,name,email,phone,role,created_at AS joined FROM users WHERE id=?";
        try (Connection c = DBUtil.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                List<Map<String, Object>> l = Rows.of(rs);
                return l.isEmpty() ? null : l.get(0);
            }
        }
    }
}
