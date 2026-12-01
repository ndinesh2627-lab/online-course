package termly;
import com.google.gson.Gson;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Map;

/** GET /session -> {user: {...}} or {user: null}.  POST /session -> signs out. */
@WebServlet("/session")
public class SessionServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json;charset=UTF-8");
        HttpSession s = req.getSession(false);
        Object id = s == null ? null : s.getAttribute("userId");
        try {
            Map<String, Object> user = id == null ? null : new UserDao().find((int) id);
            if (id != null && user == null) s.invalidate();          // account was deleted
            res.getWriter().write(user == null ? "{\"user\":null}" : new Gson().toJson(Map.of("user", user)));
        } catch (Exception e) { throw new IOException(e); }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json;charset=UTF-8");
        HttpSession s = req.getSession(false);
        if (s != null) s.invalidate();
        res.getWriter().write("{\"ok\":true}");
    }
}
