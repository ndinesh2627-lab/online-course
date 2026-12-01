package termly;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;

/** Everything except sign-in, sign-up and the public course list needs a session; /admin/* needs the ADMIN role. */
@WebFilter("/*")
public class AuthFilter implements Filter {
    @Override
    public void doFilter(ServletRequest rq, ServletResponse rs, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) rq;
        HttpServletResponse res = (HttpServletResponse) rs;
        String path = req.getServletPath();
        boolean open = path.isEmpty() || path.equals("/")                       // site home (context root)
                || path.equals("/login") || path.equals("/register") || path.equals("/session")
                || path.equals("/courses") && req.getParameter("id") == null
                || path.matches(".*\\.(html|jsp|css|js|png|jpg|jpeg|svg|ico|webp|woff2?)$");
        HttpSession s = req.getSession(false);
        boolean in = s != null && s.getAttribute("userId") != null;
        if (!open && !in) { res.sendError(401, "Sign in first."); return; }
        if (path.startsWith("/admin") && !(in && "ADMIN".equals(s.getAttribute("role")))) { res.sendError(403, "Registrar only."); return; }
        chain.doFilter(rq, rs);
    }
}
