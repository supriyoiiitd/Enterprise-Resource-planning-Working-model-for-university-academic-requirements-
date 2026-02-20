package edu.univ.erp.service;

import edu.univ.erp.data.DBconnection;
import edu.univ.erp.util.PasswordUtil;
import java.sql.*;

public class AdminService {

    /**
     * Creates a new user in the system.
     * Returns "Success" if it worked, or an error message string if it failed.
     */
    public String addUser(String username, String rawPassword, String role, 
                          String rollNo, String program, int year, // Student specific
                          String department) {                     // Instructor specific
        
        Connection authConn = null;
        Connection erpConn = null;
        PreparedStatement authStmt = null;
        PreparedStatement erpStmt = null;

        try {
            // 1. Connect to BOTH databases
            authConn = DBconnection.getAuthConnection();
            erpConn = DBconnection.getErpConnection();

            // 2. Start Transaction (Turn off Auto-Commit)
            // This ensures we don't save half a user if something crashes.
            authConn.setAutoCommit(false);
            erpConn.setAutoCommit(false);

            // 3. Insert into AUTH Database
            // Check if ID is available (simplification: use max+1 or random, 
            // but for this project let's assume the DB auto-increments or we pick a random int)
            int newUserId = (int) (System.currentTimeMillis() % 100000); 
            
            String authSql = "INSERT INTO users_auth (user_id, username, role, password_hash, status) VALUES (?, ?, ?, ?, 'ACTIVE')";
            authStmt = authConn.prepareStatement(authSql);
            authStmt.setInt(1, newUserId);
            authStmt.setString(2, username);
            authStmt.setString(3, role.toUpperCase());
            authStmt.setString(4, PasswordUtil.hashPassword(rawPassword)); // Hash it!
            authStmt.executeUpdate();

            // 4. Insert into ERP Database (Based on Role)
            if ("STUDENT".equalsIgnoreCase(role)) {
                String studentSql = "INSERT INTO students (user_id, roll_no, program, year) VALUES (?, ?, ?, ?)";
                erpStmt = erpConn.prepareStatement(studentSql);
                erpStmt.setInt(1, newUserId);
                erpStmt.setString(2, rollNo);
                erpStmt.setString(3, program);
                erpStmt.setInt(4, year);
                erpStmt.executeUpdate();
                
            } else if ("INSTRUCTOR".equalsIgnoreCase(role)) {
                String instSql = "INSERT INTO instructors (user_id, department) VALUES (?, ?)";
                erpStmt = erpConn.prepareStatement(instSql);
                erpStmt.setInt(1, newUserId);
                erpStmt.setString(2, department);
                erpStmt.executeUpdate();
            }
            // Admins don't need an ERP profile

            // 5. Commit (Save) both
            authConn.commit();
            erpConn.commit();
            return "Success";

        } catch (SQLException e) {
            e.printStackTrace();
            // If error, Undo (Rollback)
            try { if (authConn != null) authConn.rollback(); } catch (SQLException ex) {}
            try { if (erpConn != null) erpConn.rollback(); } catch (SQLException ex) {}
            return "Error: " + e.getMessage();
        } finally {
            // Close everything
            try { if (authStmt != null) authStmt.close(); } catch (Exception e) {}
            try { if (erpStmt != null) erpStmt.close(); } catch (Exception e) {}
            try { if (authConn != null) authConn.close(); } catch (Exception e) {}
            try { if (erpConn != null) erpConn.close(); } catch (Exception e) {}
        }
    }
}