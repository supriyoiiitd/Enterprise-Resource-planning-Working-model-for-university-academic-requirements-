package edu.univ.erp.service;

import edu.univ.erp.data.DBconnection;
import java.sql.*;

public class MaintenanceService {

    public static boolean isMaintenanceEnabled() {
        String q = "SELECT setting_value FROM settings WHERE setting_key = 'maintenance_on'";
        try (Connection c = DBconnection.getErpConnection();
             PreparedStatement ps = c.prepareStatement(q);
             ResultSet rs = ps.executeQuery()) {
            
            if (rs.next()) return "true".equalsIgnoreCase(rs.getString(1));
            
        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }

    public void toggleMaintenance() {
        boolean current = isMaintenanceEnabled();
        String newVal = current ? "false" : "true";
        String q = "UPDATE settings SET setting_value = ? WHERE setting_key = 'maintenance_on'";
        
        try (Connection c = DBconnection.getErpConnection();
             PreparedStatement ps = c.prepareStatement(q)) {
            ps.setString(1, newVal);
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }
}