<%@ page import="util.Alert" %>
<%
    Alert alert = (Alert) session.getAttribute("alert");
    if (alert != null) {
        String type = alert.getType().name().toLowerCase();
        String icon = "";
        String title = "";

        if (alert.getType() == Alert.Type.SUCCESS) {
            icon = "bi-check-circle-fill";
            title = "Success!";
        } else if (alert.getType() == Alert.Type.DANGER) {
            icon = "bi-exclamation-triangle-fill";
            title = "Error!";
        } else if (alert.getType() == Alert.Type.WARNING) {
            icon = "bi-exclamation-circle-fill";
            title = "Warning!";
        } else {
            icon = "bi-info-circle-fill";
            title = "Information";
        }
%>
<div class="custom-alert-container animate-slide-in">
    <div class="alert alert-<%= type %> alert-dismissible fade show" role="alert">
        <div class="alert-content">
            <i class="bi <%= icon %> me-2 alert-icon"></i>
            <div class="alert-body">
                <strong><%= title %></strong>
                <p class="mb-0 mt-1"><%= alert.getMessage() %></p>
            </div>
        </div>
        <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close">
            <i class="bi bi-x-lg"></i>
        </button>
    </div>
</div>
<%
        session.removeAttribute("alert");
    }
%>

<style>
    .custom-alert-container {
        padding: 0 2rem;
        margin: 1.5rem 0;
        animation: slideInDown 0.4s ease-out;
    }

    .alert {
        border: none;
        border-radius: var(--radius-md);
        padding: 16px 20px;
        backdrop-filter: blur(10px);
        box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
        position: relative;
        overflow: hidden;
    }

    .alert::before {
        content: '';
        position: absolute;
        top: 0;
        left: 0;
        width: 4px;
        height: 100%;
        background: var(--gradient-accent);
    }

    .alert-success {
        background: linear-gradient(135deg, rgba(0, 184, 148, 0.95) 0%, rgba(0, 206, 201, 0.95) 100%);
        color: white;
    }

    .alert-danger {
        background: linear-gradient(135deg, rgba(214, 48, 49, 0.95) 0%, rgba(225, 112, 85, 0.95) 100%);
        color: white;
    }

    .alert-warning {
        background: linear-gradient(135deg, rgba(253, 203, 110, 0.95) 0%, rgba(243, 156, 18, 0.95) 100%);
        color: #0a192f;
    }

    .alert-info {
        background: linear-gradient(135deg, rgba(9, 132, 227, 0.95) 0%, rgba(116, 185, 255, 0.95) 100%);
        color: white;
    }

    .alert-content {
        display: flex;
        align-items: flex-start;
        gap: 12px;
    }

    .alert-icon {
        font-size: 1.4rem;
        flex-shrink: 0;
        margin-top: 2px;
    }

    .alert-body {
        flex: 1;
    }

    .alert-body strong {
        display: block;
        font-size: 1.05rem;
        margin-bottom: 4px;
    }

    .alert .btn-close {
        background: transparent;
        border: none;
        padding: 0.5rem;
        opacity: 0.7;
        filter: none;
        position: absolute;
        top: 10px;
        right: 15px;
    }

    .alert .btn-close:hover {
        opacity: 1;
    }

    .alert .btn-close i {
        font-size: 1.2rem;
        color: inherit;
    }

    .alert .btn-close:focus {
        box-shadow: none;
    }

    @keyframes slideInDown {
        from {
            opacity: 0;
            transform: translateY(-20px);
        }
        to {
            opacity: 1;
            transform: translateY(0);
        }
    }

    @media (max-width: 768px) {
        .custom-alert-container {
            padding: 0 1rem;
            margin: 1rem 0;
        }

        .alert-content {
            flex-direction: column;
        }

        .alert .btn-close {
            position: relative;
            top: auto;
            right: auto;
            align-self: flex-end;
        }
    }
</style>
