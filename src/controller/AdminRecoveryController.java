package controller;

import service.AuthService;
import util.Alert;
import util.Validator;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

/**
 * Admin Recovery Controller.
 * Handles admin password reset and username recovery.
 */
@WebServlet(name = "AdminRecoveryController", urlPatterns = {"/admin/recovery/*"})
public class AdminRecoveryController extends HttpServlet {
    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        if (pathInfo == null || "/forgot-password".equals(pathInfo)) {
            showForgotPasswordForm(request, response);
        } else if ("/forgot-username".equals(pathInfo)) {
            showForgotUsernameForm(request, response);
        } else if ("/reset-password".equals(pathInfo)) {
            showResetPasswordForm(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        if ("/forgot-password".equals(pathInfo)) {
            requestForgotPassword(request, response);
        } else if ("/forgot-username".equals(pathInfo)) {
            requestForgotUsername(request, response);
        } else if ("/reset-password".equals(pathInfo)) {
            resetPassword(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void showForgotPasswordForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/jsp/admin/forgotPassword.jsp").forward(request, response);
    }

    private void requestForgotPassword(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String username = request.getParameter("username");

        if (Validator.isBlank(username)) {
            Alert alert = new Alert(Alert.Type.DANGER, "Please enter your username.");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/admin/recovery/forgot-password");
            return;
        }

        // Check if admin exists
        if (!authService.adminExists(username)) {
            Alert alert = new Alert(Alert.Type.DANGER, "Username not found.");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/admin/recovery/forgot-password");
            return;
        }

        // Generate OTP
        String token = authService.generateAdminResetToken(username);
        if (token != null) {
            // In a real system, email the OTP
            // For demo, we'll store in session and redirect to reset page with OTP
            request.getSession().setAttribute("resetTokenDemo", token);
            Alert alert = new Alert(Alert.Type.SUCCESS,
                    "6-digit OTP generated. (Since email is disabled, your OTP is: " + token + ")");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/admin/recovery/reset-password?token=" + token);
        } else {
            Alert alert = new Alert(Alert.Type.DANGER, "Failed to generate OTP. Please try again.");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/admin/recovery/forgot-password");
        }
    }

    private void showResetPasswordForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String token = request.getParameter("token");
        if (Validator.isBlank(token)) {
            Alert alert = new Alert(Alert.Type.DANGER, "Missing reset token.");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/admin/recovery/forgot-password");
            return;
        }
        request.setAttribute("token", token);
        request.getRequestDispatcher("/WEB-INF/jsp/admin/resetPassword.jsp").forward(request, response);
    }

    private void resetPassword(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String token = request.getParameter("token");
        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");

        if (Validator.isBlank(token) || Validator.isBlank(newPassword) || Validator.isBlank(confirmPassword)) {
            Alert alert = new Alert(Alert.Type.DANGER, "All fields are required.");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/admin/recovery/forgot-password");
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            Alert alert = new Alert(Alert.Type.DANGER, "Passwords do not match.");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/admin/recovery/reset-password?token=" + token);
            return;
        }

        if (newPassword.length() < 6) {
            Alert alert = new Alert(Alert.Type.DANGER, "Password must be at least 6 characters.");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/admin/recovery/reset-password?token=" + token);
            return;
        }

        boolean success = authService.resetAdminPassword(token, newPassword);
        if (success) {
            Alert alert = new Alert(Alert.Type.SUCCESS, "Password reset successfully. You can now login with your new password.");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/Admin.html");
        } else {
            Alert alert = new Alert(Alert.Type.DANGER, "Invalid or expired reset token.");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/admin/recovery/forgot-password");
        }
    }

    private void showForgotUsernameForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/jsp/admin/forgotUsername.jsp").forward(request, response);
    }

    private void requestForgotUsername(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String email = request.getParameter("email");

        if (Validator.isBlank(email) || !Validator.isValidEmail(email)) {
            Alert alert = new Alert(Alert.Type.DANGER, "Please enter a valid email address.");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/admin/recovery/forgot-username");
            return;
        }

        String username = authService.findAdminUsernameByEmail(email);
        if (username != null) {
            // In production, email the username. For demo, show on screen.
            Alert alert = new Alert(Alert.Type.SUCCESS,
                    "Your username is: " + username);
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/Admin.html");
        } else {
            Alert alert = new Alert(Alert.Type.DANGER, "No admin account found with that email.");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/admin/recovery/forgot-username");
        }
    }
}
