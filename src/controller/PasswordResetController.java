package controller;

import service.AuthService;
import util.Alert;
import util.Validator;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

/**
 * Password Reset Controller.
 * Handles forgot password flow: request reset (by account/email), show reset form, process reset.
 */
@WebServlet(name = "PasswordResetController", urlPatterns = {"/reset/*"})
public class PasswordResetController extends HttpServlet {
    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        if (pathInfo == null || "/".equals(pathInfo)) {
            // Show request form
            request.getRequestDispatcher("/WEB-INF/jsp/common/resetRequest.jsp").forward(request, response);
        } else if ("/confirm".equals(pathInfo)) {
            // Show reset form with token
            String token = request.getParameter("token");
            if (Validator.isBlank(token)) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing token");
                return;
            }
            request.setAttribute("token", token);
            request.getRequestDispatcher("/WEB-INF/jsp/common/resetConfirm.jsp").forward(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        if ("/request".equals(pathInfo)) {
            requestReset(request, response);
        } else if ("/confirm".equals(pathInfo)) {
            confirmReset(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void requestReset(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String identifier = request.getParameter("identifier"); // account number or email
        if (Validator.isBlank(identifier)) {
            Alert alert = new Alert(Alert.Type.DANGER, "Please enter account number or email.");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/reset");
            return;
        }

        String token = authService.generatePasswordResetToken(identifier);
        if (token != null) {
            // In a real system, send email with OTP here (email feature deferred)
            // For now, we'll just store the OTP in session to simulate sending
            // In production, the user would receive an email with the 6-digit code
            request.getSession().setAttribute("resetTokenDemo", token);
            Alert alert = new Alert(Alert.Type.SUCCESS,
                    "6-digit OTP generated. (Since email is disabled, your OTP is: " + token + ")");
            request.getSession().setAttribute("alert", alert);
            // Redirect to a page where user can enter OTP and new password
            response.sendRedirect(request.getContextPath() + "/reset/confirm?token=" + token);
        } else {
            Alert alert = new Alert(Alert.Type.DANGER, "Account not found or email mismatch.");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/reset");
        }
    }

    private void confirmReset(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String token = request.getParameter("token");
        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");

        if (Validator.isBlank(token) || Validator.isBlank(newPassword) || Validator.isBlank(confirmPassword)) {
            Alert alert = new Alert(Alert.Type.DANGER, "All fields are required.");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/reset/confirm?token=" + token);
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            Alert alert = new Alert(Alert.Type.DANGER, "Passwords do not match.");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/reset/confirm?token=" + token);
            return;
        }

        if (newPassword.length() < 6) {
            Alert alert = new Alert(Alert.Type.DANGER, "Password must be at least 6 characters.");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/reset/confirm?token=" + token);
            return;
        }

        boolean success = authService.resetPassword(token, newPassword);
        if (success) {
            Alert alert = new Alert(Alert.Type.SUCCESS, "Password reset successfully. You can now login with your new password.");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/index.html");
        } else {
            Alert alert = new Alert(Alert.Type.DANGER, "Invalid or expired reset token.");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/reset");
        }
    }
}
