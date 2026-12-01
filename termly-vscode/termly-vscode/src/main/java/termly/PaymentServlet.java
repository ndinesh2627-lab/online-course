package termly;
import com.google.gson.Gson;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Map;

/**
 * POST /pay  courseId=...&gatewayPaymentId=...&last4=...
 * The amount always comes from the database, never from the browser.
 * DEMO MODE: any id starting with "DEMO-" is accepted. Before real use, replace verifyWithGateway with a call to your
 * payment gateway's server API (Razorpay, Stripe, ...) so card details are collected on the gateway's own page.
 */
@WebServlet("/pay")
public class PaymentServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json;charset=UTF-8");
        int uid = (int) req.getSession().getAttribute("userId");
        try {
            String[] v = verifyWithGateway(req.getParameter("gatewayPaymentId"), req.getParameter("last4"));   // {reference, last4} or null
            boolean ok = v != null && new RegistrationDao().markPaid(uid, req.getParameter("courseId"), v[0], v[1]);
            if (!ok) res.setStatus(402);
            res.getWriter().write(new Gson().toJson(Map.of("ok", ok, "message", ok ? "Payment received. Your seat is confirmed." : "Payment could not be verified, or this course is already paid.")));
        } catch (Exception e) { throw new IOException(e); }
    }

    private String[] verifyWithGateway(String paymentId, String last4) {
        if (paymentId == null || !paymentId.startsWith("DEMO-") || last4 == null || !last4.matches("\\d{4}")) return null;
        return new String[]{paymentId, last4};
    }
}
