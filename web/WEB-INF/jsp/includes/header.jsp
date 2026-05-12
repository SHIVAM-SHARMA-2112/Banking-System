<%@ page import="model.User" %>
<%
    User currentUser = (User) session.getAttribute("user");
    String role = (String) session.getAttribute("role");
    String name = (String) session.getAttribute("name");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>SecureBank - <%= request.getRequestURI().contains("admin") ? "Admin" : "User" %> Dashboard</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.0/font/bootstrap-icons.css">
    <link href="${pageContext.request.contextPath}/style.css" rel="stylesheet">
</head>
<body>
<nav class="navbar navbar-expand-lg">
    <div class="container-fluid">
        <a class="navbar-brand" href="${pageContext.request.contextPath}/">
            <svg width="35" height="35" viewBox="0 0 40 40" fill="none" xmlns="http://www.w3.org/2000/svg">
                <rect width="40" height="40" rx="8" fill="url(#brandGradient)"/>
                <path d="M20 8L28 14V26L20 32L12 26V14L20 8Z" stroke="#0a192f" stroke-width="2" fill="none"/>
                <path d="M20 20L28 14" stroke="#0a192f" stroke-width="2"/>
                <path d="M20 20L12 14" stroke="#0a192f" stroke-width="2"/>
                <defs>
                    <linearGradient id="brandGradient" x1="0" y1="0" x2="40" y2="40">
                        <stop offset="0%" stop-color="#64ffda"/>
                        <stop offset="100%" stop-color="#667eea"/>
                    </linearGradient>
                </defs>
            </svg>
            SecureBank
        </a>
        <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarNav"
                aria-controls="navbarNav" aria-expanded="false" aria-label="Toggle navigation">
            <span class="navbar-toggler-icon"></span>
        </button>
        <div class="collapse navbar-collapse" id="navbarNav">
            <ul class="navbar-nav ms-auto align-items-center">
                <% if (currentUser != null) { %>
                    <li class="nav-item me-3">
                        <span class="user-badge">
                            <i class="bi bi-person-circle me-2"></i>
                            <strong><%= name %></strong>
                        </span>
                    </li>
                    <li class="nav-item me-3">
                        <span class="role-badge <%= role %>">
                            <%= role %>
                        </span>
                    </li>
                    <% if ("ADMIN".equals(role)) { %>
                        <li class="nav-item">
                            <a class="nav-link active" href="${pageContext.request.contextPath}/admin/panel">
                                <i class="bi bi-speedometer2 me-1"></i> Dashboard
                            </a>
                        </li>
                        <li class="nav-item dropdown">
                            <a class="nav-link dropdown-toggle" href="#" id="adminDropdown" role="button"
                               data-bs-toggle="dropdown" aria-expanded="false">
                                <i class="bi bi-gear me-1"></i> Administration
                            </a>
                            <ul class="dropdown-menu dropdown-menu" aria-labelledby="adminDropdown">
                                <li>
                                    <a class="dropdown-item" href="${pageContext.request.contextPath}/admin/add">
                                        <i class="bi bi-person-plus me-2"></i>Add Account
                                    </a>
                                </li>
                                <li>
                                    <a class="dropdown-item" href="${pageContext.request.contextPath}/admin/users">
                                        <i class="bi bi-people me-2"></i>View All Users
                                    </a>
                                </li>
                                <li>
                                    <a class="dropdown-item" href="${pageContext.request.contextPath}/admin/total">
                                        <i class="bi bi-cash-stack me-2"></i>Total Balance
                                    </a>
                                </li>
                                <li>
                                    <a class="dropdown-item" href="${pageContext.request.contextPath}/admin/remove">
                                        <i class="bi bi-person-dash me-2"></i>Remove Account
                                    </a>
                                </li>
                                <li><hr class="dropdown-divider"></li>
                                <li>
                                    <a class="dropdown-item" href="${pageContext.request.contextPath}/admin/recovery">
                                        <i class="bi bi-key me-2"></i>Reset Password
                                    </a>
                                </li>
                            </ul>
                        </li>
                    <% } else { %>
                        <li class="nav-item">
                            <a class="nav-link" href="${pageContext.request.contextPath}/user/panel">
                                <i class="bi bi-house-door me-1"></i> Home
                            </a>
                        </li>
                        <li class="nav-item dropdown">
                            <a class="nav-link dropdown-toggle" href="#" id="transactionDropdown" role="button"
                               data-bs-toggle="dropdown" aria-expanded="false">
                                <i class="bi bi-arrow-left-right me-1"></i> Transactions
                            </a>
                            <ul class="dropdown-menu dropdown-menu" aria-labelledby="transactionDropdown">
                                <li>
                                    <a class="dropdown-item" href="${pageContext.request.contextPath}/user/deposit">
                                        <i class="bi bi-arrow-down-circle me-2 text-success"></i>Deposit
                                    </a>
                                </li>
                                <li>
                                    <a class="dropdown-item" href="${pageContext.request.contextPath}/user/withdraw">
                                        <i class="bi bi-arrow-up-circle me-2 text-danger"></i>Withdraw
                                    </a>
                                </li>
                                <li>
                                    <a class="dropdown-item" href="${pageContext.request.contextPath}/user/transfer">
                                        <i class="bi bi-arrow-left-right me-2 text-primary"></i>Transfer
                                    </a>
                                </li>
                                <li><hr class="dropdown-divider"></li>
                                <li>
                                    <a class="dropdown-item" href="${pageContext.request.contextPath}/user/balance">
                                        <i class="bi bi-eye me-2"></i>Check Balance
                                    </a>
                                </li>
                                <li>
                                    <a class="dropdown-item" href="${pageContext.request.contextPath}/user/transactions">
                                        <i class="bi bi-list-ul me-2"></i>Transaction History
                                    </a>
                                </li>
                                <li>
                                    <a class="dropdown-item" href="${pageContext.request.contextPath}/user/scheduledTransfers">
                                        <i class="bi bi-calendar-repeat me-2"></i>Scheduled Transfers
                                    </a>
                                </li>
                            </ul>
                        </li>
                        <li class="nav-item">
                            <a class="nav-link" href="${pageContext.request.contextPath}/user/profile">
                                <i class="bi bi-person me-1"></i> Profile
                            </a>
                        </li>
                    <% } %>
                    <li class="nav-item">
                        <div class="theme-switch-wrapper">
                            <label class="theme-switch" for="themeToggle">
                                <input type="checkbox" id="themeToggle" class="theme-checkbox">
                                <span class="theme-slider">
                                    <span class="theme-icon sun-icon">
                                        <i class="bi bi-sun-fill"></i>
                                    </span>
                                    <span class="theme-icon moon-icon">
                                        <i class="bi bi-moon-fill"></i>
                                    </span>
                                </span>
                            </label>
                        </div>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link logout-btn" href="${pageContext.request.contextPath}/logout">
                            <i class="bi bi-box-arrow-right me-1"></i> Logout
                        </a>
                    </li>
                <% } else { %>
                    <li class="nav-item">
                        <a class="nav-link login-btn" href="${pageContext.request.contextPath}/index.html">
                            <i class="bi bi-box-arrow-in-right me-1"></i> Login
                        </a>
                    </li>
                <% } %>
            </ul>
        </div>
    </div>
