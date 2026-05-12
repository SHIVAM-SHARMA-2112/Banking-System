<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

<style>
    /* Loading Spinner Component */
    .loading-overlay {
        position: fixed;
        top: 0;
        left: 0;
        right: 0;
        bottom: 0;
        background: rgba(10, 25, 47, 0.9);
        backdrop-filter: blur(10px);
        display: flex;
        align-items: center;
        justify-content: center;
        z-index: 9999;
        animation: fadeIn 0.3s ease-out;
    }

    .loading-content {
        text-align: center;
        color: white;
    }

    .loading-logo {
        width: 120px;
        height: 120px;
        margin: 0 auto 2rem;
        position: relative;
    }

    .loading-logo svg {
        width: 100%;
        height: 100%;
    }

    .loading-spinner {
        width: 60px;
        height: 60px;
        border: 4px solid rgba(100, 255, 218, 0.2);
        border-top-color: #64ffda;
        border-radius: 50%;
        animation: spin 1s linear infinite;
        margin: 0 auto 1.5rem;
        position: relative;
    }

    .loading-spinner::before {
        content: '';
        position: absolute;
        top: 4px;
        left: 4px;
        right: 4px;
        bottom: 4px;
        border: 3px solid transparent;
        border-top-color: rgba(102, 126, 234, 0.6);
        border-radius: 50%;
        animation: spin 0.7s linear infinite reverse;
    }

    .loading-spinner::after {
        content: '';
        position: absolute;
        top: 10px;
        left: 10px;
        right: 10px;
        bottom: 10px;
        border: 2px solid transparent;
        border-top-color: #f1c40f;
        border-radius: 50%;
        animation: spin 0.4s linear infinite;
    }

    .loading-text {
        font-family: 'Poppins', sans-serif;
        font-size: 1.5rem;
        font-weight: 600;
        margin-bottom: 0.5rem;
        background: var(--gradient-accent);
        -webkit-background-clip: text;
        background-clip: text;
        -webkit-text-fill-color: transparent;
    }

    .loading-dots {
        display: inline-flex;
        gap: 8px;
        margin-top: 1rem;
    }

    .loading-dots span {
        width: 8px;
        height: 8px;
        background: #64ffda;
        border-radius: 50%;
        animation: bounce-dots 1.4s ease-in-out infinite both;
    }

    .loading-dots span:nth-child(1) { animation-delay: -0.32s; }
    .loading-dots span:nth-child(2) { animation-delay: -0.16s; }

    .loading-progress {
        width: 200px;
        height: 4px;
        background: rgba(255,255,255,0.1);
        border-radius: 2px;
        margin: 1.5rem auto 0;
        overflow: hidden;
    }

    .loading-progress-bar {
        height: 100%;
        background: var(--gradient-accent);
        border-radius: 2px;
        animation: loading-progress 2s ease-in-out infinite;
    }

    /* Inline Loading */
    .loading-inline {
        display: inline-flex;
        align-items: center;
        gap: 8px;
        padding: 8px 16px;
        background: rgba(100, 255, 218, 0.1);
        border-radius: var(--radius-sm);
        color: #64ffda;
        font-weight: 600;
    }

    .loading-inline .spinner {
        width: 16px;
        height: 16px;
        border: 2px solid rgba(100, 255, 218, 0.3);
        border-top-color: #64ffda;
        border-radius: 50%;
        animation: spin 0.8s linear infinite;
    }

    /* Button Loading State */
    .btn.loading {
        position: relative;
        pointer-events: none;
        opacity: 0.8;
    }

    .btn.loading::after {
        content: '';
        position: absolute;
        top: 50%;
        left: 50%;
        width: 20px;
        height: 20px;
        border: 2px solid transparent;
        border-top-color: currentColor;
        border-radius: 50%;
        transform: translate(-50%, -50%);
        animation: spin 0.8s linear infinite;
        opacity: 0.8;
    }

    /* Animations */
    @keyframes spin {
        to { transform: rotate(360deg); }
    }

    @keyframes fadeIn {
        from { opacity: 0; }
        to { opacity: 1; }
    }

    @keyframes bounce-dots {
        0%, 80%, 100% { transform: scale(0); opacity: 0.5; }
        40% { transform: scale(1); opacity: 1; }
    }

    @keyframes loading-progress {
        0% { transform: translateX(-100%); }
        100% { transform: translateX(100%); }
    }

    @media (max-width: 768px) {
        .loading-logo {
            width: 80px;
            height: 80px;
        }

        .loading-text {
            font-size: 1.2rem;
        }
    }
</style>

<div id="loadingOverlay" class="loading-overlay" style="display: none;">
    <div class="loading-content">
        <div class="loading-logo">
            <svg viewBox="0 0 120 120" xmlns="http://www.w3.org/2000/svg">
                <!-- Shield -->
                <path d="M60 15L105 35V60C105 90 82.5 105 60 110C37.5 105 15 90 15 60V35L60 15Z"
                      fill="none" stroke="url(#shieldGradient)" stroke-width="3" stroke-dasharray="400" stroke-dashoffset="400">
                    <animate attributeName="stroke-dashoffset" from="400" to="0" dur="2s" fill="freeze"/>
                </path>

                <!-- Checkmark -->
                <path d="M35 60L55 80L85 50" fill="none" stroke="#64ffda" stroke-width="4" stroke-linecap="round"
                      stroke-linejoin="round" stroke-dasharray="100" stroke-dashoffset="100">
                    <animate attributeName="stroke-dashoffset" from="100" to="0" dur="0.8s" begin="0.5s" fill="freeze"/>
                </path>

                <!-- Glowing dots -->
                <circle r="4" fill="#64ffda">
                    <animate attributeName="cy" values="30;90;30" dur="2s" repeatCount="indefinite"/>
                </circle>
                <circle r="4" fill="#667eea">
                    <animate attributeName="cy" values="90;30;90" dur="2s" begin="0.5s" repeatCount="indefinite"/>
                </circle>

                <defs>
                    <linearGradient id="shieldGradient" x1="0%" y1="0%" x2="100%" y2="100%">
                        <stop offset="0%" stop-color="#64ffda"/>
                        <stop offset="100%" stop-color="#667eea"/>
                    </linearGradient>
                </defs>
            </svg>
        </div>

        <div class="loading-text">Processing</div>
        <div class="loading-dots">
            <span></span>
            <span></span>
            <span></span>
        </div>
        <div class="loading-progress">
            <div class="loading-progress-bar"></div>
        </div>
    </div>
</div>

<script>
    function showLoading(message) {
        const overlay = document.getElementById('loadingOverlay');
        if (overlay) {
            if (message) {
                document.querySelector('.loading-text')?.setAttribute('data-text', message);
            }
            overlay.style.display = 'flex';
            document.body.style.overflow = 'hidden';
        }
    }

    function hideLoading() {
        const overlay = document.getElementById('loadingOverlay');
        if (overlay) {
            overlay.style.display = 'none';
            document.body.style.overflow = '';
        }
    }

    // Auto hide after 5 seconds as fallback
    setTimeout(() => hideLoading(), 5000);

    // Show loading on form submission
    document.querySelectorAll('form').forEach(form => {
        form.addEventListener('submit', function() {
            const btn = this.querySelector('button[type="submit"]');
            if (btn && !btn.hasAttribute('data-loading')) {
                btn.setAttribute('data-loading', '');
                btn.classList.add('loading');
                btn.disabled = true;
                showLoading('Processing...');
            }
        });
    });
</script>
