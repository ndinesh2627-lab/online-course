package termly;
import java.sql.*;
import java.util.*;

public class ComplaintDao {
    public void add(int userId, String topic, String courseId, String message) throws SQLException {
        String sql = "INSERT INTO complaints(user_id,topic,course_id,message) VALUES(?,?,?,?)";
        try (Connection c = DBUtil.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId); ps.setString(2, topic);
            ps.setString(3, courseId == null || courseId.isBlank() ? null : courseId);
            ps.setString(4, message);
            ps.executeUpdate();
        }
    }

    /** A student's own complaints, newest first. */
    public List<Map<String, Object>> forUser(int userId) throws SQLException {
        String sql = "SELECT id,topic,course_id AS courseId,message,status,reply,created_at AS createdAt FROM complaints WHERE user_id=? ORDER BY id DESC";
        try (Connection c = DBUtil.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) { return Rows.of(rs); }
        }
    }

    /** Registrar: every complaint with the student's name. */
    public List<Map<String, Object>> all() throws SQLException {
        String sql = "SELECT q.id,u.name AS student,u.email,q.topic,q.course_id AS courseId,q.message,q.status,q.reply,q.created_at AS createdAt " +
                "FROM complaints q JOIN users u ON u.id=q.user_id ORDER BY q.status='RESOLVED', q.id DESC";
        try (Connection c = DBUtil.get(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) { return Rows.of(rs); }
    }

    public boolean resolve(int complaintId, String reply) throws SQLException {
        String sql = "UPDATE complaints SET status='RESOLVED', reply=? WHERE id=? AND status='OPEN'";
        try (Connection c = DBUtil.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, reply == null || reply.isBlank() ? "Resolved by the registrar." : reply);
            ps.setInt(2, complaintId);
            return ps.executeUpdate() == 1;
        }
    }
}
