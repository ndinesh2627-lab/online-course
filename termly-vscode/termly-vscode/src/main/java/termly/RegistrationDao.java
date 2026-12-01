package termly;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;

public class RegistrationDao {
    public static final int MAX_CREDITS = 21, FEE_PER_CREDIT = 1500;

    /** Register inside one transaction. Locks the course row so two students can't take the last seat. */
    public String register(int userId, String courseId) throws SQLException {
        try (Connection c = DBUtil.get()) {
            c.setAutoCommit(false);
            try {
                int credits, seats, day, slot;
                try (PreparedStatement ps = c.prepareStatement("SELECT credits,seats,day_of_week,slot FROM courses WHERE id=? FOR UPDATE")) {
                    ps.setString(1, courseId);
                    ResultSet rs = ps.executeQuery();
                    if (!rs.next()) return "No such course.";
                    credits = rs.getInt(1); seats = rs.getInt(2); day = rs.getInt(3); slot = rs.getInt(4);
                }
                if (count(c, "SELECT COUNT(*) FROM registrations WHERE course_id=?", courseId) >= seats)
                    return courseId + " is full. Pick another course or check back after a cancellation.";
                if (count(c, "SELECT COUNT(*) FROM registrations WHERE user_id=? AND course_id=?", userId, courseId) > 0)
                    return "You are already registered for " + courseId + ".";
                String clash = "SELECT COUNT(*) FROM registrations r JOIN courses k ON k.id=r.course_id WHERE r.user_id=? AND k.day_of_week=? AND k.slot=?";
                if (count(c, clash, userId, day, slot) > 0) return courseId + " overlaps a course you already registered for.";
                String sum = "SELECT COALESCE(SUM(k.credits),0) FROM registrations r JOIN courses k ON k.id=r.course_id WHERE r.user_id=?";
                if (count(c, sum, userId) + credits > MAX_CREDITS) return "That would pass the " + MAX_CREDITS + "-credit limit.";
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO registrations(user_id,course_id) VALUES(?,?)")) {
                    ps.setInt(1, userId); ps.setString(2, courseId);
                    ps.executeUpdate();
                }
                c.commit();
                return null;                                    // null = success
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public boolean cancel(int userId, String courseId) throws SQLException {
        String sql = "DELETE FROM registrations WHERE user_id=? AND course_id=? AND status<>'COMPLETED'";
        try (Connection c = DBUtil.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId); ps.setString(2, courseId);
            return ps.executeUpdate() == 1;
        }
    }

    /** Record a verified payment. The amount comes from the database, never from the browser. */
    public boolean markPaid(int userId, String courseId, String gatewayRef, String last4) throws SQLException {
        String sql = "UPDATE registrations r JOIN courses k ON k.id=r.course_id " +
                "SET r.status='REGISTERED', r.payment_ref=?, r.card_last4=?, r.amount=k.credits*?, r.paid_at=NOW() " +
                "WHERE r.user_id=? AND r.course_id=? AND r.status='PENDING_PAYMENT'";
        try (Connection c = DBUtil.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, gatewayRef); ps.setString(2, last4); ps.setBigDecimal(3, BigDecimal.valueOf(FEE_PER_CREDIT));
            ps.setInt(4, userId); ps.setString(5, courseId);
            return ps.executeUpdate() == 1;
        }
    }

    /** Student finishes the next lesson. At the last lesson the course completes and the certificate id is issued. */
    public String completeLesson(int userId, String courseId) throws SQLException {
        try (Connection c = DBUtil.get()) {
            c.setAutoCommit(false);
            try {
                String sel = "SELECT r.id,r.status,r.lessons_done,k.lessons FROM registrations r JOIN courses k ON k.id=r.course_id " +
                        "WHERE r.user_id=? AND r.course_id=? FOR UPDATE";
                int id, done, total;
                try (PreparedStatement ps = c.prepareStatement(sel)) {
                    ps.setInt(1, userId); ps.setString(2, courseId);
                    ResultSet rs = ps.executeQuery();
                    if (!rs.next()) return "You are not registered for " + courseId + ".";
                    if (!"REGISTERED".equals(rs.getString("status"))) return "Pay the course fee first to start learning, or the course is already finished.";
                    id = rs.getInt("id"); done = rs.getInt("lessons_done") + 1; total = rs.getInt("lessons");
                }
                String up = done >= total
                        ? "UPDATE registrations SET lessons_done=?, status='COMPLETED', completed_at=NOW(), certificate_id=CONCAT('CERT-',course_id,'-',LPAD(id,5,'0')) WHERE id=?"
                        : "UPDATE registrations SET lessons_done=? WHERE id=?";
                try (PreparedStatement ps = c.prepareStatement(up)) {
                    ps.setInt(1, Math.min(done, total)); ps.setInt(2, id);
                    ps.executeUpdate();
                }
                c.commit();
                return null;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /** Admin marks a paid course completed and a certificate id is issued. */
    public boolean complete(int userId, String courseId) throws SQLException {
        String sql = "UPDATE registrations SET status='COMPLETED', completed_at=NOW(), lessons_done=(SELECT lessons FROM courses WHERE id=course_id), " +
                "certificate_id=CONCAT('CERT-',course_id,'-',LPAD(id,5,'0')) " +
                "WHERE user_id=? AND course_id=? AND status='REGISTERED'";
        try (Connection c = DBUtil.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId); ps.setString(2, courseId);
            return ps.executeUpdate() == 1;
        }
    }

    /** Counts a certificate download (only for completed courses). */
    public boolean markDownloaded(int userId, String courseId) throws SQLException {
        String sql = "UPDATE registrations SET downloads=downloads+1, last_download=NOW() WHERE user_id=? AND course_id=? AND status='COMPLETED'";
        try (Connection c = DBUtil.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId); ps.setString(2, courseId);
            return ps.executeUpdate() == 1;
        }
    }

    /** Profile dashboard: registered courses, payment status and certificates for one student. */
    public List<Map<String, Object>> forUser(int userId) throws SQLException {
        String sql = "SELECT k.id AS courseId,k.name,k.credits,r.status,k.lessons,r.lessons_done AS lessonsDone,ROUND(100*r.lessons_done/k.lessons) AS percent,r.certificate_id AS certificateId,r.completed_at AS completedAt,k.dept,k.day_of_week AS day,k.slot,r.amount,r.payment_ref AS ref,r.paid_at AS paidAt,r.downloads,r.last_download AS lastDownload " +
                "FROM registrations r JOIN courses k ON k.id=r.course_id WHERE r.user_id=? ORDER BY r.id";
        try (Connection c = DBUtil.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) { return Rows.of(rs); }
        }
    }

    /** Registrar: every student's payment status. */
    public List<Map<String, Object>> payments() throws SQLException {
        String sql = "SELECT u.name AS student,u.email,r.user_id AS userId,k.id AS courseId,r.status,r.amount,r.payment_ref AS ref,r.card_last4 AS last4,r.paid_at AS paidAt,k.credits " +
                "FROM registrations r JOIN users u ON u.id=r.user_id JOIN courses k ON k.id=r.course_id ORDER BY r.id";
        try (Connection c = DBUtil.get(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) { return Rows.of(rs); }
    }

    private static long count(Connection c, String sql, Object... args) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < args.length; i++) ps.setObject(i + 1, args[i]);
            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getLong(1);
        }
    }
}
