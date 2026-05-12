<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/includes/header.jsp" %>
<%@ include file="/WEB-INF/jsp/common/alert.jsp" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>

<style>
    .transactions-container {
        animation: fadeInUp 0.6s ease-out;
    }

    .transactions-header {
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        color: white;
        padding: 2rem;
        border-radius: var(--radius-lg);
        margin-bottom: 2rem;
        box-shadow: 0 10px 40px rgba(102, 126, 234, 0.3);
    }

    .transactions-header h2 {
        font-family: 'Poppins', sans-serif;
        font-weight: 700;
        margin-bottom: 0.5rem;
        display: flex;
        align-items: center;
        gap: 12px;
    }

    .stats-bar {
        display: flex;
        gap: 2rem;
        margin-top: 1rem;
        flex-wrap: wrap;
    }

    .stat-item {
        display: flex;
        align-items: center;
        gap: 8px;
        font-size: 1.1rem;
    }

    .stat-item i {
        color: var(--accent);
    }

    /* Filter Section */
    .filter-section {
        background: white;
        border-radius: var(--radius-md);
        padding: 1.5rem;
        margin-bottom: 2rem;
        box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
    }

    .form-control:focus, .form-select:focus {
        border-color: #64ffda;
        box-shadow: 0 0 0 0.2rem rgba(100, 255, 218, 0.25);
    }

    .btn-filter {
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        color: white;
        border: none;
        padding: 10px 24px;
        font-weight: 600;
        border-radius: var(--radius-sm);
        transition: all 0.3s ease;
    }

    .btn-filter:hover {
        transform: translateY(-2px);
        box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
    }

    .btn-clear {
        background: #f8f9fa;
        color: #666;
        border: 2px solid #e0e0e0;
        padding: 10px 24px;
        font-weight: 600;
        border-radius: var(--radius-sm);
    }

    .btn-clear:hover {
        background: #e9ecef;
    }

    /* Table Card */
    .table-card {
        background: white;
        border-radius: var(--radius-md);
        overflow: hidden;
        box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
    }

    .table {
        margin-bottom: 0;
    }

    .table thead {
        background: var(--gradient-dark);
    }

    .table thead th {
        color: white;
        font-weight: 600;
        padding: 1rem;
        border: none;
        position: sticky;
        top: 0;
    }

    .table tbody td {
        padding: 1rem;
        vertical-align: middle;
        border-color: rgba(0, 0, 0, 0.05);
        transition: background 0.2s ease;
    }

    .table-hover tbody tr {
        cursor: pointer;
    }

    .table-hover tbody tr:hover {
        background: rgba(100, 255, 218, 0.08) !important;
        transform: scale(1.005);
        box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
    }

    .table-hover tbody tr {
        animation: fadeIn 0.4s ease-out backwards;
    }

    .table-hover tbody tr:nth-child(1) { animation-delay: 0.05s; }
    .table-hover tbody tr:nth-child(2) { animation-delay: 0.1s; }
    .table-hover tbody tr:nth-child(3) { animation-delay: 0.15s; }
    .table-hover tbody tr:nth-child(4) { animation-delay: 0.2s; }
    .table-hover tbody tr:nth-child(5) { animation-delay: 0.25s; }

    /* Transaction Type Badges */
    .badge-deposit {
        display: inline-flex;
        align-items: center;
        gap: 6px;
        padding: 6px 12px;
        background: rgba(0, 184, 148, 0.15);
        color: #00b894;
        border-radius: 20px;
        font-weight: 600;
    }

    .badge-withdraw {
        display: inline-flex;
        align-items: center;
        gap: 6px;
        padding: 6px 12px;
        background: rgba(231, 76, 60, 0.15);
        color: #e74c3c;
        border-radius: 20px;
        font-weight: 600;
    }

    .badge-transfer {
        display: inline-flex;
        align-items: center;
        gap: 6px;
        padding: 6px 12px;
        background: rgba(52, 152, 219, 0.15);
        color: #3498db;
        border-radius: 20px;
        font-weight: 600;
    }

    .badge-pill {
        border-radius: 20px;
        padding: 4px 12px;
        font-size: 0.75rem;
        font-weight: 600;
        background: rgba(243, 156, 18, 0.15);
        color: #f39c12;
    }

    /* Empty State */
    .empty-state {
        text-align: center;
        padding: 4rem 2rem;
    }

    .empty-state i {
        font-size: 4rem;
        color: #ddd;
        margin-bottom: 1rem;
    }

    .empty-state h5 {
        color: #999;
        font-weight: 600;
    }

    /* Category Tags */
    .category-tag {
        display: inline-block;
        padding: 4px 10px;
        background: rgba(102, 126, 234, 0.1);
        color: #667eea;
        border-radius: var(--radius-sm);
        font-size: 0.8rem;
        font-weight: 600;
        margin-top: 4px;
    }

    /* Reference Number */
    .ref-number {
        font-family: 'Courier New', monospace;
        font-size: 0.85rem;
        color: #666;
        background: #f8f9fa;
        padding: 4px 8px;
        border-radius: 4px;
        margin-top: 4px;
        display: inline-block;
    }

    /* Animations */
    @keyframes fadeIn {
        from { opacity: 0; transform: translateY(10px); }
        to { opacity: 1; transform: translateY(0); }
    }

    @media (max-width: 768px) {
        .stats-bar {
            gap: 1rem;
        }

        .table-responsive {
            border-radius: var(--radius-sm);
            overflow: hidden;
        }

        .table thead th,
        .table tbody td {
            padding: 0.75rem 0.5rem;
            font-size: 0.9rem;
        }

        .badge-deposit,
        .badge-withdraw,
        .badge-transfer {
            padding: 4px 8px;
            font-size: 0.8rem;
        }
    }
