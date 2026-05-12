package util;

/**
 * Alert model representing a bootstrap-style alert message.
 * Used to display success, error, warning, or info messages to users.
 */
public class Alert {
    public enum Type {
        SUCCESS("success", "Success"),
        DANGER("danger", "Error"),
        WARNING("warning", "Warning"),
        INFO("info", "Information");

        private final String cssClass;
        private final String label;

        Type(String cssClass, String label) {
            this.cssClass = cssClass;
            this.label = label;
        }

        public String getCssClass() {
            return cssClass;
        }

        public String getLabel() {
            return label;
        }
    }

    private Type type;
    private String message;
    private boolean dismissible;

    public Alert(Type type, String message) {
        this.type = type;
        this.message = message;
        this.dismissible = true;
    }

    public Alert(Type type, String message, boolean dismissible) {
        this.type = type;
        this.message = message;
        this.dismissible = dismissible;
    }

    // Getters
    public Type getType() {
        return type;
    }

    public String getMessage() {
        return message;
    }

    public boolean isDismissible() {
        return dismissible;
    }

    public void setType(Type type) {
        this.type = type;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setDismissible(boolean dismissible) {
        this.dismissible = dismissible;
    }
}
