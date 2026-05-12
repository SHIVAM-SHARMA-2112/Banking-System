package filter;

import util.CSRFGuard;
import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * CSRF protection filter.
 * Validates CSRF token on all state-changing requests (POST, PUT, DELETE).
 * Skips validation for safe methods (GET, HEAD, OPTIONS, TRACE) and public paths.
 */
public class CSRFFilter implements Filter {

    // Paths that don't require CSRF validation (public forms like login)
    private static final String[] EXCLUDED_PATHS = {
            "/login", "/userLogin", "/adminLogin",
            "/reset/", // Password reset endpoints (covers /reset, /reset/request, /reset/confirm)
            "/css/", "/js/", "/images/", "/webjars/"
    };

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // No initialization needed
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String method = req.getMethod().toUpperCase();
        String path = req.getRequestURI().substring(req.getContextPath().length());

        // Only protect state-changing methods
        if (!("POST".equals(method) || "PUT".equals(method) || "DELETE".equals(method))) {
            chain.doFilter(request, response);
            return;
        }

        // Skip excluded paths
        if (isExcludedPath(path)) {
            chain.doFilter(request, response);
            return;
        }

        // Check if session exists first
        HttpSession session = req.getSession(false);
        if (session == null) {
            // No session - user not logged in or session expired
            // Redirect to login with helpful message
            req.getSession(true); // Create a temporary session for the alert message
            req.getSession().setAttribute("alert",
                new util.Alert(util.Alert.Type.WARNING,
                "Your session has expired. Please log in again."));
            resp.sendRedirect(req.getContextPath() + "/index.html");
            return;
        }

        // Validate CSRF token
        if (!CSRFGuard.validateToken(req)) {
            // CSRF token missing or invalid - could be expired or tampered
            // Invalidate session for security and redirect to login
            session.invalidate();
            req.getSession(true); // Create new session for alert
            req.getSession().setAttribute("alert",
                new util.Alert(util.Alert.Type.DANGER,
                "Security token invalid or expired. Please log in again and try your action."));
            resp.sendRedirect(req.getContextPath() + "/index.html");
            return;
        }

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // Cleanup if needed
    }

    private boolean isExcludedPath(String path) {
        for (String excluded : EXCLUDED_PATHS) {
            if (excluded.endsWith("/")) {
                if (path.startsWith(excluded)) return true;
            } else if (path.equals(excluded)) {
                return true;
            }
        }
        // Also allow static resources
        if (path.matches(".*\\.(css|js|png|jpg|jpeg|gif|ico|svg|woff|ttf)$")) {
            return true;
        }
        return false;
    }
}
