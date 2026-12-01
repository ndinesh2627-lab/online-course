package termly;
import com.google.gson.Gson;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Map;

/** POST /login email, password -> {ok, user} or 401 {ok:false, message}. */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json;charset=UTF-8");
        String email = req.getParameter("email"), pw = req.getParameter("password");
        try {
            String[] u = (email == null || pw == null) ? null : new UserDao().login(email.trim(), pw);
            if (u == null) {
                res.setStatus(401);
                res.getWriter().write(new Gson().toJson(Map.of("ok", false, "message", "Email or password is wrong. Check both or create an account.")));
                return;
            }
            if (req.getSession(false) != null) req.changeSessionId();   // stops session fixation
            HttpSession s = req.getSession();
            int id = Integer.parseInt(u[0]);
            s.setAttribute("userId", id);
            s.setAttribute("name", u[1]);
            s.setAttribute("role", u[2]);
            res.getWriter().write(new Gson().toJson(Map.of("ok", true, "user", new UserDao().find(id))));
        } catch (Exception e) { throw new IOException(e); }
    }
}
