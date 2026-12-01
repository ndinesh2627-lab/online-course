package termly;
import com.google.gson.Gson;   // Gson dependency
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

/** GET /courses lists courses (with popular flag). GET /courses?id=CS101 returns details (sign-in required, see AuthFilter). */
@WebServlet("/courses")
public class CourseServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json;charset=UTF-8");
        try {
            String id = req.getParameter("id");
            Object body = id == null ? new CourseDao().list() : new CourseDao().find(id);
            if (body == null) { res.sendError(404, "No such course."); return; }
            res.getWriter().write(new Gson().toJson(body));
        } catch (Exception e) { throw new IOException(e); }
    }
}
