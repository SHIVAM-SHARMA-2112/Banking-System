package controller;

import service.AuthService;
import util.Alert;
import util.Validator;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

/**
 * User Account Recovery Controller.
 * Handles forgot account number requests.
 */
@WebServlet(name = "UserAccountRecoveryController", urlPatterns = {"/user/recover/*"})
public class UserAccountRecoveryController extends HttpServlet {
    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        if (pathInfo == null || "/account".equals(pathInfo)) {
            showRecoverForm(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        if ("/account".equals(pathInfo)) {
            recoverAccount(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void showRecoverForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // This is a public page - no authentication required
        // CSRF token not needed for unauthenticated recovery form (or generate if session exists)
        // Forward to JSP
        request.getRequestDispatcher("/WEB-INF/jsp/user/forgotAccountNumber.jsp").forward(request, response);
    }

    private void recoverAccount(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String email = request.getParameter("email");

        if (Validator.isBlank(email) || !Validator.isValidEmail(email)) {
            Alert alert = new Alert(Alert.Type.DANGER, "Please enter a valid email address.");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/user/recover/account");
            return;
        }

        // Look up user by email
        // We'll use a method from AuthService/AccountDAO to find user
        // Since AuthService doesn't have findByEmail directly, we need to add it.
        // Let's check: AuthService has generatePasswordResetToken which uses AccountDAO.findByEmail.
        // So we need a similar method. We'll add to AuthService.
        String accountNumber = authService.findAccountNumberByEmail(email);
        if (accountNumber != null) {
            // In production, email the account number
            Alert alert = new Alert(Alert.Type.SUCCESS,
                    "Your account number is: " + accountNumber);
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/User.html");
        } else {
            Alert alert = new Alert(Alert.Type.DANGER, "No account found with that email.");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/user/recover/account");
        }
    }
}
