<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/includes/header.jsp" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>

<style>
    /* Admin Dashboard Custom Styles */
    .dashboard-header {
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        color: white;
        padding: 2rem;
        border-radius: var(--radius-lg);
        margin-bottom: 2rem;
        position: relative;
        overflow: hidden;
        box-shadow: 0 10px 40px rgba(102, 126, 234, 0.3);
    }

    .dashboard-header::before {
        content: '';
        position: absolute;
        top: 0;
        right: 0;
        width: 300px;
        height: 300px;
        background: radial-gradient(circle, rgba(255,255,255,0.1) 0%, transparent 70%);
        border-radius: 50%;
    }

    .dashboard-header h1 {
        font-family: 'Poppins', sans-serif;
        font-weight: 700;
        position: relative;
        z-index: 2;
    }

    .welcome-text {
        font-size: 1.1rem;
        opacity: 0.9;
        position: relative;
        z-index: 2;
    }

    /* Stats Cards */
    .stats-grid {
        display: grid;
        grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
        gap: 1.5rem;
        margin-bottom: 2rem;
    }

    .stat-card {
        background: linear-gradient(135deg, rgba(255,255,255,0.95) 0%, rgba(248,249,250,0.95) 100%);
        border-radius: var(--radius-md);
        padding: 1.5rem;
        box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
        border: 1px solid rgba(255, 255, 255, 0.5);
        transition: all 0.3s ease;
        position: relative;
        overflow: hidden;
        animation: fadeInUp 0.6s ease-out backwards;
    }

    .stat-card:nth-child(1) { animation-delay: 0.1s; }
    .stat-card:nth-child(2) { animation-delay: 0.2s; }
    .stat-card:nth-child(3) { animation-delay: 0.3s; }

    .stat-card::before {
        content: '';
        position: absolute;
        top: 0;
        left: 0;
        width: 4px;
        height: 100%;
        background: var(--gradient-accent);
        transform: scaleY(0);
        transition: transform 0.3s ease;
    }

    .stat-card:hover::before {
        transform: scaleY(1);
    }

    .stat-card:hover {
        transform: translateY(-8px);
        box-shadow: 0 12px 30px rgba(0, 0, 0, 0.12);
    }

    .stat-icon {
        width: 60px;
        height: 60px;
        border-radius: var(--radius-full);
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 1.8rem;
        margin-bottom: 1rem;
        background: var(--gradient-accent);
        box-shadow: 0 4px 15px rgba(100, 255, 218, 0.3);
    }

    .stat-value {
        font-size: 2rem;
        font-weight: 700;
        color: var(--primary-dark);
        margin: 0.5rem 0;
    }

    .stat-label {
        color: #666;
        font-size: 0.95rem;
        font-weight: 500;
    }

    /* Action Cards */
    .actions-grid {
        display: grid;
        grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
        gap: 1.5rem;
        margin-bottom: 2rem;
    }

    .action-card {
        background: white;
        border-radius: var(--radius-md);
        padding: 2rem;
        box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
        transition: all 0.3s ease;
        position: relative;
        overflow: hidden;
        border-left: 4px solid transparent;
        animation: fadeInUp 0.6s ease-out backwards;
    }

    .action-card:nth-child(1) { animation-delay: 0.15s; }
    .action-card:nth-child(2) { animation-delay: 0.25s; }
    .action-card:nth-child(3) { animation-delay: 0.35s; }
    .action-card:nth-child(4) { animation-delay: 0.45s; }

    .action-card::after {
        content: '';
        position: absolute;
        bottom: 0;
        left: 0;
        right: 0;
        height: 3px;
        background: var(--gradient-accent);
        transform: scaleX(0);
        transition: transform 0.3s ease;
    }

    .action-card:hover::after {
        transform: scaleX(1);
    }

    .action-card:nth-child(1):hover {
        border-left-color: #00b894;
        box-shadow: 0 8px 30px rgba(0, 184, 148, 0.2);
    }

    .action-card:nth-child(2):hover {
        border-left-color: #e74c3c;
        box-shadow: 0 8px 30px rgba(231, 76, 60, 0.2);
    }

    .action-card:nth-child(3):hover {
        border-left-color: #3498db;
        box-shadow: 0 8px 30px rgba(52, 152, 219, 0.2);
    }

    .action-card:nth-child(4):hover {
        border-left-color: #f39c12;
        box-shadow: 0 8px 30px rgba(243, 156, 18, 0.2);
    }

    .action-icon {
        width: 70px;
        height: 70px;
        border-radius: var(--radius-full);
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 2rem;
        margin-bottom: 1.5rem;
        background: var(--gradient-accent);
        color: var(--primary-dark);
        box-shadow: 0 4px 20px rgba(100, 255, 218, 0.35);
    }

    .action-card h3 {
        font-family: 'Poppins', sans-serif;
        font-weight: 600;
        font-size: 1.4rem;
        margin-bottom: 0.75rem;
        color: var(--primary-dark);
    }

    .action-card p {
        color: #777;
        margin-bottom: 1.5rem;
        line-height: 1.7;
    }

    /* Button Styles */
    .btn-action {
        padding: 10px 28px;
        font-weight: 600;
        border-radius: var(--radius-sm);
        transition: all 0.3s ease;
        border: none;
        position: relative;
        overflow: hidden;
    }

    .btn-action::before {
        content: '';
        position: absolute;
        top: 50%;
        left: 50%;
        width: 0;
        height: 0;
        border-radius: 50%;
        background: rgba(255, 255, 255, 0.2);
        transform: translate(-50%, -50%);
        transition: width 0.5s, height 0.5s;
    }

    .btn-action:hover::before {
        width: 300px;
        height: 300px;
    }

    .btn-success {
        background: linear-gradient(135deg, #00b894 0%, #00cec9 100%);
        color: white;
        box-shadow: 0 4px 15px rgba(0, 184, 148, 0.3);
    }

    .btn-success:hover {
        transform: translateY(-3px);
        box-shadow: 0 8px 25px rgba(0, 184, 148, 0.4);
    }

    .btn-danger {
        background: linear-gradient(135deg, #e74c3c 0%, #c0392b 100%);
        color: white;
        box-shadow: 0 4px 15px rgba(231, 76, 60, 0.3);
    }

    .btn-danger:hover {
        transform: translateY(-3px);
        box-shadow: 0 8px 25px rgba(231, 76, 60, 0.4);
    }

    .btn-primary {
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        color: white;
        box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
    }

    .btn-primary:hover {
        transform: translateY(-3px);
        box-shadow: 0 8px 25px rgba(102, 126, 234, 0.4);
    }

    .btn-info {
        background: linear-gradient(135deg, #0984e3 0%, #74b9ff 100%);
        color: white;
        box-shadow: 0 4px 15px rgba(9, 132, 227, 0.3);
    }

    .btn-info:hover {
        transform: translateY(-3px);
        box-shadow: 0 8px 25px rgba(9, 132, 227, 0.4);
    }

    /* Recent Activity */
    .activity-section {
        background: white;
        border-radius: var(--radius-md);
        padding: 2rem;
        box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
        animation: fadeInUp 0.7s ease-out backwards;
        animation-delay: 0.5s;
    }

    .activity-section h3 {
        font-family: 'Poppins', sans-serif;
        font-weight: 600;
        color: var(--primary-dark);
        margin-bottom: 1.5rem;
        display: flex;
        align-items: center;
        gap: 10px;
    }

    .activity-list {
        list-style: none;
        padding: 0;
    }

    .activity-item {
        padding: 1rem;
        border-left: 3px solid var(--accent);
        background: rgba(100, 255, 218, 0.05);
        margin-bottom: 0.75rem;
        border-radius: 0 8px 8px 0;
        transition: all 0.3s ease;
    }

    .activity-item:hover {
        background: rgba(100, 255, 218, 0.1);
        transform: translateX(5px);
    }

    .activity-time {
        font-size: 0.85rem;
        color: #999;
        margin-bottom: 0.25rem;
    }

    .activity-desc {
        color: var(--primary-dark);
        font-weight: 500;
    }

    /* Quick Stats */
    .quick-stats {
        display: flex;
        justify-content: space-around;
        flex-wrap: wrap;
        gap: 2rem;
        margin-bottom: 2rem;
    }

    .quick-stat {
        text-align: center;
        flex: 1;
        min-width: 150px;
    }

    .quick-stat-value {
        font-size: 2.5rem;
        font-weight: 700;
        background: var(--gradient-accent);
        -webkit-background-clip: text;
        background-clip: text;
        -webkit-text-fill-color: transparent;
    }

    .quick-stat-label {
        color: #666;
        font-size: 0.9rem;
        font-weight: 600;
        text-transform: uppercase;
        letter-spacing: 0.5px;
    }

    /* Buttons Grid */
    .buttons-grid {
        display: grid;
        grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
        gap: 1rem;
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
</style>

<main>
    <!-- Dashboard Header -->
    <div class="dashboard-header">
        <div class="row align-items-center">
            <div class="col-lg-8">
                <h1><i class="bi bi-speedometer2 me-3"></i>Admin Dashboard</h1>
                <p class="welcome-text mb-0">
                    Welcome back, <%= name %>! Here's what's happening in your banking system.
                </p>
            </div>
            <div class="col-lg-4 text-end">
                <div class="quick-stats mt-3 mt-lg-0">
                    <div class="quick-stat">
                        <div class="quick-stat-value">
                            <c:choose>
                                <c:when test="${not empty userCount and userCount > 0}">
                                    ${userCount}
                                </c:when>
                                <c:otherwise>
                                    0
                                </c:otherwise>
                            </c:choose>
                        </div>
                        <div class="quick-stat-label">Users</div>
                    </div>
                    <div class="quick-stat">
                        <div class="quick-stat-value">
                            <c:choose>
                                <c:when test="${not empty totalBalance}">
                                    $<fmt:formatNumber value="${totalBalance}" type="number" maxFractionDigits="0"/>
                                </c:when>
                                <c:otherwise>
                                    $0
                                </c:otherwise>
                            </c:choose>
                        </div>
                        <div class="quick-stat-label">Total Balance</div>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <!-- Stats Cards -->
    <div class="row mb-4">
        <!-- Active Users Card -->
        <div class="col-md-3">
            <div class="stat-card">
                <div class="stat-icon">
                    <i class="bi bi-people"></i>
                </div>
                <div class="stat-value">
                    <c:choose>
                        <c:when test="${not empty userCount and userCount > 0}">
                            ${userCount}
                        </c:when>
                        <c:otherwise>
                            0
                        </c:otherwise>
                    </c:choose>
                </div>
                <div class="stat-label">Active Users</div>
            </div>
        </div>

        <!-- Total Balance Card -->
        <div class="col-md-3">
            <div class="stat-card">
                <div class="stat-icon">
                    <i class="bi bi-cash-stack"></i>
                </div>
                <div class="stat-value">
                    <c:choose>
                        <c:when test="${not empty totalBalance}">
                            $<fmt:formatNumber value="${totalBalance}" type="number" maxFractionDigits="2"/>
                        </c:when>
                        <c:otherwise>
                            $0.00
                        </c:otherwise>
                    </c:choose>
                </div>
                <div class="stat-label">Total Balance</div>
            </div>
        </div>

        <!-- Total Transactions Card -->
        <div class="col-md-3">
            <div class="stat-card">
                <div class="stat-icon">
                    <i class="bi bi-arrow-left-right"></i>
                </div>
                <div class="stat-value">
                    <c:choose>
                        <c:when test="${not empty txStats.transaction_count}">
                            ${txStats.transaction_count}
                        </c:when>
                        <c:otherwise>
                            0
                        </c:otherwise>
                    </c:choose>
                </div>
                <div class="stat-label">Total Transactions</div>
            </div>
        </div>

        <!-- Today's Transactions Card -->
        <div class="col-md-3">
            <div class="stat-card">
                <div class="stat-icon">
                    <i class="bi bi-clock-history"></i>
                </div>
                <div class="stat-value">
                    <c:choose>
                        <c:when test="${not empty todayTxCount}">
                            ${todayTxCount}
                        </c:when>
                        <c:otherwise>
                            0
                        </c:otherwise>
                    </c:choose>
                </div>
                <div class="stat-label">Today's Transactions</div>
            </div>
        </div>
    </div>

    <!-- Action Cards -->
    <div class="actions-grid">
        <div class="action-card">
            <div class="action-icon">
                <i class="bi bi-person-plus"></i>
            </div>
            <h3>Add Account</h3>
            <p>Create new user accounts with automatic account number generation and customizable limits.</p>
            <a href="${pageContext.request.contextPath}/admin/add" class="btn btn-action btn-success">
                <i class="bi bi-plus-circle me-2"></i>Create Account
            </a>
        </div>

        <div class="action-card">
            <div class="action-icon">
                <i class="bi bi-people"></i>
            </div>
            <h3>View All Users</h3>
            <p>Browse complete user list with balances, account details, and account management options.</p>
            <a href="${pageContext.request.contextPath}/admin/users" class="btn btn-action btn-primary">
                <i class="bi bi-eye me-2"></i>View Users
            </a>
        </div>

        <div class="action-card">
            <div class="action-icon">
                <i class="bi bi-cash-stack"></i>
            </div>
            <h3>Total Balance</h3>
            <p>View aggregate statistics including total deposits, withdrawals, and system-wide balance.</p>
            <a href="${pageContext.request.contextPath}/admin/total" class="btn btn-action btn-info">
                <i class="bi bi-bar-chart me-2"></i>View Statistics
            </a>
        </div>

        <div class="action-card">
            <div class="action-icon">
                <i class="bi bi-person-dash"></i>
            </div>
            <h3>Remove Account</h3>
            <p>Deactivate or remove user accounts with proper cleanup of associated transaction data.</p>
            <a href="${pageContext.request.contextPath}/admin/remove" class="btn btn-action btn-danger">
                <i class="bi bi-trash me-2"></i>Remove Account
            </a>
        </div>
    </div>

    <!-- Transaction Volume Stats -->
    <div class="row mb-4">
        <div class="col-12">
            <div class="card">
                <div class="card-header">
                    <i class="bi bi-graph-up me-2"></i>Transaction Volume (All Time)
                </div>
                <div class="card-body">
                    <div class="row text-center">
                        <div class="col-md-4 mb-3 mb-md-0">
                            <div class="stat-value text-success">
                                $<fmt:formatNumber value="${txStats.total_deposits != null ? txStats.total_deposits : 0}" type="number" maxFractionDigits="2"/>
                            </div>
                            <div class="stat-label">Total Deposits</div>
                        </div>
                        <div class="col-md-4 mb-3 mb-md-0">
                            <div class="stat-value text-danger">
                                $<fmt:formatNumber value="${txStats.total_withdrawals != null ? txStats.total_withdrawals : 0}" type="number" maxFractionDigits="2"/>
                            </div>
                            <div class="stat-label">Total Withdrawals</div>
                        </div>
                        <div class="col-md-4">
                            <div class="stat-value text-primary">
                                $<fmt:formatNumber value="${txStats.total_transfers != null ? txStats.total_transfers : 0}" type="number" maxFractionDigits="2"/>
                            </div>
                            <div class="stat-label">Total Transfers</div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <!-- Recent Activity / Quick Links & System Status -->
    <div class="row">
        <div class="col-lg-6 mb-4">
            <div class="activity-section">
                <h3><i class="bi bi-clock-history"></i> Recent Admin Activity</h3>
                <c:choose>
                    <c:when test="${not empty recentAudits}">
                        <ul class="activity-list">
                            <c:forEach var="audit" items="${recentAudits}">
                                <li class="activity-item">
                                    <div class="activity-time">
                                        ${audit.formattedCreatedAt}
                                    </div>
                                    <div class="activity-desc">
                                            ${audit.adminName} - ${audit.action}
                                            <c:if test="${not empty audit.details}">
                                                <br><small class="text-muted">${audit.details}</small>
                                            </c:if>
                                    </div>
                                </li>
                            </c:forEach>
                        </ul>
                        <div class="text-center mt-3">
                            <a href="${pageContext.request.contextPath}/admin/audit-logs" class="btn btn-outline-primary btn-sm">
                                <i class="bi bi-eye me-1"></i>View All Audit Logs
                            </a>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <p class="text-muted text-center py-3">No audit logs found.</p>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>

        <div class="col-lg-6 mb-4">
            <div class="activity-section">
                <h3><i class="bi bi-shield-check"></i> System Status</h3>
                <div class="d-flex align-items-center mb-3 p-3" style="background: rgba(0, 184, 148, 0.1); border-radius: 8px;">
                    <i class="bi bi-check-circle-fill text-success fs-4 me-3"></i>
                    <div>
                        <strong class="text-success">All Systems Operational</strong>
                        <div class="small text-muted">Database connected • Security active</div>
                    </div>
                </div>
                <div class="d-flex align-items-center p-3" style="background: rgba(100, 255, 218, 0.05); border-radius: 8px;">
                    <i class="bi bi-lock-fill text-info fs-4 me-3"></i>
                    <div>
                        <strong class="text-info">Security Level: Maximum</strong>
                        <div class="small text-muted">PBKDF2 hashing • CSRF protection • Encrypted sessions</div>
                    </div>
                </div>
                <hr class="my-3">
                <div class="d-flex align-items-center p-3" style="background: rgba(100, 255, 218, 0.05); border-radius: 8px;">
                    <i class="bi bi-info-circle me-3" style="color: var(--accent-primary); font-size: 1.5rem;"></i>
                    <div>
                        <div class="small text-muted mb-1">Transaction Categories Tracked</div>
                        <div class="d-flex flex-wrap gap-2">
                            <span class="badge bg-success">DEPOSIT</span>
                            <span class="badge bg-danger">WITHDRAW</span>
                            <span class="badge bg-primary">TRANSFER</span>
                            <span class="badge bg-info">INTEREST</span>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</main>

<script>
    // Add hover sound effect simulation
    document.querySelectorAll('.action-card, .stat-card').forEach(card => {
        card.addEventListener('mouseenter', function() {
            this.style.cursor = 'pointer';
        });
    });

    // Soft autofocus on first button after page load
    document.addEventListener('DOMContentLoaded', function() {
        const firstAction = document.querySelector('.action-card a');
        if (firstAction) {
            setTimeout(() => {
                firstAction.classList.add('animate-pulse');
            }, 1000);
        }
    });

    // Stats counter animation
    function animateCounter(element, target) {
        let current = 0;
        const increment = target / 50;
        const timer = setInterval(() => {
            current += increment;
            if (current >= target) {
                element.textContent = target;
                clearInterval(timer);
            } else {
                element.textContent = Math.floor(current);
            }
        }, 30);
    }

    // Trigger counter animation when stats are visible
    const observer = new IntersectionObserver((entries) => {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                const statValues = entry.target.querySelectorAll('.stat-value');
                statValues.forEach(stat => {
                    const text = stat.textContent;
                    if (text.includes('$')) {
                        // Currency format - just animate once
                        stat.style.opacity = '0';
                        setTimeout(() => stat.style.opacity = '1', 300);
                    }
                });
            }
        });
    }, { threshold: 0.5 });

    const statCards = document.querySelectorAll('.stat-card');
    statCards.forEach(card => observer.observe(card));
</script>
