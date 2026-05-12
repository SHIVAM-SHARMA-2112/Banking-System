package controller;

import dao.AuthDAO;
import service.AuthService;
import util.Alert;
import util.Validator;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

/**
 * Authentication Controller.
 * Handles login and logout operations.
 */
@WebServlet(name = "AuthController", urlPatterns = {"/login", "/logout"})
public class AuthController extends HttpServlet {
    private final AuthService authService = new AuthService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();

        if ("/login".equals(path)) {
            handleLogin(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();

        if ("/logout".equals(path)) {
            handleLogout(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void handleLogin(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {

        String role = request.getParameter("role"); // "admin" or "user"
        String username = request.getParameter("username"); // for admin: username; for user: accountNumber
        String password = request.getParameter("password");

        Alert alert = null;

        if (Validator.isBlank(username) || Validator.isBlank(password) || Validator.isBlank(role)) {
            alert = new Alert(Alert.Type.DANGER, "All fields are required");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/index.html");
            return;
        }

        boolean success = false;
        String redirectTarget = "";

        if ("admin".equals(role)) {
            model.User admin = authService.loginAdmin(username, password);
            System.out.println("AUTH CONTROLLER: Admin login attempt for username=" + username + " result=" + (admin != null ? "SUCCESS" : "FAILED"));
            if (admin != null) {
                // Invalidate any existing session to prevent fixation
                HttpSession oldSession = request.getSession(false);
                if (oldSession != null) {
                    oldSession.invalidate();
                }
                HttpSession session = request.getSession(true);
                session.setAttribute("user", admin);
                session.setAttribute("role", "ADMIN");
                session.setAttribute("name", admin.getUserName());
                System.out.println("AUTH CONTROLLER: Session created. role=ADMIN, name=" + admin.getUserName());
                success = true;
                redirectTarget = "/admin/panel";
            }
        } else if ("user".equals(role)) {
            model.User user = authService.loginUser(username, password);
            if (user != null) {
                HttpSession oldSession = request.getSession(false);
                if (oldSession != null) {
                    oldSession.invalidate();
                }
                HttpSession session = request.getSession(true);
                session.setAttribute("user", user);
                session.setAttribute("role", "USER");
                session.setAttribute("name", user.getUserName());
                session.setAttribute("accountNumber", user.getAccountNumber());
                success = true;
                redirectTarget = "/user/panel";
            }
        }

        if (success) {
            // Regenerate session to prevent fixation
            // (already new session because we called getSession(true) on new login)
            response.sendRedirect(request.getContextPath() + redirectTarget);
        } else {
            alert = new Alert(Alert.Type.DANGER, "Invalid credentials. Please try again.");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/index.html");
        }
    }

    private void handleLogout(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        response.sendRedirect(request.getContextPath() + "/index.html");
    }
}
