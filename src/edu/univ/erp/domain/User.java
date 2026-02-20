package edu.univ.erp.domain;

import java.sql.Timestamp;

public class User {
    private int id;
    private String username;
    private String role;
    private String passwordHash;
    private String status;
    private Timestamp lastLogin;

    public User() {}

    public User(int id, String user, String role, String hash, String status, Timestamp login) {
        this.id = id;
        this.username = user;
        this.role = role;
        this.passwordHash = hash;
        this.status = status;
        this.lastLogin = login;
    }

    // Getters
    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public String getPasswordHash() { return passwordHash; }
    public String getStatus() { return status; }
    public Timestamp getLastLogin() { return lastLogin; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setUsername(String u) { this.username = u; }
    public void setRole(String r) { this.role = r; }
}