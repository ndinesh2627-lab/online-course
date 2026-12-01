package termly;
import com.google.gson.Gson;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Map;
import java.util.Set;

/** Student side. GET /complaints = my complaints. POST /complaints topic=...&courseId=...&message=... */
@WebServlet("/complaints")
public class ComplaintServlet extends HttpServlet {
    private static final Set<String> TOPICS = Set.of("Payment", "Course content", "Registration", "Certificate", "Technical problem", "Other");

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json;charset=UTF-8");
        int uid = (int) req.getSession().getAttribute("userId");
        try { res.getWriter().write(new Gson().toJson(new ComplaintDao().forUser(uid))); }
        catch (Exception e) { throw new IOException(e); }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json;charset=UTF-8");
        int uid = (int) req.getSession().getAttribute("userId");
        String topic = req.getParameter("topic"), msg = req.getParameter("message");
        if (!TOPICS.contains(topic) || msg == null || msg.trim().length() < 10 || msg.length() > 600) {
            res.setStatus(400);
            res.getWriter().write(new Gson().toJson(Map.of("ok", false, "message", "Pick a topic and describe the problem in 10 to 600 characters.")));
            return;
        }
        try {
            new ComplaintDao().add(uid, topic, req.getParameter("courseId"), msg.trim());
            res.getWriter().write(new Gson().toJson(Map.of("ok", true, "message", "Complaint sent. The registrar will reply here.")));
        } catch (Exception e) { throw new IOException(e); }
    }
}
