package termly;
import com.google.gson.Gson;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Map;

/**
 * Registrar only (AuthFilter enforces it).
 * GET  /admin/overview|students|progress|payments|complaints
 * POST /admin/addCourse|updateSeats|deleteCourse|complete|removeStudent|resolveComplaint
 */
@WebServlet("/admin/*")
public class AdminServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json;charset=UTF-8");
        try {
            Object body = switch (String.valueOf(req.getPathInfo())) {
                case "/payments" -> new RegistrationDao().payments();
                case "/overview" -> new StatsDao().overview();
                case "/students" -> new StatsDao().students();
                case "/progress" -> new StatsDao().progress();
                case "/complaints" -> new ComplaintDao().all();
                default -> null;
            };
            if (body == null) res.sendError(404); else res.getWriter().write(new Gson().toJson(body));
        } catch (Exception e) { throw new IOException(e); }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json;charset=UTF-8");
        String op = String.valueOf(req.getPathInfo()), id = req.getParameter("courseId");
        try {
            CourseDao courses = new CourseDao();
            boolean ok;
            switch (op) {
                case "/addCourse" -> ok = courses.add(req.getParameter("id").toUpperCase(), req.getParameter("name"), req.getParameter("dept"),
                        Integer.parseInt(req.getParameter("credits")), Integer.parseInt(req.getParameter("seats")),
                        Integer.parseInt(req.getParameter("day")), Integer.parseInt(req.getParameter("slot")), req.getParameter("desc"),
                        Integer.parseInt(req.getParameter("lessons")));
                case "/updateSeats" -> ok = courses.updateSeats(id, Integer.parseInt(req.getParameter("seats")));
                case "/deleteCourse" -> { courses.delete(id); ok = true; }
                case "/complete" -> ok = new RegistrationDao().complete(Integer.parseInt(req.getParameter("userId")), id);
                case "/removeStudent" -> ok = new UserDao().delete(Integer.parseInt(req.getParameter("userId")));
                case "/resolveComplaint" -> ok = new ComplaintDao().resolve(Integer.parseInt(req.getParameter("complaintId")), req.getParameter("reply"));
                default -> { res.sendError(404); return; }
            }
            if (!ok) res.setStatus(409);
            res.getWriter().write(new Gson().toJson(Map.of("ok", ok)));
        } catch (Exception e) { throw new IOException(e); }
    }
}
