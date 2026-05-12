package controller;

import dao.AuthDAO;
import dao.AuditLogDAO;
import service.AccountService;
import service.AuthService;
import service.TransactionService;
import util.Alert;
import util.Validator;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * Admin Controller.
 * Handles admin-specific operations: add account, remove account, view users, total balance.
 */
@WebServlet(name = "AdminController", urlPatterns = {"/admin/*"})
public class AdminController extends HttpServlet {
    private final AccountService accountService = new AccountService();
    private final AuthService authService = new AuthService();

    // Helper to check admin role
    private boolean isAdmin(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null && "ADMIN".equals(session.getAttribute("role"));
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!isAdmin(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String pathInfo = request.getPathInfo(); // /panel, /add, /remove, /users, /total
        if (pathInfo == null || "/panel".equals(pathInfo)) {
            showPanel(request, response);
        } else if ("/add".equals(pathInfo)) {
            showAddForm(request, response);
        } else if ("/remove".equals(pathInfo)) {
            showRemoveForm(request, response);
        } else if ("/users".equals(pathInfo)) {
            listUsers(request, response);
        } else if ("/total".equals(pathInfo)) {
            showTotalBalance(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!isAdmin(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String pathInfo = request.getPathInfo();
        if ("/add".equals(pathInfo)) {
            addAccount(request, response);
        } else if ("/remove".equals(pathInfo)) {
            removeAccount(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void showPanel(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Fetch stats for dashboard
        List<model.User> users = accountService.getAllUsers();
        Double totalBalance = accountService.getTotalBankBalance();
        request.setAttribute("userCount", users.size());
        request.setAttribute("totalBalance", totalBalance);

        // Get overall transaction statistics (all-time)
        TransactionService txService = new TransactionService();
        java.util.Map<String, Object> txStats = txService.getOverallTransactionStats();
        request.setAttribute("txStats", txStats);

        // Get today's transaction count
        java.time.LocalDateTime todayStart = java.time.LocalDateTime.now()
                .withHour(0).withMinute(0).withSecond(0).withNano(0);
        int todayTxCount = txService.getTransactionCount(null, todayStart, null);
        request.setAttribute("todayTxCount", todayTxCount);

        // Get recent admin audit logs
        AuditLogDAO auditDAO = new AuditLogDAO();
        List<model.AuditLog> recentAudits = auditDAO.getRecentAuditLogs(5);
        request.setAttribute("recentAudits", recentAudits);

        request.getRequestDispatcher("/WEB-INF/jsp/admin/panel.jsp").forward(request, response);
    }

    private void showAddForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Ensure session exists and generate CSRF token
        HttpSession session = request.getSession(false);
        if (session == null) {
            response.sendRedirect(request.getContextPath() + "/index.html");
            return;
        }
        String csrfToken = util.CSRFGuard.getOrCreateToken(session);
        request.setAttribute("csrfToken", csrfToken);
        request.getRequestDispatcher("/WEB-INF/jsp/admin/addAccount.jsp").forward(request, response);
    }

    private void showRemoveForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Ensure session exists and generate CSRF token
        HttpSession session = request.getSession(false);
        if (session == null) {
            response.sendRedirect(request.getContextPath() + "/index.html");
            return;
        }
        String csrfToken = util.CSRFGuard.getOrCreateToken(session);
        request.setAttribute("csrfToken", csrfToken);
        request.getRequestDispatcher("/WEB-INF/jsp/admin/removeAccount.jsp").forward(request, response);
    }

    private void showTotalBalance(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        double total = accountService.getTotalBankBalance();
        request.setAttribute("totalBalance", total);

        // Get transaction statistics for charts
        TransactionService txService = new TransactionService();
        Map<String, Object> txStats = txService.getOverallTransactionStats();
        request.setAttribute("txStats", txStats);

        // Get daily transaction data for the last 30 days
        List<Map<String, Object>> dailyData = txService.getDailyTransactionTotals(30);
        request.setAttribute("dailyData", dailyData);

        request.getRequestDispatcher("/WEB-INF/jsp/admin/totalAmount.jsp").forward(request, response);
    }

    private void listUsers(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<model.User> users = accountService.getAllUsers();
        request.setAttribute("users", users);
        request.getRequestDispatcher("/WEB-INF/jsp/admin/viewUserDetails.jsp").forward(request, response);
    }

    private void addAccount(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String userName = request.getParameter("UserName");
        String rawPhone = request.getParameter("PhoneNumber");
        String password = request.getParameter("Password");
        String pin = request.getParameter("PIN");
        String email = request.getParameter("Email");
        String accountNumber = request.getParameter("AccountNumber"); // optional, if not provided auto-generate
        String amountStr = request.getParameter("Amount"); // optional initial deposit

        // Clean phone number - remove non-digits
        String phoneNumber = rawPhone != null ? rawPhone.replaceAll("[^0-9]", "") : "";

        // Parse initial deposit amount
        java.math.BigDecimal initialDeposit = java.math.BigDecimal.ZERO;
        if (amountStr != null && !amountStr.trim().isEmpty()) {
            try {
                initialDeposit = new java.math.BigDecimal(amountStr);
                if (initialDeposit.compareTo(java.math.BigDecimal.ZERO) < 0) {
                    Alert alert = new Alert(Alert.Type.DANGER, "Initial deposit cannot be negative.");
                    request.getSession().setAttribute("alert", alert);
                    response.sendRedirect(request.getContextPath() + "/admin/add");
                    return;
                }
            } catch (NumberFormatException e) {
                Alert alert = new Alert(Alert.Type.DANGER, "Invalid deposit amount. Must be a number.");
                request.getSession().setAttribute("alert", alert);
                response.sendRedirect(request.getContextPath() + "/admin/add");
                return;
            }
        }

        // If accountNumber is blank, set to null to signal auto-generation
        if (Validator.isBlank(accountNumber)) {
            accountNumber = null;
        } else {
            // Validate format if provided
            if (!Validator.isValidAccountNumber(accountNumber)) {
                Alert alert = new Alert(Alert.Type.DANGER, "Invalid account number format. Must be 6-20 digits.");
                request.getSession().setAttribute("alert", alert);
                response.sendRedirect(request.getContextPath() + "/admin/add");
                return;
            }
            if (authService.accountNumberExists(accountNumber)) {
                Alert alert = new Alert(Alert.Type.DANGER, "Account number already exists.");
                request.getSession().setAttribute("alert", alert);
                response.sendRedirect(request.getContextPath() + "/admin/add");
                return;
            }
        }

        if (Validator.isBlank(userName) || Validator.isBlank(phoneNumber) || Validator.isBlank(password) || Validator.isBlank(pin)) {
            Alert alert = new Alert(Alert.Type.DANGER, "All fields are required including PIN");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/admin/add");
            return;
        }

        // Validate inputs more thoroughly
        if (!Validator.isValidUserName(userName)) {
            Alert alert = new Alert(Alert.Type.DANGER, "Invalid username. Use only letters, numbers, underscores (3-50 characters).");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/admin/add");
            return;
        }
        if (!Validator.isValidPhoneNumber(phoneNumber)) {
            Alert alert = new Alert(Alert.Type.DANGER, "Invalid phone number. Use 10-15 digits only (no spaces, dashes, or parentheses).");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/admin/add");
            return;
        }
        if (password.length() < 6) {
            Alert alert = new Alert(Alert.Type.DANGER, "Password must be at least 6 characters.");
            request.getSession().setAttribute("alert", alert);
            request.getSession().setAttribute("formData", request.getParameterMap()); // preserve input
            response.sendRedirect(request.getContextPath() + "/admin/add");
            return;
        }
        if (pin.length() < 4 || pin.length() > 8 || !pin.matches("\\d+")) {
            Alert alert = new Alert(Alert.Type.DANGER, "PIN must be 4-8 digits.");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/admin/add");
            return;
        }

        // Log inputs for debugging
        System.out.println("[DEBUG] Creating account: userName=" + userName + ", phoneNumber=" + phoneNumber + ", email=" + email + ", providedAccountNumber=" + accountNumber + ", initialDeposit=" + initialDeposit);

        // Register user through service with optional custom account number and initial deposit
        model.User newUser = authService.registerUser(userName, phoneNumber, password, pin, email, accountNumber, initialDeposit);
        if (newUser != null) {
            Alert alert = new Alert(Alert.Type.SUCCESS, "Account created successfully! Account Number: " + newUser.getAccountNumber() + " with initial balance: $" + newUser.getBalance());
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/admin/panel");
        } else {
            // Generic error - could be duplicate account number, invalid format, or DB error
            Alert alert = new Alert(Alert.Type.DANGER, "Failed to create account. Possibly invalid data or duplicate account number.");
            request.getSession().setAttribute("alert", alert);
            System.err.println("[ERROR] Failed to create account for userName=" + userName + ", phoneNumber=" + phoneNumber + ", accountNumber=" + accountNumber);
            response.sendRedirect(request.getContextPath() + "/admin/add");
        }
    }

    private void removeAccount(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String accountNumber = request.getParameter("AccNumber");

        if (Validator.isBlank(accountNumber) || !Validator.isValidAccountNumber(accountNumber)) {
            Alert alert = new Alert(Alert.Type.DANGER, "Invalid account number.");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/admin/remove");
            return;
        }

        boolean success = accountService.deleteAccount(accountNumber);
        if (success) {
            Alert alert = new Alert(Alert.Type.SUCCESS, "Account " + accountNumber + " removed successfully.");
            request.getSession().setAttribute("alert", alert);
        } else {
            Alert alert = new Alert(Alert.Type.DANGER, "Failed to remove account. Account may not exist.");
            request.getSession().setAttribute("alert", alert);
        }
        response.sendRedirect(request.getContextPath() + "/admin/remove");
    }

}
