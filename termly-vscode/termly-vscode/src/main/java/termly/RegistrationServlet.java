package termly;
import com.google.gson.Gson;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Map;

/** GET = the student's dashboard data. POST action=register|cancel|lesson|download&courseId=... */
@WebServlet("/registrations")
public class RegistrationServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json;charset=UTF-8");
        int uid = (int) req.getSession().getAttribute("userId");
        try { res.getWriter().write(new Gson().toJson(new RegistrationDao().forUser(uid))); }
        catch (Exception e) { throw new IOException(e); }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json;charset=UTF-8");
        int uid = (int) req.getSession().getAttribute("userId");
        String course = req.getParameter("courseId"), action = req.getParameter("action");
        try {
            RegistrationDao dao = new RegistrationDao();
            String error = null;
            if ("register".equals(action)) error = dao.register(uid, course);
            else if ("download".equals(action)) { if (!dao.markDownloaded(uid, course)) error = "Certificate not available yet."; }
            else if ("lesson".equals(action)) error = dao.completeLesson(uid, course);
            else if ("cancel".equals(action) && !dao.cancel(uid, course)) error = "Nothing to cancel, or the course is already completed.";
            if (error != null) res.setStatus(409);
            res.getWriter().write(new Gson().toJson(Map.of("ok", error == null, "message", error == null ? "Done." : error)));
        } catch (Exception e) { throw new IOException(e); }
    }
}
