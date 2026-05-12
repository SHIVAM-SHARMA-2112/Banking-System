<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/includes/header.jsp" %>
<%@ include file="/WEB-INF/jsp/common/alert.jsp" %>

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
        border-top: 5px solid #667eea;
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
        background: linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%);
        color: #667eea;
        border: 3px solid rgba(102, 126, 234, 0.2);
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
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        color: white;
        border: none;
        box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
        transition: all 0.3s ease;
    }

    .btn-submit:hover {
        transform: translateY(-3px);
        box-shadow: 0 8px 25px rgba(102, 126, 234, 0.4);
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

    .steps-guide {
        background: rgba(100, 255, 218, 0.05);
        border-radius: var(--radius-md);
        padding: 1.5rem;
        margin-top: 1.5rem;
    }

    .step-item {
        display: flex;
        align-items: flex-start;
        margin-bottom: 1rem;
    }

    .step-number {
        width: 30px;
        height: 30px;
        border-radius: 50%;
        background: var(--gradient-accent);
        color: var(--primary-dark);
        display: flex;
        align-items: center;
        justify-content: center;
        font-weight: 700;
        font-size: 0.9rem;
        margin-right: 12px;
        flex-shrink: 0;
    }

    .step-text {
        color: #666;
    }

    @keyframes fadeIn {
        from { opacity: 0; transform: translateY(20px); }
        to { opacity: 1; transform: translateY(0); }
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
                    <i class="bi bi-key-fill"></i>
                </div>
                <h2 class="reset-title">Password Reset</h2>
                <p class="reset-subtitle">
                    Enter your account number or email to receive a reset token
                </p>

                <form action="${pageContext.request.contextPath}/reset/request" method="POST">
                    <div class="mb-4">
                        <label for="identifier" class="form-label">
                            <i class="bi bi-person-circle me-2"></i>Account Number or Email
                        </label>
                        <div class="input-icon-group">
                            <i class="bi bi-search input-icon"></i>
                            <input type="text" class="form-control" id="identifier" name="identifier"
                                   required autofocus placeholder="Enter account number or email">
                        </div>
                    </div>

                    <div class="d-flex gap-3 mt-4">
                        <button type="submit" class="btn btn-submit flex-fill">
                            <i class="bi bi-send me-2"></i>Send Reset Token
                        </button>
                        <a href="${pageContext.request.contextPath}/index.html" class="btn btn-back">
                            <i class="bi bi-x-circle me-2"></i>Cancel
                        </a>
                    </div>
                </form>

                <div class="steps-guide">
                    <h6 class="mb-3"><i class="bi bi-info-circle me-2"></i>How It Works:</h6>
                    <div class="step-item">
                        <div class="step-number">1</div>
                        <div class="step-text">Enter your account number or email</div>
                    </div>
                    <div class="step-item">
                        <div class="step-number">2</div>
                        <div class="step-text">We'll send a reset token to your registered email</div>
                    </div>
                    <div class="step-item">
                        <div class="step-number">3</div>
                        <div class="step-text">Use the token to set a new password</div>
                    </div>
                </div>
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
