<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/includes/header.jsp" %>
<%@ include file="/WEB-INF/jsp/common/alert.jsp" %>
<%
    response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
%>

<style>
    .recovery-page {
        padding: 3rem 0;
        animation: fadeIn 0.6s ease-out;
    }

    .recovery-card {
        background: white;
        border-radius: var(--radius-lg);
        padding: 3rem;
        box-shadow: 0 20px 60px rgba(0, 0, 0, 0.15);
        border-top: 5px solid #e74c3c;
    }

    .recovery-icon {
        width: 90px;
        height: 90px;
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 2.5rem;
        margin: 0 auto 1.5rem;
        background: linear-gradient(135deg, rgba(231, 76, 60, 0.1) 0%, rgba(225, 112, 85, 0.1) 100%);
        color: #e74c3c;
        border: 3px solid rgba(231, 76, 60, 0.2);
    }

    .recovery-title {
        font-family: 'Poppins', sans-serif;
        font-weight: 700;
        font-size: 1.8rem;
        color: var(--primary-dark);
        text-align: center;
        margin-bottom: 0.5rem;
    }

    .recovery-subtitle {
        text-align: center;
        color: #888;
        margin-bottom: 2rem;
    }

    .form-icon {
        width: 50px;
        height: 50px;
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        background: var(--gradient-accent);
        color: var(--primary-dark);
        font-size: 1.2rem;
    }

    .input-icon-group {
        position: relative;
    }

    .input-icon-group .form-control {
        padding-left: 45px;
    }

    .input-icon {
        position: absolute;
        left: 12px;
        top: 50%;
        transform: translateY(-50%);
        color: #999;
        font-size: 1.2rem;
        z-index: 10;
    }

    .btn-submit {
        padding: 14px 32px;
        font-weight: 600;
        background: linear-gradient(135deg, #e74c3c 0%, #c0392b 100%);
        color: white;
        border: none;
        box-shadow: 0 4px 15px rgba(231, 76, 60, 0.3);
        transition: all 0.3s ease;
    }

    .btn-submit:hover {
        transform: translateY(-3px);
        box-shadow: 0 8px 25px rgba(231, 76, 60, 0.4);
    }

    .btn-back {
        background: #f8f9fa;
        color: #666;
        border: 2px solid #e0e0e0;
        padding: 14px 32px;
        font-weight: 600;
        border-radius: var(--radius-sm);
        transition: all 0.3s ease;
    }

    .btn-back:hover {
        background: #e9ecef;
        border-color: #ced4da;
    }

    .help-box {
        background: rgba(102, 126, 234, 0.05);
        border-left: 4px solid #667eea;
        padding: 1rem 1.5rem;
        border-radius: 0 var(--radius-sm) var(--radius-sm) 0;
        margin-top: 1.5rem;
    }

    .help-box i {
        color: #667eea;
        margin-right: 8px;
    }

    @keyframes fadeIn {
        from { opacity: 0; transform: translateY(20px); }
        to { opacity: 1; transform: translateY(0); }
    }

    @media (max-width: 768px) {
        .recovery-card {
            padding: 2rem;
            margin: 1rem;
        }
    }
</style>

<div class="container recovery-page">
    <div class="row justify-content-center">
        <div class="col-md-8 col-lg-6">
            <div class="recovery-card">
                <div class="recovery-icon">
                    <i class="bi bi-key"></i>
                </div>
                <h2 class="recovery-title">Forgot Admin Password</h2>
                <p class="recovery-subtitle">
                    Enter your username to receive a password reset token via email
                </p>

                <form action="${pageContext.request.contextPath}/admin/recovery/forgot-password" method="POST">
                    <div class="mb-4">
                        <label for="username" class="form-label">
                            <i class="bi bi-person me-2"></i>Admin Username
                        </label>
                        <div class="input-icon-group">
                            <i class="bi bi-person input-icon"></i>
                            <input type="text" class="form-control" id="username" name="username"
                                   required autofocus placeholder="Enter your admin username">
                        </div>
                        <div class="help-box mt-3">
                            <i class="bi bi-info-circle-fill"></i>
                            <strong>How it works:</strong> After submitting, you'll receive an email with a password reset token.
                        </div>
                    </div>

                    <div class="d-flex gap-3 mt-4">
                        <button type="submit" class="btn btn-submit flex-fill">
                            <i class="bi bi-envelope-paper me-2"></i>Send Reset Token
                        </button>
                        <a href="${pageContext.request.contextPath}/Admin.html" class="btn btn-back">
                            <i class="bi bi-arrow-left me-2"></i>Back to Login
                        </a>
                    </div>
                </form>
            </div>
        </div>
    </div>
</div>

<script>
    document.querySelector('form')?.addEventListener('submit', function(e) {
        const btn = this.querySelector('button[type="submit"]');
        if (btn && !btn.disabled) {
            btn.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span>Sending...';
            btn.disabled = true;
        }
    });
</script>
