package termly;
import java.sql.*;
import java.util.*;

public class CourseDao {
    /** All courses with seats taken, plus a popular flag for the 3 most-registered (at least 3 each). */
    public List<Map<String, Object>> list() throws SQLException {
        String sql = "SELECT c.*, COUNT(r.id) AS taken FROM courses c LEFT JOIN registrations r ON r.course_id=c.id GROUP BY c.id";
        try (Connection c = DBUtil.get(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            List<Map<String, Object>> rows = Rows.of(rs);
            rows.sort((a, b) -> Long.compare((Long) b.get("taken"), (Long) a.get("taken")));
            for (int i = 0; i < rows.size(); i++)
                rows.get(i).put("popular", i < 3 && (Long) rows.get(i).get("taken") >= 3);
            return rows;
        }
    }

    public Map<String, Object> find(String id) throws SQLException {
        String sql = "SELECT c.*, COUNT(r.id) AS taken FROM courses c LEFT JOIN registrations r ON r.course_id=c.id WHERE c.id=? GROUP BY c.id";
        try (Connection c = DBUtil.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                List<Map<String, Object>> r = Rows.of(rs);
                return r.isEmpty() ? null : r.get(0);
            }
        }
    }

    public boolean add(String id, String name, String dept, int credits, int seats, int day, int slot, String desc, int lessons) throws SQLException {
        String sql = "INSERT INTO courses(id,name,dept,credits,seats,day_of_week,slot,description,lessons) VALUES(?,?,?,?,?,?,?,?,?)";
        try (Connection c = DBUtil.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, id); ps.setString(2, name); ps.setString(3, dept); ps.setInt(4, credits);
            ps.setInt(5, seats); ps.setInt(6, day); ps.setInt(7, slot); ps.setString(8, desc); ps.setInt(9, lessons);
            ps.executeUpdate();
            return true;
        } catch (SQLIntegrityConstraintViolationException dup) {
            return false;
        }
    }

    /** Seats can't drop below the number of students already registered. */
    public boolean updateSeats(String id, int seats) throws SQLException {
        String sql = "UPDATE courses SET seats=? WHERE id=? AND ?>=(SELECT COUNT(*) FROM registrations WHERE course_id=?)";
        try (Connection c = DBUtil.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, seats); ps.setString(2, id); ps.setInt(3, seats); ps.setString(4, id);
            return ps.executeUpdate() == 1;
        }
    }

    public void delete(String id) throws SQLException {   // registrations go too (ON DELETE CASCADE)
        try (Connection c = DBUtil.get(); PreparedStatement ps = c.prepareStatement("DELETE FROM courses WHERE id=?")) {
            ps.setString(1, id);
            ps.executeUpdate();
        }
    }
}
