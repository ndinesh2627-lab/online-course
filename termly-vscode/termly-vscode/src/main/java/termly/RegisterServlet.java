package termly;
import com.google.gson.Gson;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Map;

/** POST /register name, email, phone, password -> {ok, message}. 400 = invalid input, 409 = email already used. */
@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json;charset=UTF-8");
        String name = req.getParameter("name"), email = req.getParameter("email"),
               phone = req.getParameter("phone"), pw = req.getParameter("password");
        if (name == null || name.isBlank() || email == null || !email.contains("@") || pw == null || pw.length() < 6) {
            res.setStatus(400);
            res.getWriter().write(new Gson().toJson(Map.of("ok", false, "message", "Fill every field. The password needs 6 or more characters.")));
            return;
        }
        try {
            boolean ok = new UserDao().register(name.trim(), email.trim(), phone == null ? "" : phone.trim(), pw);
            if (!ok) res.setStatus(409);
            res.getWriter().write(new Gson().toJson(Map.of("ok", ok, "message", ok ? "Account created." : "That email already has an account. Sign in instead.")));
        } catch (Exception e) { throw new IOException(e); }
    }
}
