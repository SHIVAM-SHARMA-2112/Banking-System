<footer class="footer-section mt-5 py-4">
    <div class="container">
        <div class="row align-items-center">
            <div class="col-md-6 text-center text-md-start mb-3 mb-md-0">
                <div class="d-flex align-items-center justify-content-center justify-content-md-start">
                    <svg width="30" height="30" viewBox="0 0 40 40" fill="none" xmlns="http://www.w3.org/2000/svg" class="me-2">
                        <rect width="40" height="40" rx="8" fill="url(#footerBrandGradient)"/>
                        <path d="M20 8L28 14V26L20 32L12 26V14L20 8Z" stroke="#0a192f" stroke-width="2" fill="none"/>
                        <defs>
                            <linearGradient id="footerBrandGradient" x1="0" y1="0" x2="40" y2="40">
                                <stop offset="0%" stop-color="#64ffda"/>
                                <stop offset="100%" stop-color="#667eea"/>
                            </linearGradient>
                        </defs>
                    </svg>
                    <strong class="text-white">SecureBank</strong>
                </div>
                <p class="small text-muted mt-2 mb-0">
                    &copy; 2025 SecureBank. Your trusted partner in modern banking.
                </p>
            </div>
            <div class="col-md-6">
                <div class="d-flex justify-content-center justify-content-md-end gap-4">
                    <a href="#" class="text-secondary text-decoration-none small">
                        <i class="bi bi-shield-lock me-1"></i> Security
                    </a>
                    <a href="#" class="text-secondary text-decoration-none small">
                        <i class="bi bi-file-text me-1"></i> Terms
                    </a>
                    <a href="#" class="text-secondary text-decoration-none small">
                        <i class="bi bi-envelope me-1"></i> Contact
                    </a>
                </div>
            </div>
        </div>
        <hr class="my-3" style="border-color: rgba(255,255,255,0.1);">
        <div class="text-center">
            <small class="text-muted">
                <i class="bi bi-ssl me-1"></i>
                Encrypted Connection | Powered by Enterprise-Grade Security
            </small>
        </div>
    </div>
</footer>

<style>
    .footer-section {
        background: linear-gradient(135deg, #0a192f 0%, #172a45 100%);
        border-top: 1px solid rgba(100, 255, 218, 0.2);
        margin-top: 3rem;
    }

    .footer-section a {
        transition: color 0.2s ease;
    }

    .footer-section a:hover {
        color: #64ffda !important;
    }

    @media (max-width: 768px) {
        .footer-section .d-flex.gap-4 {
            flex-direction: column;
            gap: 1rem !important;
        }
    }
</style>
