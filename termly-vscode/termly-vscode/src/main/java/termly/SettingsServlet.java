package termly;
import com.google.gson.Gson;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Map;

/** POST /settings action=profile (name, phone) | password (current, next) | delete. Email can't be changed. */
@WebServlet("/settings")
public class SettingsServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json;charset=UTF-8");
        HttpSession s = req.getSession();
        int uid = (int) s.getAttribute("userId");
        String action = String.valueOf(req.getParameter("action"));
        try {
            UserDao dao = new UserDao();
            boolean ok = true;
            String msg = "Saved.";
            switch (action) {
                case "profile" -> dao.updateProfile(uid, req.getParameter("name").trim(), req.getParameter("phone").trim());
                case "password" -> {
                    String next = req.getParameter("next");
                    ok = next != null && next.length() >= 6 && dao.changePassword(uid, req.getParameter("current"), next);
                    msg = ok ? "Password updated." : "Current password is wrong, or the new one is under 6 characters.";
                }
                case "delete" -> {
                    ok = dao.delete(uid);
                    if (ok) { s.invalidate(); msg = "Your account has been deleted."; }
                }
                default -> { res.sendError(400); return; }
            }
            if (!ok) res.setStatus(400);
            res.getWriter().write(new Gson().toJson(Map.of("ok", ok, "message", msg)));
        } catch (Exception e) { throw new IOException(e); }
    }
}
