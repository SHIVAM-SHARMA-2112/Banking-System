<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/includes/header.jsp" %>
<%@ include file="/WEB-INF/jsp/common/alert.jsp" %>
<%
    response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
    String token = (String) request.getAttribute("token");
    if (token == null && request.getParameter("token") != null) {
        token = request.getParameter("token");
    }
%>

<style>
    .reset-page {
        padding: 3rem 0;
        animation: fadeIn 0.6s ease-out;
    }

    .reset-card {
        background: white;
        border-radius: var(--radius-lg);
        padding: 3rem;
        box-shadow: 0 20px 60px rgba(0, 0, 0, 0.15);
        border-top: 5px solid #00b894;
    }

    .reset-icon {
        width: 90px;
        height: 90px;
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 2.5rem;
        margin: 0 auto 1.5rem;
        background: linear-gradient(135deg, rgba(0, 184, 148, 0.1) 0%, rgba(0, 206, 201, 0.1) 100%);
        color: #00b894;
        border: 3px solid rgba(0, 184, 148, 0.2);
    }

    .reset-title {
        font-family: 'Poppins', sans-serif;
        font-weight: 700;
        font-size: 1.8rem;
        color: var(--primary-dark);
        text-align: center;
        margin-bottom: 0.5rem;
    }

    .reset-subtitle {
        text-align: center;
        color: #888;
        margin-bottom: 2rem;
    }

    .password-strength {
        margin-top: 0.5rem;
        height: 4px;
        background: #e0e0e0;
        border-radius: 2px;
        overflow: hidden;
    }

    .password-strength-bar {
        height: 100%;
        width: 0%;
        transition: all 0.3s ease;
        border-radius: 2px;
    }

    .strength-weak { background: #e74c3c; width: 33%; }
    .strength-medium { background: #f39c12; width: 66%; }
    .strength-strong { background: #00b894; width: 100%; }

    .password-requirements {
        background: rgba(0, 0, 0, 0.02);
        border-radius: var(--radius-sm);
        padding: 1rem;
        margin-top: 1rem;
        font-size: 0.9rem;
    }

    .requirement {
        display: flex;
        align-items: center;
        gap: 8px;
        margin-bottom: 0.5rem;
        color: #666;
    }

    .requirement i {
        font-size: 0.8rem;
    }

    .requirement.met {
        color: #00b894;
    }

    .btn-submit {
        padding: 14px 32px;
        font-weight: 600;
        background: linear-gradient(135deg, #00b894 0%, #00cec9 100%);
        color: white;
        border: none;
        box-shadow: 0 4px 15px rgba(0, 184, 148, 0.3);
        transition: all 0.3s ease;
    }

    .btn-submit:hover {
        transform: translateY(-3px);
        box-shadow: 0 8px 25px rgba(0, 184, 148, 0.4);
    }

    .btn-cancel {
        background: #f8f9fa;
        color: #666;
        border: 2px solid #e0e0e0;
        padding: 14px 32px;
        font-weight: 600;
        border-radius: var(--radius-sm);
        transition: all 0.3s ease;
    }

    .btn-cancel:hover {
        background: #e9ecef;
        border-color: #ced4da;
    }

    @keyframes fadeIn {
        from { opacity: 0; transform: translateY(20px); }
        to { opacity: 1; transform: translateY(0); }
    }

    .token-display {
        background: rgba(102, 126, 234, 0.1);
        border: 2px dashed #667eea;
        border-radius: var(--radius-sm);
        padding: 1rem;
        text-align: center;
        font-family: 'Courier New', monospace;
        font-size: 1.1rem;
        color: #667eea;
        margin-bottom: 1.5rem;
        word-break: break-all;
    }

    @media (max-width: 768px) {
        .reset-card {
            padding: 2rem;
            margin: 1rem;
        }
    }
</style>

<div class="container reset-page">
    <div class="row justify-content-center">
        <div class="col-md-8 col-lg-6">
            <div class="reset-card">
                <div class="reset-icon">
                    <i class="bi bi-shield-check"></i>
                </div>
                <h2 class="reset-title">Reset Your Password</h2>
                <p class="reset-subtitle">
                    Create a new secure password for your account
                </p>

                <% if (token != null && !token.isEmpty()) { %>
                    <div class="token-display">
                        <i class="bi bi-key me-2"></i>
                        Reset Token: <strong><%= token %></strong>
                    </div>
                <% } %>

                <form action="${pageContext.request.contextPath}/reset/confirm" method="POST">
                    <input type="hidden" name="token" value="<%= token %>">

                    <div class="mb-4">
                        <label for="newPassword" class="form-label">
                            <i class="bi bi-lock me-2"></i>New Password
                        </label>
                        <div class="input-icon-group">
                            <i class="bi bi-lock input-icon"></i>
                            <input type="password" class="form-control" id="newPassword" name="newPassword"
                                   required minlength="6" placeholder="Enter new password" oninput="checkPasswordStrength(this.value)">
                        </div>
                        <div class="password-strength">
                            <div class="password-strength-bar" id="passwordStrength"></div>
                        </div>
                        <div class="password-requirements">
                            <div class="requirement" id="req-length">
                                <i class="bi bi-circle"></i> At least 6 characters
                            </div>
                            <div class="requirement" id="req-uppercase">
                                <i class="bi bi-circle"></i> Contains uppercase letter
                            </div>
                            <div class="requirement" id="req-number">
                                <i class="bi bi-circle"></i> Contains number
                            </div>
                        </div>
                    </div>

                    <div class="mb-4">
                        <label for="confirmPassword" class="form-label">
                            <i class="bi bi-lock-fill me-2"></i>Confirm New Password
                        </label>
                        <div class="input-icon-group">
                            <i class="bi bi-lock-fill input-icon"></i>
                            <input type="password" class="form-control" id="confirmPassword" name="confirmPassword"
                                   required minlength="6" placeholder="Re-enter your new password">
                        </div>
                        <small class="text-muted" id="passwordMatch" style="display: none; margin-top: 5px; color: #00b894;">
                            <i class="bi bi-check-circle me-1"></i>Passwords match
                        </small>
                    </div>

                    <div class="d-flex gap-3 mt-4">
                        <button type="submit" class="btn btn-submit flex-fill">
                            <i class="bi bi-check-circle me-2"></i>Reset Password
                        </button>
                        <a href="${pageContext.request.contextPath}/index.html" class="btn btn-cancel">
                            <i class="bi bi-x-circle me-2"></i>Cancel
                        </a>
                    </div>
                </form>
            </div>
        </div>
    </div>
</div>

<script>
    function checkPasswordStrength(password) {
        const strengthBar = document.getElementById('passwordStrength');
        const reqLength = document.getElementById('req-length');
        const reqUppercase = document.getElementById('req-uppercase');
        const reqNumber = document.getElementById('req-number');

        let strength = 0;

        // Check length
        if (password.length >= 6) {
            strength++;
            reqLength.classList.add('met');
            reqLength.querySelector('i').classList.remove('bi-circle');
            reqLength.querySelector('i').classList.add('bi-check-circle');
        } else {
            reqLength.classList.remove('met');
            reqLength.querySelector('i').classList.remove('bi-check-circle');
            reqLength.querySelector('i').classList.add('bi-circle');
        }

        // Check uppercase
        if (/[A-Z]/.test(password)) {
            strength++;
            reqUppercase.classList.add('met');
            reqUppercase.querySelector('i').classList.remove('bi-circle');
            reqUppercase.querySelector('i').classList.add('bi-check-circle');
        } else {
            reqUppercase.classList.remove('met');
            reqUppercase.querySelector('i').classList.remove('bi-check-circle');
            reqUppercase.querySelector('i').classList.add('bi-circle');
        }

        // Check number
        if (/[0-9]/.test(password)) {
            strength++;
            reqNumber.classList.add('met');
            reqNumber.querySelector('i').classList.remove('bi-circle');
            reqNumber.querySelector('i').classList.add('bi-check-circle');
        } else {
            reqNumber.classList.remove('met');
            reqNumber.querySelector('i').classList.remove('bi-check-circle');
            reqNumber.querySelector('i').classList.add('bi-circle');
        }

        // Update strength bar
        strengthBar.className = 'password-strength-bar';
        if (strength === 3) {
            strengthBar.classList.add('strength-strong');
        } else if (strength === 2) {
            strengthBar.classList.add('strength-medium');
        } else if (strength === 1) {
            strengthBar.classList.add('strength-weak');
        }
    }

    // Password match indicator
    document.getElementById('confirmPassword')?.addEventListener('input', function() {
        const newPassword = document.getElementById('newPassword').value;
        const matchMsg = document.getElementById('passwordMatch');

        if (this.value && newPassword === this.value) {
            matchMsg.style.display = 'block';
            matchMsg.style.color = '#00b894';
            matchMsg.innerHTML = '<i class="bi bi-check-circle me-1"></i>Passwords match';
        } else if (this.value) {
            matchMsg.style.display = 'block';
            matchMsg.style.color = '#e74c3c';
            matchMsg.innerHTML = '<i class="bi bi-x-circle me-1"></i>Passwords do not match';
        } else {
            matchMsg.style.display = 'none';
        }
    });

    document.querySelector('form')?.addEventListener('submit', function(e) {
        const newPassword = document.getElementById('newPassword').value;
        const confirmPassword = document.getElementById('confirmPassword').value;

        if (newPassword !== confirmPassword) {
            e.preventDefault();
            alert('Passwords do not match!');
            return false;
        }

        const btn = this.querySelector('button[type="submit"]');
        if (btn && !btn.disabled) {
            btn.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span>Resetting...';
            btn.disabled = true;
        }
    });
</script>
