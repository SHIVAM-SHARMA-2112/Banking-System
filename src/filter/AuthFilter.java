package filter;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Authentication filter that protects secured endpoints.
 * Ensures user is logged in and has appropriate role.
 */
public class AuthFilter implements Filter {
    // Public paths (no authentication required)
    private static final String[] PUBLIC_PATHS = {
            "/login", "/logout",
            "/Admin.html", "/User.html", "/index.html", "/Front.html",
            "/adminLogin", "/userLogin",
            "/reset", "/admin/recovery/", "/user/recover/",
            "/css/", "/js/", "/images/", "/webjars/"
    };

    // Admin-only paths (require ADMIN role)
    private static final String[] ADMIN_PATHS = {
            "/admin/", "/adminPanel"
    };

    // User-only paths (require USER role)
    private static final String[] USER_PATHS = {
            "/user/", "/userPanel"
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

        String path = req.getRequestURI().substring(req.getContextPath().length());

        // Check if path is public
        if (isPublicPath(path)) {
            chain.doFilter(request, response);
            return;
        }

        // Check session
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            // Not logged in - redirect to login
            System.out.println("AUTH FILTER: No session or user attribute. Path: " + path);
            resp.sendRedirect(req.getContextPath() + "/index.html");
            return;
        }

        // User is logged in - check role-based access
        String role = (String) session.getAttribute("role");
        System.out.println("AUTH FILTER: Path=" + path + " requiresUser=" + requiresUser(path) + " role=" + role);
        if (requiresAdmin(path) && !"ADMIN".equals(role)) {
            System.out.println("AUTH FILTER: Denying ADMIN access");
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Admin access required");
            return;
        }
        if (requiresUser(path) && !"USER".equals(role)) {
            System.out.println("AUTH FILTER: Denying USER access");
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "User access required");
            return;
        }

        // All good - proceed
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // Cleanup if needed
    }

    private boolean isPublicPath(String path) {
        // Exact matches
        for (String publicPath : PUBLIC_PATHS) {
            if (publicPath.endsWith("/")) {
                if (path.startsWith(publicPath)) return true;
            } else if (path.equals(publicPath)) {
                return true;
            }
        }
        // Also allow resources (css, js, images)
        if (path.matches(".*\\.(css|js|png|jpg|jpeg|gif|ico|svg)$")) {
            return true;
        }
        return false;
    }

    private boolean requiresAdmin(String path) {
        for (String adminPath : ADMIN_PATHS) {
            if (adminPath.endsWith("/")) {
                if (path.startsWith(adminPath)) return true;
            } else if (path.equals(adminPath)) {
                return true;
            }
        }
        return false;
    }

    private boolean requiresUser(String path) {
        for (String userPath : USER_PATHS) {
            if (userPath.endsWith("/")) {
                if (path.startsWith(userPath)) return true;
            } else if (path.equals(userPath)) {
                return true;
            }
        }
        return false;
    }
}
