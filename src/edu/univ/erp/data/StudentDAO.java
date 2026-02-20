package edu.univ.erp.data;

import edu.univ.erp.domain.Section;
import edu.univ.erp.service.MaintenanceService;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    // 1. Fetch Catalog (All Sections)
    public List<Section> getCatalog() {
        List<Section> list = new ArrayList<>();
        String sql = "SELECT s.section_id, s.course_code, u.username as instructor_name, " + 
                     "s.day_of_week, s.start_time, s.room, s.capacity, s.enrolled_count " +
                     "FROM sections s " +
                     "LEFT JOIN univ_auth.users_auth u ON s.instructor_id = u.user_id " +
                     "ORDER BY s.course_code";

        try (Connection conn = DBconnection.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                list.add(mapRowToSection(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // 2. Fetch "My Registrations" (Timetable)
    // FIXED: Correct try-with-resources usage
    public List<Section> getMyRegistrations(int studentId) {
        List<Section> list = new ArrayList<>();
        String sql = "SELECT s.section_id, s.course_code, u.username as instructor_name, " + 
                     "s.day_of_week, s.start_time, s.room, s.capacity, s.enrolled_count " +
                     "FROM enrollments e " +
                     "JOIN sections s ON e.section_id = s.section_id " +
                     "LEFT JOIN univ_auth.users_auth u ON s.instructor_id = u.user_id " +
                     "WHERE e.student_id = ? " +
                     "ORDER BY s.day_of_week, s.start_time";

        try (Connection conn = DBconnection.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToSection(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private Section mapRowToSection(ResultSet rs) throws SQLException {
        Section s = new Section();
        s.setSectionId(rs.getInt("section_id"));
        s.setCourseCode(rs.getString("course_code"));
        s.setInstructorName(rs.getString("instructor_name"));
        s.setDayOfWeek(rs.getString("day_of_week"));
        s.setStartTime(rs.getString("start_time"));
        s.setRoom(rs.getString("room"));
        s.setCapacity(rs.getInt("capacity"));
        return s;
    }

    // 3. Register (With Maintenance Block)
    public String register(int studentId, int sectionId) {
        if (MaintenanceService.isMaintenanceEnabled()) {
            return "Error: System is in Maintenance Mode. Registration disabled.";
        }

        Connection conn = null;
        try {
            conn = DBconnection.getErpConnection();
            conn.setAutoCommit(false); 

            // Check duplicate
            String checkSql = "SELECT * FROM enrollments WHERE student_id = ? AND section_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(checkSql)) {
                stmt.setInt(1, studentId);
                stmt.setInt(2, sectionId);
                if (stmt.executeQuery().next()) return "You are already registered for this section!";
            }

            // Check Capacity
            String capSql = "SELECT capacity, enrolled_count FROM sections WHERE section_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(capSql)) {
                stmt.setInt(1, sectionId);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    if (rs.getInt("enrolled_count") >= rs.getInt("capacity")) return "Section is FULL.";
                }
            }

            // Insert Enrollment
            String enrollSql = "INSERT INTO enrollments (student_id, section_id, status) VALUES (?, ?, 'ENROLLED')";
            try (PreparedStatement stmt = conn.prepareStatement(enrollSql)) {
                stmt.setInt(1, studentId);
                stmt.setInt(2, sectionId);
                stmt.executeUpdate();
            }

            // Update Count
            String updateSql = "UPDATE sections SET enrolled_count = enrolled_count + 1 WHERE section_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(updateSql)) {
                stmt.setInt(1, sectionId);
                stmt.executeUpdate();
            }

            conn.commit();
            return "Success";

        } catch (Exception e) {
            try { if (conn != null) conn.rollback(); } catch (Exception ex) {}
            e.printStackTrace();
            return "Error: " + e.getMessage();
        } finally {
            try { if (conn != null) conn.close(); } catch (Exception e) {}
        }
    }

    // 4. Drop Section (With Maintenance Block)
    public String dropSection(int studentId, int sectionId) {
        if (MaintenanceService.isMaintenanceEnabled()) {
            return "Error: System is in Maintenance Mode. Dropping disabled.";
        }

        Connection conn = null;
        try {
            conn = DBconnection.getErpConnection();
            conn.setAutoCommit(false);

            // Delete Enrollment
            String deleteSql = "DELETE FROM enrollments WHERE student_id = ? AND section_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(deleteSql)) {
                stmt.setInt(1, studentId);
                stmt.setInt(2, sectionId);
                int rows = stmt.executeUpdate();
                if (rows == 0) return "Error: You are not enrolled in this section.";
            }

            // Decrease Count
            String updateSql = "UPDATE sections SET enrolled_count = enrolled_count - 1 WHERE section_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(updateSql)) {
                stmt.setInt(1, sectionId);
                stmt.executeUpdate();
            }

            conn.commit();
            return "Success";

        } catch (Exception e) {
            try { if (conn != null) conn.rollback(); } catch (Exception ex) {}
            e.printStackTrace();
            return "Error: " + e.getMessage();
        } finally {
            try { if (conn != null) conn.close(); } catch (Exception e) {}
        }
    }
}