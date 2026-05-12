package controller;

import model.User;
import service.AccountService;
import service.AuthService;
import util.Alert;
import util.Validator;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

/**
 * Profile Controller.
 * Handles user profile management: view/edit profile, change password, set/change PIN.
 */
@WebServlet(name = "ProfileController", urlPatterns = {"/profile/*"})
public class ProfileController extends HttpServlet {
    private final AuthService authService = new AuthService();
    private final AccountService accountService = new AccountService();

    private boolean isUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null && "USER".equals(session.getAttribute("role"));
    }

    private String getAccountNumber(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            return (String) session.getAttribute("accountNumber");
        }
        return null;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!isUser(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String pathInfo = request.getPathInfo();
        if (pathInfo == null || "/".equals(pathInfo)) {
            showProfile(request, response);
        } else if ("/set-pin".equals(pathInfo)) {
            showSetPinForm(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!isUser(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String pathInfo = request.getPathInfo();
        if ("/update".equals(pathInfo)) {
            updateProfile(request, response);
        } else if ("/change-password".equals(pathInfo)) {
            changePassword(request, response);
        } else if ("/set-pin".equals(pathInfo)) {
            setPin(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void showProfile(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String accountNumber = getAccountNumber(request);
        if (accountNumber == null) {
            response.sendRedirect(request.getContextPath() + "/index.html");
            return;
        }
        // Ensure session exists and generate CSRF token
        HttpSession session = request.getSession(false);
        if (session == null) {
            response.sendRedirect(request.getContextPath() + "/index.html");
            return;
        }
        String csrfToken = util.CSRFGuard.getOrCreateToken(session);
        request.setAttribute("csrfToken", csrfToken);
        model.User user = accountService.getAccountInfo(accountNumber);
        if (user != null) {
            request.setAttribute("user", user);
            request.getRequestDispatcher("/WEB-INF/jsp/user/profile.jsp").forward(request, response);
        } else {
            response.sendRedirect(request.getContextPath() + "/user/panel");
        }
    }

    private void showSetPinForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Ensure session exists and generate CSRF token
        HttpSession session = request.getSession(false);
        if (session == null) {
            response.sendRedirect(request.getContextPath() + "/index.html");
            return;
        }
        String csrfToken = util.CSRFGuard.getOrCreateToken(session);
        request.setAttribute("csrfToken", csrfToken);
        request.getRequestDispatcher("/WEB-INF/jsp/user/setPin.jsp").forward(request, response);
    }

    private void updateProfile(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String accountNumber = getAccountNumber(request);
        if (accountNumber == null) {
            Alert alert = new Alert(Alert.Type.DANGER, "Session expired. Please login again.");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/index.html");
            return;
        }

        String email = request.getParameter("email");
        String phone = request.getParameter("phoneNumber"); // field name matches User model

        // Validate email format if provided
        if (email != null && !email.isEmpty() && !Validator.isValidEmail(email)) {
            Alert alert = new Alert(Alert.Type.DANGER, "Invalid email format.");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/profile");
            return;
        }

        boolean success = accountService.updateUserProfile(accountNumber, email, phone);
        if (success) {
            Alert alert = new Alert(Alert.Type.SUCCESS, "Profile updated successfully.");
            request.getSession().setAttribute("alert", alert);
        } else {
            Alert alert = new Alert(Alert.Type.DANGER, "Failed to update profile.");
            request.getSession().setAttribute("alert", alert);
        }
        response.sendRedirect(request.getContextPath() + "/profile");
    }

    private void changePassword(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String accountNumber = getAccountNumber(request);
        if (accountNumber == null) {
            Alert alert = new Alert(Alert.Type.DANGER, "Session expired. Please login again.");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/index.html");
            return;
        }

        String oldPassword = request.getParameter("oldPassword");
        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");

        if (Validator.isBlank(oldPassword) || Validator.isBlank(newPassword) || Validator.isBlank(confirmPassword)) {
            Alert alert = new Alert(Alert.Type.DANGER, "All password fields are required.");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/profile");
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            Alert alert = new Alert(Alert.Type.DANGER, "New password and confirmation do not match.");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/profile");
            return;
        }

        if (newPassword.length() < 6) {
            Alert alert = new Alert(Alert.Type.DANGER, "New password must be at least 6 characters.");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/profile");
            return;
        }

        boolean success = authService.changePassword(accountNumber, oldPassword, newPassword);
        if (success) {
            Alert alert = new Alert(Alert.Type.SUCCESS, "Password changed successfully.");
            request.getSession().setAttribute("alert", alert);
        } else {
            Alert alert = new Alert(Alert.Type.DANGER, "Old password is incorrect or error occurred.");
            request.getSession().setAttribute("alert", alert);
        }
        response.sendRedirect(request.getContextPath() + "/profile");
    }

    private void setPin(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String accountNumber = getAccountNumber(request);
        if (accountNumber == null) {
            Alert alert = new Alert(Alert.Type.DANGER, "Session expired. Please login again.");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/index.html");
            return;
        }

        String pin = request.getParameter("pin");
        String confirmPin = request.getParameter("confirmPin");
        String currentPassword = request.getParameter("currentPassword"); // require password for security

        if (Validator.isBlank(pin) || Validator.isBlank(confirmPin) || Validator.isBlank(currentPassword)) {
            Alert alert = new Alert(Alert.Type.DANGER, "All fields are required.");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/profile/set-pin");
            return;
        }

        if (!pin.equals(confirmPin)) {
            Alert alert = new Alert(Alert.Type.DANGER, "PINs do not match.");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/profile/set-pin");
            return;
        }

        if (pin.length() < 4 || pin.length() > 8 || !pin.matches("\\d+")) {
            Alert alert = new Alert(Alert.Type.DANGER, "PIN must be 4-8 digits.");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/profile/set-pin");
            return;
        }

        // Verify current password
        User user = authService.loginUser(accountNumber, currentPassword);
        if (user == null) {
            Alert alert = new Alert(Alert.Type.DANGER, "Current password is incorrect.");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/profile/set-pin");
            return;
        }

        boolean success = authService.setPin(accountNumber, pin);
        if (success) {
            Alert alert = new Alert(Alert.Type.SUCCESS, "PIN set successfully.");
            request.getSession().setAttribute("alert", alert);
        } else {
            Alert alert = new Alert(Alert.Type.DANGER, "Failed to set PIN.");
            request.getSession().setAttribute("alert", alert);
        }
        response.sendRedirect(request.getContextPath() + "/profile");
    }
}