</nav>

<div class="container mt-3 animate-fade-in">
    <div class="row">
        <div class="col-12">
            <div class="breadcrumb-nav">
                <nav aria-label="breadcrumb">
                    <ol class="breadcrumb mb-0">
                        <li class="breadcrumb-item">
                            <a href="${pageContext.request.contextPath}/">
                                <i class="bi bi-house-door"></i>
                            </a>
                        </li>
                        <% if (currentUser != null) { %>
                            <li class="breadcrumb-item active" aria-current="page">
                                <%= "ADMIN".equals(role) ? "Admin Dashboard" : "User Dashboard" %>
                            </li>
                        <% } %>
                    </ol>
                </nav>
            </div>
        </div>
    </div>
</div>

<%@ include file="footer.jsp" %>
<style>
    /* Navbar Enhancement */
    .navbar {
        background: linear-gradient(135deg, #0a192f 0%, #172a45 100%) !important;
        backdrop-filter: blur(10px);
        border-bottom: 1px solid rgba(100, 255, 218, 0.2);
        box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
        transition: all 0.3s ease;
        padding: 1rem 2rem;
    }

    .navbar-brand {
        font-family: 'Poppins', sans-serif;
        font-weight: 700;
        font-size: 1.5rem !important;
        display: flex;
        align-items: center;
        gap: 10px;
    }

    .nav-link {
        font-weight: 500;
        padding: 0.6rem 1rem !important;
        border-radius: 8px;
        transition: all 0.3s ease;
        position: relative;
        overflow: hidden;
    }

    .nav-link:hover {
        background: rgba(100, 255, 218, 0.1);
        color: #64ffda !important;
        transform: translateY(-2px);
    }

    .nav-link.active {
        background: rgba(100, 255, 218, 0.15);
        color: #64ffda !important;
    }

    .nav-link i {
        font-size: 1.1rem;
    }

    .dropdown-menu {
        background: #172a45;
        border: 1px solid rgba(100, 255, 218, 0.2);
        backdrop-filter: blur(10px);
        border-radius: 8px !important;
        box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2);
    }

    .dropdown-item {
        color: rgba(255, 255, 255, 0.85);
        padding: 10px 20px;
        transition: all 0.2s ease;
    }

    .dropdown-item:hover {
        background: rgba(100, 255, 218, 0.15);
        color: #64ffda !important;
        transform: translateX(5px);
    }

    .dropdown-divider {
        border-color: rgba(255, 255, 255, 0.1);
    }

    /* User & Role Badges */
    .user-badge {
        display: inline-flex;
        align-items: center;
        padding: 6px 14px;
        background: rgba(255, 255, 255, 0.1);
        border-radius: 20px;
        color: rgba(255, 255, 255, 0.9);
        font-size: 0.9rem;
        font-weight: 500;
    }

    .role-badge {
        padding: 4px 12px;
        border-radius: 12px;
        font-size: 0.75rem;
        font-weight: 600;
        text-transform: uppercase;
        letter-spacing: 0.5px;
    }

    .role-badge.ADMIN {
        background: linear-gradient(135deg, #e74c3c 0%, #c0392b 100%);
        color: white;
    }

    .role-badge.USER {
        background: linear-gradient(135deg, #3498db 0%, #2980b9 100%);
        color: white;
    }

    .logout-btn {
        background: rgba(231, 76, 60, 0.15);
        border: 1px solid rgba(231, 76, 60, 0.3);
        border-radius: 8px;
        color: #e74c3c !important;
    }

    .logout-btn:hover {
        background: #e74c3c;
        color: white !important;
        transform: translateY(-2px);
    }

    .login-btn {
        background: linear-gradient(135deg, #64ffda 0%, #00b894 100%);
        color: #0a192f !important;
        border-radius: 8px;
        font-weight: 600;
    }

    .login-btn:hover {
        transform: translateY(-2px);
        box-shadow: 0 4px 15px rgba(100, 255, 218, 0.4);
        background: linear-gradient(135deg, #00b894 0%, #64ffda 100%);
    }

    /* Breadcrumb */
    .breadcrumb {
        background: rgba(255, 255, 255, 0.5);
        backdrop-filter: blur(10px);
        border-radius: 8px;
        padding: 8px 15px !important;
    }

    .breadcrumb-item + .breadcrumb-item::before {
        color: rgba(100, 255, 218, 0.6);
    }

    .breadcrumb-item a {
        color: #667eea;
        text-decoration: none;
        transition: color 0.2s ease;
    }

    .breadcrumb-item a:hover {
        color: #64ffda;
    }

    .breadcrumb-item.active {
        color: #0a192f;
        font-weight: 500;
    }

    /* Alert Container */

    @media (max-width: 768px) {
        .navbar {
            padding: 0.75rem 1rem !important;
        }

        .navbar-brand span {
            font-size: 1.2rem;
        }

        .nav-link span {
            display: none;
        }

        .dropdown-menu {
            position: static !important;
            margin-top: 0.5rem;
        }

        .alert-container {
            padding: 0 1rem;
            margin-top: 1rem;
        }
    }
</style>

<script>
    // Theme Toggle Functionality (Switch Toggle)
    (function() {
        const themeCheckbox = document.getElementById('themeToggle');
        if (!themeCheckbox) return;

        // Check for saved theme preference or default to light
        const savedTheme = localStorage.getItem('theme') || 'light';
        const isDark = savedTheme === 'dark';

        // Set initial state
        document.documentElement.setAttribute('data-theme', savedTheme);
        themeCheckbox.checked = isDark;

        // Toggle theme on checkbox change
        themeCheckbox.addEventListener('change', function() {
            const html = document.documentElement;
            const newTheme = this.checked ? 'dark' : 'light';

            html.setAttribute('data-theme', newTheme);
            localStorage.setItem('theme', newTheme);
        });

        // Optional: Listen for system preference changes
        if (window.matchMedia) {
            const mediaQuery = window.matchMedia('(prefers-color-scheme: dark)');
            mediaQuery.addEventListener('change', e => {
                if (!localStorage.getItem('theme')) {
                    const newTheme = e.matches ? 'dark' : 'light';
                    document.documentElement.setAttribute('data-theme', newTheme);
                    themeCheckbox.checked = e.matches;
                }
            });
        }
    })();
</script>

</body>
</html>
