package controller;

import model.User;
import service.AccountService;
import service.AuthService;
import service.TransactionService;
import service.TransferService;
import util.Alert;
import util.Validator;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

/**
 * User Controller.
 * Handles user-specific operations: deposit, withdraw, transfer, balance, transactions, profile.
 * All state-changing operations require PIN verification (mandatory).
 */
@WebServlet(name = "UserController", urlPatterns = {"/user/*"})
public class UserController extends HttpServlet {
    private final AccountService accountService = new AccountService();
    private final TransactionService transactionService = new TransactionService();
    private final AuthService authService = new AuthService();
    private final TransferService transferService = new TransferService();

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

    // Helper: Check if user has PIN set; if not, redirect to set PIN
    private void requirePin(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String accountNumber = getAccountNumber(request);
        if (accountNumber == null) {
            response.sendRedirect(request.getContextPath() + "/index.html");
            return;
        }
        if (!authService.hasPin(accountNumber)) {
            Alert alert = new Alert(Alert.Type.WARNING, "You must set a PIN before performing transactions.");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/profile/set-pin");
            return;
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!isUser(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String pathInfo = request.getPathInfo();
        if (pathInfo == null || "/panel".equals(pathInfo)) {
            showPanel(request, response);
        } else if ("/deposit".equals(pathInfo)) {
            showDepositForm(request, response);
        } else if ("/withdraw".equals(pathInfo)) {
            showWithdrawForm(request, response);
        } else if ("/balance".equals(pathInfo)) {
            showBalance(request, response);
        } else if ("/transactions".equals(pathInfo)) {
            showTransactions(request, response);
        } else if ("/transfer".equals(pathInfo)) {
            showTransferForm(request, response);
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
        if ("/deposit".equals(pathInfo)) {
            deposit(request, response);
        } else if ("/withdraw".equals(pathInfo)) {
            withdraw(request, response);
        } else if ("/transfer".equals(pathInfo)) {
            transfer(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void showPanel(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String accountNumber = getAccountNumber(request);
        if (accountNumber == null) {
            response.sendRedirect(request.getContextPath() + "/index.html");
            return;
        }
        model.User user = accountService.getAccountInfo(accountNumber);
        if (user != null) {
            request.setAttribute("user", user);
        }
        // Fetch recent 5 transactions
        java.util.List<model.Transaction> recentTx = transactionService.getTransactionsForAccount(accountNumber, 5);
        request.setAttribute("recentTransactions", recentTx);
        request.getRequestDispatcher("/WEB-INF/jsp/user/panel.jsp").forward(request, response);
    }

    private void showDepositForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Ensure session exists and generate CSRF token
        HttpSession session = request.getSession(false);
        if (session == null) {
            response.sendRedirect(request.getContextPath() + "/index.html");
            return;
        }
        String csrfToken = util.CSRFGuard.getOrCreateToken(session);
        request.setAttribute("csrfToken", csrfToken);
        request.getRequestDispatcher("/WEB-INF/jsp/user/deposit.jsp").forward(request, response);
    }

    private void showWithdrawForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Ensure session exists and generate CSRF token in controller
        HttpSession session = request.getSession(false);
        if (session == null) {
            response.sendRedirect(request.getContextPath() + "/index.html");
            return;
        }
        String csrfToken = util.CSRFGuard.getOrCreateToken(session);
        request.setAttribute("csrfToken", csrfToken);
        request.getRequestDispatcher("/WEB-INF/jsp/user/withdraw.jsp").forward(request, response);
    }

    private void showBalance(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String accountNumber = getAccountNumber(request);
        if (accountNumber != null) {
            Double balance = accountService.getBalance(accountNumber);
            request.setAttribute("balance", balance);
        }
        request.getRequestDispatcher("/WEB-INF/jsp/user/balance.jsp").forward(request, response);
    }

    private void showTransactions(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String accountNumber = getAccountNumber(request);
        String fromStr = request.getParameter("from");
        String toStr = request.getParameter("to");
        String category = request.getParameter("category");

        LocalDateTime from = null;
        LocalDateTime to = null;
        try {
            if (fromStr != null && !fromStr.isEmpty()) {
                from = LocalDate.parse(fromStr).atStartOfDay();
            }
            if (toStr != null && !toStr.isEmpty()) {
                to = LocalDate.parse(toStr).atTime(23, 59, 59);
            }
        } catch (DateTimeParseException e) {
            Alert alert = new Alert(Alert.Type.WARNING, "Invalid date format. Use YYYY-MM-DD");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/user/transactions");
            return;
        }

        if (accountNumber != null) {
            java.util.List<model.Transaction> transactions = transactionService.getTransactionsForAccount(accountNumber, from, to, 0, 0, category);
            request.setAttribute("transactions", transactions);
            // Also fetch stats summary
            java.util.Map<String, Object> stats = transactionService.getTransactionStats(accountNumber, from, to);
            request.setAttribute("stats", stats);
        }
        request.getRequestDispatcher("/WEB-INF/jsp/user/transactions.jsp").forward(request, response);
    }

    private void deposit(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String accountNumber = getAccountNumber(request);
        if (accountNumber == null) {
            Alert alert = new Alert(Alert.Type.DANGER, "Session expired. Please login again.");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/index.html");
            return;
        }

        // Check PIN requirement
        requirePin(request, response);

        String amountStr = request.getParameter("amount");
        String description = request.getParameter("description");
        String category = request.getParameter("category");
        String pin = request.getParameter("pin");

        // Verify PIN
        if (!authService.verifyPin(accountNumber, pin)) {
            Alert alert = new Alert(Alert.Type.DANGER, "Invalid PIN.");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/user/deposit");
            return;
        }

        BigDecimal amount = null;
        try {
            amount = new BigDecimal(amountStr);
        } catch (NumberFormatException e) {
            Alert alert = new Alert(Alert.Type.DANGER, "Invalid amount");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/user/deposit");
            return;
        }

        String ipAddress = request.getRemoteAddr();
        String userAgent = request.getHeader("User-Agent");
        // Perform deposit using TransactionService to record with category
        boolean success = transactionService.recordDeposit(accountNumber, amount, description, category, null, ipAddress, userAgent);
        if (success) {
            Alert alert = new Alert(Alert.Type.SUCCESS, String.format("Deposited $%.2f successfully.", amount));
            request.getSession().setAttribute("alert", alert);
        } else {
            Alert alert = new Alert(Alert.Type.DANGER, "Deposit failed. Please try again.");
            request.getSession().setAttribute("alert", alert);
        }
        response.sendRedirect(request.getContextPath() + "/user/panel");
    }

    private void withdraw(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String accountNumber = getAccountNumber(request);
        if (accountNumber == null) {
            Alert alert = new Alert(Alert.Type.DANGER, "Session expired. Please login again.");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/index.html");
            return;
        }

        // Check PIN requirement
        requirePin(request, response);

        String amountStr = request.getParameter("amount");
        String description = request.getParameter("description");
        String category = request.getParameter("category");
        String pin = request.getParameter("pin");

        // Verify PIN
        if (!authService.verifyPin(accountNumber, pin)) {
            Alert alert = new Alert(Alert.Type.DANGER, "Invalid PIN.");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/user/withdraw");
            return;
        }

        BigDecimal amount = null;
        try {
            amount = new BigDecimal(amountStr);
        } catch (NumberFormatException e) {
            Alert alert = new Alert(Alert.Type.DANGER, "Invalid amount");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/user/withdraw");
            return;
        }

        String ipAddress = request.getRemoteAddr();
        String userAgent = request.getHeader("User-Agent");
        // Perform withdrawal using TransactionService (checks balance and limits)
        boolean success = transactionService.recordWithdrawal(accountNumber, amount, description, category, null, ipAddress, userAgent);
        if (success) {
            Alert alert = new Alert(Alert.Type.SUCCESS, String.format("Withdrew $%.2f successfully.", amount));
            request.getSession().setAttribute("alert", alert);
        } else {
            Alert alert = new Alert(Alert.Type.DANGER, "Withdrawal failed. Insufficient balance, limit exceeded, or account disabled.");
            request.getSession().setAttribute("alert", alert);
        }
        response.sendRedirect(request.getContextPath() + "/user/panel");
    }

    private void showTransferForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Ensure session exists and generate CSRF token
        HttpSession session = request.getSession(false);
        if (session == null) {
            response.sendRedirect(request.getContextPath() + "/index.html");
            return;
        }
        String csrfToken = util.CSRFGuard.getOrCreateToken(session);
        request.setAttribute("csrfToken", csrfToken);
        request.getRequestDispatcher("/WEB-INF/jsp/user/transfer.jsp").forward(request, response);
    }

    private void transfer(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String accountNumber = getAccountNumber(request);
        if (accountNumber == null) {
            Alert alert = new Alert(Alert.Type.DANGER, "Session expired. Please login again.");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/index.html");
            return;
        }

        // Check PIN requirement
        requirePin(request, response);

        String toAccount = request.getParameter("toAccount");
        String amountStr = request.getParameter("amount");
        String description = request.getParameter("description");
        String pin = request.getParameter("pin");
        String category = request.getParameter("category");
        String notes = request.getParameter("notes");

        // Validation
        if (Validator.isBlank(toAccount) || !Validator.isValidAccountNumber(toAccount)) {
            Alert alert = new Alert(Alert.Type.DANGER, "Valid destination account number is required (6-20 digits).");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/user/transfer");
            return;
        }

        if (accountNumber.equals(toAccount)) {
            Alert alert = new Alert(Alert.Type.DANGER, "Cannot transfer to the same account.");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/user/transfer");
            return;
        }

        BigDecimal amount = null;
        try {
            amount = new BigDecimal(amountStr);
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new NumberFormatException("Amount must be positive");
            }
        } catch (NumberFormatException e) {
            Alert alert = new Alert(Alert.Type.DANGER, "Invalid amount. Must be a positive number.");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/user/transfer");
            return;
        }

        if (Validator.isBlank(pin) || pin.length() < 4 || pin.length() > 8 || !pin.matches("\\d+")) {
            Alert alert = new Alert(Alert.Type.DANGER, "PIN is required (4-8 digits).");
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/user/transfer");
            return;
        }

        String ipAddress = request.getRemoteAddr();
        String userAgent = request.getHeader("User-Agent");

        // Execute transfer
        TransferService.TransferResult result = transferService.transfer(
                accountNumber, toAccount, amount, description, pin, category, notes, ipAddress, userAgent
        );

        if (result.isSuccess()) {
            Alert alert = new Alert(Alert.Type.SUCCESS,
                    String.format("Transferred $%.2f to account %s successfully. Reference: %s",
                            amount, toAccount, result.getReferenceNumber()));
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/user/panel");
        } else {
            Alert alert = new Alert(Alert.Type.DANGER, "Transfer failed: " + result.getMessage());
            request.getSession().setAttribute("alert", alert);
            response.sendRedirect(request.getContextPath() + "/user/transfer");
        }
    }
}
