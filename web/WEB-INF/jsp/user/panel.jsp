<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/includes/header.jsp" %>
<%@ include file="/WEB-INF/jsp/common/alert.jsp" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>

<style>
    /* User Dashboard Custom Styles */
    .dashboard-header {
        background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
        color: white;
        padding: 2rem;
        border-radius: var(--radius-lg);
        margin-bottom: 2rem;
        position: relative;
        overflow: hidden;
        box-shadow: 0 10px 40px rgba(17, 153, 142, 0.3);
    }

    .dashboard-header::before {
        content: '';
        position: absolute;
        top: 0;
        right: 0;
        width: 300px;
        height: 300px;
        background: radial-gradient(circle, rgba(255,255,255,0.15) 0%, transparent 70%);
        border-radius: 50%;
    }

    .welcome-text {
        font-size: 1.1rem;
        opacity: 0.9;
        margin-bottom: 0.5rem;
    }

    .balance-display {
        font-size: 3rem;
        font-weight: 700;
        color: white;
        text-shadow: 0 2px 10px rgba(0, 0, 0, 0.2);
        margin: 1rem 0;
    }

    .balance-label {
        font-size: 0.85rem;
        opacity: 0.9;
        text-transform: uppercase;
        letter-spacing: 1px;
        font-weight: 600;
    }

    /* Enhanced Balance Showcase */
    .balance-showcase {
        background: rgba(255, 255, 255, 0.1);
        backdrop-filter: blur(10px);
        border: 1px solid rgba(255, 255, 255, 0.2);
        border-radius: 16px;
        padding: 1.5rem;
        display: inline-block;
        min-width: 300px;
        animation: fadeInUp 0.6s ease-out;
    }

    .balance-amount {
        font-size: 3.5rem;
        font-weight: 800;
        color: white;
        text-shadow: 0 4px 20px rgba(0, 0, 0, 0.2);
        line-height: 1.2;
        margin: 0.5rem 0;
        /* Large number formatting */
        letter-spacing: -2px;
    }

    .balance-actions {
        display: flex;
        flex-wrap: wrap;
        gap: 8px;
        margin-top: 1rem;
    }

    .balance-actions .btn {
        padding: 8px 16px;
        font-size: 0.9rem;
        font-weight: 600;
        border-radius: 8px;
        transition: all 0.2s ease;
    }

    .balance-actions .btn:hover {
        transform: translateY(-2px);
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
    }

    /* Quick Actions Grid */
    .quick-actions {
        display: grid;
        grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
        gap: 1rem;
        margin-bottom: 2rem;
    }

    .quick-action-card {
        background: white;
        border-radius: var(--radius-md);
        padding: 1.5rem;
        text-align: center;
        box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
        transition: all 0.3s ease;
        position: relative;
        overflow: hidden;
        border-top: 4px solid transparent;
        cursor: pointer;
        animation: fadeInUp 0.5s ease-out backwards;
    }

    .quick-action-card:nth-child(1) { animation-delay: 0.1s; }
    .quick-action-card:nth-child(2) { animation-delay: 0.15s; }
    .quick-action-card:nth-child(3) { animation-delay: 0.2s; }
    .quick-action-card:nth-child(4) { animation-delay: 0.25s; }

    .quick-action-card::before {
        content: '';
        position: absolute;
        top: 0;
        left: 0;
        right: 0;
        bottom: 0;
        background: var(--gradient-accent);
        opacity: 0;
        transition: opacity 0.3s ease;
    }

    .quick-action-card:hover::before {
        opacity: 0.05;
    }

    .quick-action-card:hover {
        transform: translateY(-8px);
        box-shadow: 0 12px 35px rgba(0, 0, 0, 0.12);
    }

    .quick-action-card:nth-child(1):hover {
        border-top-color: #00b894;
    }

    .quick-action-card:nth-child(2):hover {
        border-top-color: #e74c3c;
    }

    .quick-action-card:nth-child(3):hover {
        border-top-color: #3498db;
    }

    .quick-action-card:nth-child(4):hover {
        border-top-color: #f39c12;
    }

    .action-icon-lg {
        width: 70px;
        height: 70px;
        border-radius: var(--radius-full);
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 2rem;
        margin: 0 auto 1rem;
        background: var(--gradient-accent);
        color: var(--primary-dark);
        box-shadow: 0 4px 20px rgba(100, 255, 218, 0.35);
        position: relative;
        z-index: 2;
    }

    .quick-action-card h6 {
        font-family: 'Poppins', sans-serif;
        font-weight: 600;
        font-size: 1.1rem;
        color: var(--primary-dark);
        margin-bottom: 0.5rem;
        position: relative;
        z-index: 2;
    }

    .quick-action-card p {
        font-size: 0.85rem;
        color: #888;
        position: relative;
        z-index: 2;
    }

    /* Account Info Card */
    .account-info-card {
        background: white;
        border-radius: var(--radius-md);
        padding: 2rem;
        box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
        margin-bottom: 2rem;
        animation: fadeInUp 0.6s ease-out backwards;
        animation-delay: 0.3s;
    }

    .info-row {
        display: flex;
        justify-content: space-between;
        padding: 1rem 0;
        border-bottom: 1px solid rgba(0, 0, 0, 0.06);
    }

    .info-row:last-child {
        border-bottom: none;
    }

    .info-label {
        font-weight: 600;
        color: #666;
        display: flex;
        align-items: center;
        gap: 10px;
    }

    .info-label i {
        color: var(--accent-dark);
        font-size: 1.2rem;
    }

    .info-value {
        font-weight: 600;
        color: var(--primary-dark);
    }

    /* Quick Stats */
    .quick-stats-row {
        display: flex;
        gap: 1rem;
        margin-bottom: 2rem;
        flex-wrap: wrap;
    }

    .quick-stat-badge {
        flex: 1;
        min-width: 150px;
        background: white;
        border-radius: var(--radius-md);
        padding: 1.5rem;
        text-align: center;
        box-shadow: 0 4px 15px rgba(0, 0, 0, 0.06);
        display: flex;
        flex-direction: column;
        animation: fadeInUp 0.5s ease-out backwards;
    }

    .quick-stat-badge:nth-child(1) { animation-delay: 0.4s; }
    .quick-stat-badge:nth-child(2) { animation-delay: 0.5s; }
    .quick-stat-badge:nth-child(3) { animation-delay: 0.6s; }

    .stat-icon-sm {
        font-size: 1.5rem;
        margin-bottom: 0.5rem;
        background: var(--gradient-accent);
        -webkit-background-clip: text;
        background-clip: text;
        -webkit-text-fill-color: transparent;
    }

    .stat-number {
        font-size: 1.5rem;
        font-weight: 700;
        color: var(--primary-dark);
    }

    .stat-name {
        font-size: 0.85rem;
        color: #888;
        text-transform: uppercase;
        letter-spacing: 0.5px;
        margin-top: 0.25rem;
    }

    /* Transactions Table */
    .transactions-section {
        background: white;
        border-radius: var(--radius-md);
        padding: 2rem;
        box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
        animation: fadeIn 0.7s ease-out backwards;
        animation-delay: 0.7s;
    }

    .transactions-section h3 {
        font-family: 'Poppins', sans-serif;
        font-weight: 600;
        color: var(--primary-dark);
        margin-bottom: 1.5rem;
        display: flex;
        align-items: center;
        gap: 10px;
    }

    .table {
        border-radius: var(--radius-sm);
        overflow: hidden;
    }

    .table thead {
        background: var(--gradient-dark);
    }

    .table thead th {
        color: white;
        font-weight: 600;
        border: none;
        padding: 1rem;
    }

    .table tbody td {
        padding: 1rem;
        vertical-align: middle;
        border-color: rgba(0, 0, 0, 0.05);
    }

    .table-hover tbody tr:hover {
        background: rgba(100, 255, 218, 0.05);
        transform: scale(1.005);
        transition: all 0.2s ease;
    }

    .transaction-type {
        padding: 4px 12px;
        border-radius: 20px;
        font-size: 0.85rem;
        font-weight: 600;
    }

    .transaction-deposit {
        background: rgba(0, 184, 148, 0.15);
        color: #00b894;
    }

    .transaction-withdraw {
        background: rgba(231, 76, 60, 0.15);
        color: #d63031;
    }

    .transaction-transfer {
        background: rgba(52, 152, 219, 0.15);
        color: #3498db;
    }

    /* Profile Card */
    .profile-card {
        background: white;
        border-radius: var(--radius-md);
        padding: 2rem;
        box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
        margin-bottom: 2rem;
        animation: fadeInUp 0.6s ease-out backwards;
        animation-delay: 0.35s;
    }

    .profile-avatar {
        width: 100px;
        height: 100px;
        background: var(--gradient-accent);
        border-radius: var(--radius-full);
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 2.5rem;
        color: var(--primary-dark);
        margin: 0 auto 1.5rem;
        box-shadow: 0 4px 20px rgba(100, 255, 218, 0.4);
        position: relative;
    }

    .profile-avatar::after {
        content: '';
        position: absolute;
        width: 110px;
        height: 110px;
        border: 2px solid var(--accent);
        border-radius: var(--radius-full);
        opacity: 0.5;
        animation: pulse 2s infinite;
    }

    .profile-name {
        font-family: 'Poppins', sans-serif;
        font-weight: 700;
        font-size: 1.8rem;
        color: var(--primary-dark);
        text-align: center;
        margin-bottom: 0.5rem;
    }

    .profile-account {
        text-align: center;
        color: #888;
        font-size: 0.95rem;
        margin-bottom: 1.5rem;
    }

    /* Security Status */
    .security-status {
        display: flex;
        align-items: center;
        gap: 10px;
        background: rgba(0, 184, 148, 0.1);
        padding: 12px 20px;
        border-radius: var(--radius-md);
        margin-top: 1rem;
    }

    .security-status i {
        font-size: 1.5rem;
        color: #00b894;
    }

    .security-status span {
        font-weight: 600;
        color: #00b894;
    }

    /* Animations */
    @keyframes fadeInUp {
        from {
            opacity: 0;
            transform: translateY(30px);
        }
        to {
            opacity: 1;
            transform: translateY(0);
        }
    }

    @keyframes pulse-ring {
        0% { transform: scale(1); opacity: 0.5; }
        100% { transform: scale(1.3); opacity: 0; }
    }

    @keyframes float {
        0%, 100% { transform: translateY(0); }
        50% { transform: translateY(-10px); }
    }

    .animate-float {
        animation: float 3s ease-in-out infinite;
    }

    .pulse-ring {
        position: absolute;
        width: 100px;
        height: 100px;
        border: 2px solid var(--accent);
        border-radius: 50%;
        animation: pulse-ring 2s infinite;
    }

    /* Responsive */
    @media (max-width: 768px) {
        .balance-display {
            font-size: 2rem;
        }

        .quick-actions {
            grid-template-columns: repeat(2, 1fr);
        }

        .quick-stat-badge {
            min-width: 120px;
        }
    }
