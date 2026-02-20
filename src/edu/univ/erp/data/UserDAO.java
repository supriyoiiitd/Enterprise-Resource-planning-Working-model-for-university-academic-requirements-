package edu.univ.erp.data;

import edu.univ.erp.domain.User;
import edu.univ.erp.util.PasswordUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    public User authenticate(String user, String pass) {
        // Simple query: get the user by username
        String q = "SELECT * FROM users_auth WHERE username = ?";
        try (Connection c = DBconnection.getAuthConnection();
             PreparedStatement ps = c.prepareStatement(q)) {
            
            ps.setString(1, user);
            try(ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    // Fetch basic info
                    String storedHash = rs.getString("password_hash");
                    String status = rs.getString("status");
                    
                    // Verify password directly. 
                    // No lockout logic, no failed attempt counting.
                    if (PasswordUtil.verifyPassword(pass, storedHash)) {
                        
                        // Update last login time
                        updateLastLogin(rs.getInt("user_id"));

                        return new User(
                            rs.getInt("user_id"), 
                            rs.getString("username"), 
                            rs.getString("role"),
                            storedHash, 
                            status, 
                            rs.getTimestamp("last_login")
                        );
                    }
                }
            }
        } catch (SQLException e) { 
            e.printStackTrace(); 
        }
        return null; // Return null if user not found or password wrong
    }

    // Helper to just update the timestamp, nothing else.
    private void updateLastLogin(int uid) {
        try(Connection c = DBconnection.getAuthConnection();
            PreparedStatement ps = c.prepareStatement("UPDATE users_auth SET last_login=NOW() WHERE user_id=?")) {
            ps.setInt(1, uid);
            ps.executeUpdate();
        } catch(Exception e) {
            e.printStackTrace();
        }
    }

    public boolean changePassword(int uid, String newPass) {
        String h = PasswordUtil.hashPassword(newPass);
        try(Connection c = DBconnection.getAuthConnection();
            PreparedStatement ps = c.prepareStatement("UPDATE users_auth SET password_hash=? WHERE user_id=?")) {
            ps.setString(1, h);
            ps.setInt(2, uid);
            return ps.executeUpdate() > 0;
        } catch(Exception e){ return false; }
    }
    
    public List<User> getAllInstructors() {
        List<User> l = new ArrayList<>();
        try(Connection c = DBconnection.getAuthConnection();
            ResultSet rs = c.createStatement().executeQuery("SELECT * FROM users_auth WHERE role='INSTRUCTOR'")) {
            while(rs.next()) {
                User u = new User();
                u.setId(rs.getInt("user_id"));
                u.setUsername(rs.getString("username"));
                l.add(u);
            }
        } catch(Exception e){}
        return l;
    }
}