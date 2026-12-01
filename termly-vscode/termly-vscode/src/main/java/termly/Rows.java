package termly;
import java.sql.*;
import java.util.*;

/** Turns a ResultSet into a list of maps so servlets can send it as JSON. */
public class Rows {
    public static List<Map<String, Object>> of(ResultSet rs) throws SQLException {
        List<Map<String, Object>> out = new ArrayList<>();
        ResultSetMetaData m = rs.getMetaData();
        while (rs.next()) {
            Map<String, Object> row = new LinkedHashMap<>();
            for (int i = 1; i <= m.getColumnCount(); i++) {
                Object v = rs.getObject(i);
                // dates become plain "yyyy-MM-dd" text so Gson never has to serialise java.time objects
                if (v instanceof java.util.Date || v instanceof java.time.temporal.TemporalAccessor) v = String.valueOf(v).substring(0, 10);
                row.put(m.getColumnLabel(i), v);
            }
            out.add(row);
        }
        return out;
    }
}