</style>

<div class="container mt-4">
    <div class="transactions-container">
        <!-- Header -->
        <div class="transactions-header">
            <h2>
                <i class="bi bi-receipt"></i>
                Transaction History
            </h2>
            <p class="mb-0">Track all your financial activities</p>
            <div class="stats-bar">
                <div class="stat-item">
                    <i class="bi bi-filter"></i>
                    <span>Filter by date or view all</span>
                </div>
                <div class="stat-item">
                    <i class="bi bi-clock"></i>
                    Latest: ${not empty transactions ? 'Recent activity available' : 'No transactions yet'}
                </div>
            </div>
        </div>

        <!-- Filter Section -->
        <div class="filter-section">
            <form method="get" action="${pageContext.request.contextPath}/user/transactions" class="row g-3 align-items-end">
                <div class="col-md-3">
                    <label for="from" class="form-label">
                        <i class="bi bi-calendar-check me-2"></i>From Date
                    </label>
                    <input type="date" class="form-control" id="from" name="from"
                           value="${param.from != null ? param.from : ''}">
                </div>
                <div class="col-md-3">
                    <label for="to" class="form-label">
                        <i class="bi bi-calendar-x me-2"></i>To Date
                    </label>
                    <input type="date" class="form-control" id="to" name="to"
                           value="${param.to != null ? param.to : ''}">
                </div>
                <div class="col-md-2">
                    <button type="submit" class="btn btn-filter w-100">
                        <i class="bi bi-search me-2"></i>Filter
                    </button>
                </div>
                <div class="col-md-2">
                    <a href="${pageContext.request.contextPath}/user/transactions" class="btn btn-clear w-100 d-block text-center">
                        <i class="bi bi-x-circle me-2"></i>Clear
                    </a>
                </div>
            </form>
        </div>

        <!-- Transactions Table -->
        <c:choose>
            <c:when test="${not empty transactions}">
                <div class="table-card">
                    <div class="table-responsive">
                        <table class="table table-hover">
                            <thead>
                                <tr>
                                    <th width="150"><i class="bi bi-calendar-date me-2"></i>Date</th>
                                    <th width="120"><i class="bi bi-type me-2"></i>Type</th>
                                    <th width="130"><i class="bi bi-cash me-2"></i>Amount</th>
                                    <th width="130"><i class="bi bi-wallet2 me-2"></i>Balance</th>
                                    <th>Description</th>
                                    <th width="100">Category</th>
                                    <th width="150">Reference</th>
                                </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="tx" items="${transactions}">
                                <tr>
                                    <td>
                                        <small class="text-muted">${tx.createdAt}</small>
                                    </td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${tx.type == 'DEPOSIT'}">
                                                <span class="badge-deposit">
                                                    <i class="bi bi-arrow-down"></i>Deposit
                                                </span>
                                            </c:when>
                                            <c:when test="${tx.type == 'WITHDRAW'}">
                                                <span class="badge-withdraw">
                                                    <i class="bi bi-arrow-up"></i>Withdraw
                                                </span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge-transfer">
                                                    <i class="bi bi-arrow-left-right"></i>Transfer
                                                </span>
                                            </c:otherwise>
                                        </c:choose>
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
                                    <td>
                                        <c:out value="${tx.description != null ? tx.description : '-'}"/>
                                        <c:if test="${not empty tx.category}">
                                            <span class="category-tag">${tx.category}</span>
                                        </c:if>
                                    </td>
                                    <td>
                                        <c:if test="${not empty tx.category}">
                                            <span class="badge-pill">${tx.category}</span>
                                        </c:if>
                                    </td>
                                    <td>
                                        <c:if test="${not empty tx.referenceNumber}">
                                            <span class="ref-number">${tx.referenceNumber}</span>
                                        </c:if>
                                    </td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </div>

                <!-- Summary Stat -->
                <div class="mt-4 text-end">
                    <span class="badge bg-secondary">
                        <i class="bi bi-list-check me-2"></i>Showing ${transactions.size()} transaction(s)
                    </span>
                </div>
            </c:when>
            <c:otherwise>
                <div class="table-card">
                    <div class="empty-state">
                        <i class="bi bi-inbox"></i>
                        <h5>No Transactions Found</h5>
                        <p class="text-muted">
                            <c:choose>
                                <c:when test="${not empty param.from or not empty param.to}">
                                    Try adjusting your date range filters
                                </c:when>
                                <c:otherwise>
                                    Your transaction history will appear here once you make deposits or transfers.
                                </c:otherwise>
                            </c:choose>
                        </p>
                        <a href="${pageContext.request.contextPath}/user/deposit" class="btn btn-primary mt-3">
                            <i class="bi bi-plus-circle me-2"></i>Make Your First Deposit
                        </a>
                    </div>
                </div>
            </c:otherwise>
        </c:choose>

        <!-- Back Button -->
        <div class="mt-4">
            <a href="${pageContext.request.contextPath}/user/panel" class="btn btn-primary">
                <i class="bi bi-arrow-left me-2"></i>Back to Dashboard
            </a>
        </div>
    </div>
</div>

<script>
    // Set default date range to last 30 days
    document.addEventListener('DOMContentLoaded', function() {
        const fromInput = document.getElementById('from');
        const toInput = document.getElementById('to');

        if (!fromInput.value) {
            const thirtyDaysAgo = new Date();
            thirtyDaysAgo.setDate(thirtyDaysAgo.getDate() - 30);
            fromInput.value = thirtyDaysAgo.toISOString().split('T')[0];
        }

        if (!toInput.value) {
            toInput.value = new Date().toISOString().split('T')[0];
        }
    });

    // Add click handler to table rows to show details (could expand)
    document.querySelectorAll('.table-hover tbody tr').forEach(row => {
        row.addEventListener('click', function(e) {
            if (!e.target.closest('a') && !e.target.closest('button')) {
                // Could expand to show full transaction details
                this.style.transition = 'all 0.2s ease';
                this.style.backgroundColor = 'rgba(100, 255, 218, 0.12)';
                setTimeout(() => {
                    this.style.backgroundColor = '';
                }, 300);
            }
        });
    });
</script>
