package edu.univ.erp.data;

import edu.univ.erp.domain.Section;
import edu.univ.erp.service.MaintenanceService;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

public class InstructorDAO {

    public List<Section> getMySections(int instructorId) {
        List<Section> list = new ArrayList<>();
        String sql = "SELECT * FROM sections WHERE instructor_id = ?";

        try (Connection conn = DBconnection.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, instructorId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Section s = new Section();
                s.setSectionId(rs.getInt("section_id"));
                s.setCourseCode(rs.getString("course_code"));
                s.setDayOfWeek(rs.getString("day_of_week"));
                s.setStartTime(rs.getString("start_time"));
                s.setRoom(rs.getString("room"));
                s.setCapacity(rs.getInt("capacity")); 
                list.add(s);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Map<String, String>> getStudentsInSection(int sectionId) {
        List<Map<String, String>> students = new ArrayList<>();
        String sql = "SELECT e.enrollment_id, u.username, s.roll_no " +
                     "FROM enrollments e " +
                     "JOIN students s ON e.student_id = s.user_id " +
                     "JOIN univ_auth.users_auth u ON s.user_id = u.user_id " +
                     "WHERE e.section_id = ?";

        try (Connection conn = DBconnection.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, sectionId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Map<String, String> row = new HashMap<>();
                row.put("enrollment_id", String.valueOf(rs.getInt("enrollment_id")));
                row.put("name", rs.getString("username"));
                row.put("roll", rs.getString("roll_no"));
                students.add(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return students;
    }

    public boolean addGrade(int enrollmentId, String component, double score) {
        if (MaintenanceService.isMaintenanceEnabled()) return false;

        String sql = "INSERT INTO grades (enrollment_id, component_name, score) VALUES (?, ?, ?)";
        try (Connection conn = DBconnection.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, enrollmentId);
            stmt.setString(2, component);
            stmt.setDouble(3, score);
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public String getStudentGradeDetails(int enrollmentId) {
        StringBuilder sb = new StringBuilder();
        String sql = "SELECT component_name, score FROM grades WHERE enrollment_id = ?";
        try (Connection conn = DBconnection.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, enrollmentId);
            ResultSet rs = stmt.executeQuery();
            
            boolean hasGrades = false;
            while (rs.next()) {
                hasGrades = true;
                sb.append(rs.getString("component_name"))
                  .append(": ")
                  .append(rs.getDouble("score"))
                  .append("\n");
            }
            if (!hasGrades) return "No grades recorded yet.";
        } catch (SQLException e) {
            e.printStackTrace();
            return "Error fetching grades.";
        }
        return sb.toString();
    }

    public String getClassStats(int sectionId) {
        String sql = "SELECT AVG(score) as avg_score, MAX(score) as max_score, MIN(score) as min_score " +
                     "FROM grades e " +
                     "JOIN enrollments en ON e.enrollment_id = en.enrollment_id " +
                     "WHERE en.section_id = ?";
                     
        try (Connection conn = DBconnection.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, sectionId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                double avg = rs.getDouble("avg_score");
                double max = rs.getDouble("max_score");
                double min = rs.getDouble("min_score");
                
                if (avg == 0 && max == 0) return "No grades recorded yet.";
                
                return String.format("Class Statistics:\n\nAverage: %.2f\nHighest: %.2f\nLowest: %.2f", avg, max, min);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "Error calculating stats.";
    }
}