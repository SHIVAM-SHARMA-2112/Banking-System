package model;

import java.time.LocalDateTime;

/**
 * Admin model representing an administrator.
 * Maps to 'admin_info' table.
 */
public class Admin {
    private int id;
    private String username;
    private String email;
    private String resetToken;
    private LocalDateTime resetExpires;

    public Admin() {
    }

    public Admin(int id, String username) {
        this.id = id;
        this.username = username;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getResetToken() {
        return resetToken;
    }

    public void setResetToken(String resetToken) {
        this.resetToken = resetToken;
    }

    public LocalDateTime getResetExpires() {
        return resetExpires;
    }

    public void setResetExpires(LocalDateTime resetExpires) {
        this.resetExpires = resetExpires;
    }
}
