package termly;
import java.sql.*;
import java.util.*;

/** Read-only queries behind the registrar's Overview, Students and Progress screens. */
public class StatsDao {
    public Map<String, Object> overview() throws SQLException {
        String sql = "SELECT " +
                "(SELECT COUNT(*) FROM users WHERE role='STUDENT') AS students," +
                "(SELECT COUNT(*) FROM courses) AS courses," +
                "(SELECT COUNT(*) FROM registrations) AS registrations," +
                "(SELECT COALESCE(SUM(amount),0) FROM registrations WHERE status<>'PENDING_PAYMENT') AS feesCollected," +
                "(SELECT COALESCE(SUM(k.credits*" + RegistrationDao.FEE_PER_CREDIT + "),0) FROM registrations r JOIN courses k ON k.id=r.course_id WHERE r.status='PENDING_PAYMENT') AS feesOutstanding," +
                "(SELECT COUNT(*) FROM registrations WHERE status='COMPLETED') AS completed," +
                "(SELECT COUNT(*) FROM complaints WHERE status='OPEN') AS openComplaints";
        try (Connection c = DBUtil.get(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            return Rows.of(rs).get(0);
        }
    }

    public List<Map<String, Object>> students() throws SQLException {
        String sql = "SELECT u.id,u.name,u.email,u.phone,u.created_at AS joined,COUNT(r.id) AS courses," +
                "COALESCE(ROUND(AVG(100*r.lessons_done/k.lessons)),0) AS avgProgress " +
                "FROM users u LEFT JOIN registrations r ON r.user_id=u.id LEFT JOIN courses k ON k.id=r.course_id " +
                "WHERE u.role='STUDENT' GROUP BY u.id ORDER BY u.name";
        try (Connection c = DBUtil.get(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) { return Rows.of(rs); }
    }

    public List<Map<String, Object>> progress() throws SQLException {
        String sql = "SELECT u.id AS userId,u.name AS student,k.id AS courseId,r.status,r.lessons_done AS lessonsDone,k.lessons," +
                "ROUND(100*r.lessons_done/k.lessons) AS percent,r.certificate_id AS certificateId,k.name AS courseName,k.credits,r.completed_at AS completedAt " +
                "FROM registrations r JOIN users u ON u.id=r.user_id JOIN courses k ON k.id=r.course_id ORDER BY u.name,k.id";
        try (Connection c = DBUtil.get(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) { return Rows.of(rs); }
    }
}