</style>

<main>
    <!-- Dashboard Header -->
    <div class="dashboard-header">
        <div class="row align-items-center">
            <div class="col-lg-7">
                <div class="welcome-text">
                    <i class="bi bi-person-circle me-2"></i>
                    Welcome back, <%= name %>!
                </div>
                <h1>My Account</h1>

                <!-- Balance Display - Enhanced -->
                <div class="balance-showcase mt-3">
                    <div class="d-flex align-items-center gap-2 mb-2">
                        <i class="bi bi-currency-dollar" style="font-size: 1.5rem; color: var(--accent-primary);"></i>
                        <span class="balance-label mb-0">Available Balance</span>
                        <span class="badge bg-success ms-2" style="font-size: 0.8rem;">
                            <i class="bi bi-check-circle me-1"></i>Active
                        </span>
                    </div>
                    <div class="balance-amount">
                        $<fmt:formatNumber value="${user.balance}" type="number" minFractionDigits="2"/>
                    </div>

                    <!-- Quick Actions -->
                    <div class="balance-actions mt-3">
                        <a href="${pageContext.request.contextPath}/user/deposit" class="btn btn-success btn-sm me-2">
                            <i class="bi bi-arrow-down-circle me-1"></i>Deposit
                        </a>
                        <a href="${pageContext.request.contextPath}/user/withdraw" class="btn btn-danger btn-sm me-2">
                            <i class="bi bi-arrow-up-circle me-1"></i>Withdraw
                        </a>
                        <a href="${pageContext.request.contextPath}/user/transfer" class="btn btn-primary btn-sm me-2">
                            <i class="bi bi-arrow-left-right me-1"></i>Transfer
                        </a>
                        <a href="${pageContext.request.contextPath}/user/transactions" class="btn btn-outline-secondary btn-sm">
                            <i class="bi bi-list-ul me-1"></i>View All
                        </a>
                    </div>
                </div>
            </div>
            <div class="col-lg-5 text-end">
                <div class="security-status">
                    <i class="bi bi-shield-check-fill"></i>
                    <div>
                        <div>Account Status</div>
                        <span>${user.active ? 'Active' : 'Inactive'}</span>
                    </div>
                </div>
                <div class="mt-3">
                    <a href="${pageContext.request.contextPath}/user/profile" class="btn btn-outline-primary">
                        <i class="bi bi-person-gear me-1"></i>Manage Profile
                    </a>
                </div>
            </div>
        </div>
    </div>

    <!-- Profile Card -->
    <div class="row mb-4">
        <div class="col-lg-12">
            <div class="profile-card">
                <div class="profile-avatar">
                    <i class="bi bi-person"></i>
                </div>
                <h3 class="profile-name">${user.userName}</h3>
                <div class="profile-account">
                    <i class="bi bi-bank me-2"></i>
                    Account: ${user.accountNumber}
                </div>
                <div class="text-center">
                    <a href="${pageContext.request.contextPath}/user/profile" class="btn btn-primary">
                        <i class="bi bi-person-gear me-2"></i>Manage Profile
                    </a>
                </div>
            </div>
        </div>
    </div>

    <!-- Quick Stats -->
    <div class="quick-stats-row mb-4">
        <div class="quick-stat-badge">
            <i class="bi bi-box-arrow-in-down stat-icon-sm"></i>
            <div class="stat-number">
                $<fmt:formatNumber value="${user.dailyWithdrawalLimit}" type="number" minFractionDigits="2"/>
            </div>
            <div class="stat-name">Daily Limit</div>
        </div>
        <div class="quick-stat-badge">
            <i class="bi bi-cash-stack stat-icon-sm"></i>
            <div class="stat-number">
                $<fmt:formatNumber value="${user.transactionLimit}" type="number" minFractionDigits="2"/>
            </div>
            <div class="stat-name">Per Transaction</div>
        </div>
        <div class="quick-stat-badge">
            <i class="bi bi-percent stat-icon-sm"></i>
            <div class="stat-number">
                <fmt:formatNumber value="${user.interestRate * 100}" type="number" minFractionDigits="2"/>%
            </div>
            <div class="stat-name">Interest Rate</div>
        </div>
    </div>

    <!-- Quick Actions -->
    <div class="quick-actions">
        <div class="quick-action-card" onclick="window.location.href='${pageContext.request.contextPath}/user/deposit'">
            <div class="action-icon-lg">
                <i class="bi bi-arrow-down-circle"></i>
            </div>
            <h6>Deposit</h6>
            <p>Add funds to account</p>
            <a href="${pageContext.request.contextPath}/user/deposit" class="btn btn-sm btn-success">
                <i class="bi bi-arrow-down"></i> Deposit
            </a>
        </div>

        <div class="quick-action-card" onclick="window.location.href='${pageContext.request.contextPath}/user/withdraw'">
            <div class="action-icon-lg">
                <i class="bi bi-arrow-up-circle"></i>
            </div>
            <h6>Withdraw</h6>
            <p>Cash out instantly</p>
            <a href="${pageContext.request.contextPath}/user/withdraw" class="btn btn-sm btn-danger">
                <i class="bi bi-arrow-up"></i> Withdraw
            </a>
        </div>

        <div class="quick-action-card" onclick="window.location.href='${pageContext.request.contextPath}/user/transfer'">
            <div class="action-icon-lg">
                <i class="bi bi-arrow-left-right"></i>
            </div>
            <h6>Transfer</h6>
            <p>Send to other accounts</p>
            <a href="${pageContext.request.contextPath}/user/transfer" class="btn btn-sm btn-primary">
                <i class="bi bi-send"></i> Transfer
            </a>
        </div>

        <div class="quick-action-card" onclick="window.location.href='${pageContext.request.contextPath}/user/transactions'">
            <div class="action-icon-lg">
                <i class="bi bi-receipt"></i>
            </div>
            <h6>Transactions</h6>
            <p>View history</p>
            <a href="${pageContext.request.contextPath}/user/transactions" class="btn btn-sm btn-info">
                <i class="bi bi-list-ul"></i> History
            </a>
        </div>
    </div>

    <!-- Recent Transactions -->
    <div class="transactions-section">
        <div class="d-flex justify-content-between align-items-center mb-4">
            <h3>
                <i class="bi bi-clock-history"></i>
                Recent Transactions
            </h3>
            <a href="${pageContext.request.contextPath}/user/transactions" class="btn btn-outline-primary btn-sm">
                <i class="bi bi-eye me-1"></i> View All
            </a>
        </div>

        <c:choose>
            <c:when test="${not empty recentTransactions}">
                <div class="table-responsive">
                    <table class="table table-hover">
                        <thead>
                            <tr>
                                <th><i class="bi bi-calendar-date me-1"></i> Date</th>
                                <th><i class="bi bi-type me-1"></i> Type</th>
                                <th><i class="bi bi-cash me-1"></i> Amount</th>
                                <th><i class="bi bi-wallet2 me-1"></i> Balance</th>
                                <th><i class="bi bi-card-text me-1"></i> Description</th>
                            </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="tx" items="${recentTransactions}" varStatus="loop">
                            <tr style="animation: fadeInUp 0.4s ease-out backwards; animation-delay: ${loop.index * 0.1}s">
                                <td>
                                    <small class="text-muted">
                                        ${tx.createdAt}
                                    </small>
                                </td>
                                <td>
                                    <span class="transaction-type transaction-${tx.type == 'DEPOSIT' ? 'deposit' : tx.type == 'WITHDRAW' ? 'withdraw' : 'transfer'}">
                                        <i class="bi ${tx.type == 'DEPOSIT' ? 'bi-arrow-down' : tx.type == 'WITHDRAW' ? 'bi-arrow-up' : 'bi-arrow-left-right'} me-1"></i>
                                        ${tx.type}
                                    </span>
                                </td>
                                <td>
                                    <strong class="${tx.type == 'DEPOSIT' ? 'text-success' : 'text-danger'}">
                                        $<fmt:formatNumber value="${tx.amount}" type="number" minFractionDigits="2"/>
                                    </strong>
                                </td>
                                <td>
                                    <span class="text-dark">
                                        $<fmt:formatNumber value="${tx.balanceAfter}" type="number" minFractionDigits="2"/>
                                    </span>
                                </td>
                                <td class="text-muted small">
                                    <c:out value="${tx.description != null ? tx.description : '-'}"/>
                                </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:when>
            <c:otherwise>
                <div class="text-center py-5">
                    <i class="bi bi-inbox display-1 text-muted mb-3"></i>
                    <h5 class="text-muted">No Transactions Yet</h5>
                    <p class="text-muted small">Start by making your first deposit or transfer!</p>
                </div>
            </c:otherwise>
        </c:choose>
    </div>

    <!-- PIN & Security Reminder -->
    <c:if test="${empty user.pinHash}">
        <div class="alert alert-warning mt-4" style="animation: fadeIn 0.5s ease-out;">
            <i class="bi bi-shield-exclamation me-2"></i>
            <strong>Security Tip:</strong> Set up your PIN for secure transfers and withdrawals.
            <a href="${pageContext.request.contextPath}/user/profile" class="btn btn-sm btn-warning ms-3">
                <i class="bi bi-key me-1"></i> Set PIN
            </a>
        </div>
    </c:if>
