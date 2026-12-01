package termly;
import java.sql.*;

public class DBUtil {
    // allowPublicKeyRetrieval is for local development with MySQL 8's default login method
    private static final String URL = "jdbc:mysql://localhost:3306/termly?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = pick("DB_USER", "root");
    private static final String PASS = pick("DB_PASS", "");

    // Load the MySQL driver explicitly so Tomcat's web app finds it, and fail with a clear message if the jar is missing.
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError("MySQL driver jar is missing from the app (check pom.xml): " + e.getMessage());
        }
    }

    /** Reads an environment variable first, then a -D JVM option (handy when Tomcat is started from NetBeans). */
    private static String pick(String key, String fallback) {
        String v = System.getenv(key);
        if (v == null) v = System.getProperty(key);
        return v == null ? fallback : v;
    }

    public static Connection get() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