</main>

<script>
    // Add click handlers for quick action cards
    document.querySelectorAll('.quick-action-card').forEach(card => {
        card.addEventListener('click', function(e) {
            if (!e.target.closest('a')) {
                const link = this.querySelector('a');
                if (link) {
                    window.location.href = link.href;
                }
            }
        });
    });

    // Add ripple effect to buttons
    document.querySelectorAll('.btn').forEach(button => {
        button.addEventListener('click', function(e) {
            const ripple = document.createElement('span');
            ripple.style.position = 'absolute';
            ripple.style.background = 'rgba(255,255,255,0.3)';
            ripple.style.width = ripple.style.height = '40px';
            ripple.style.borderRadius = '50%';
            ripple.style.transform = 'translate(-50%, -50%)';
            ripple.style.pointerEvents = 'none';
            ripple.style.animation = 'pulse 0.6s ease-out';

            const rect = this.getBoundingClientRect();
            ripple.style.left = `${e.clientX - rect.left}px`;
            ripple.style.top = `${e.clientY - rect.top}px`;

            this.appendChild(ripple);

            setTimeout(() => ripple.remove(), 600);
        });
    });

    // Page load animation
    document.addEventListener('DOMContentLoaded', function() {
        document.body.classList.add('loaded');

        // Stagger animation for quick actions
        document.querySelectorAll('.quick-action-card').forEach((card, index) => {
            card.style.animationDelay = `${0.1 * (index + 1)}s`;
        });

        // Animate balance counter
        const balanceEl = document.querySelector('.balance-display');
        if (balanceEl) {
            const balanceText = balanceEl.textContent;
            const balanceValue = parseFloat(balanceText.replace(/[^0-9.-]+/g, ''));
            let current = 0;
            const increment = balanceValue / 50;

            const timer = setInterval(() => {
                current += increment;
                if (current >= balanceValue) {
                    balanceEl.textContent = balanceText;
                    clearInterval(timer);
                } else {
                    balanceEl.textContent = '$' + current.toLocaleString('en-US', {
                        style: 'decimal',
                        minimumFractionDigits: 2,
                        maximumFractionDigits: 2
                    });
                }
            }, 20);
        }
    });
</script>