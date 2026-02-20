package edu.univ.erp.data;

import edu.univ.erp.domain.Section;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SectionDAO {

    // 1. Save New Section
    public boolean save(Section section) {
        String sql = "INSERT INTO sections (course_code, section_name, instructor_id, day_of_week, start_time, room, capacity) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DBconnection.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, section.getCourseCode());
            stmt.setString(2, section.getSectionName());
            stmt.setInt(3, section.getInstructorId());
            stmt.setString(4, section.getDayOfWeek());
            stmt.setString(5, section.getStartTime());
            stmt.setString(6, section.getRoom());
            stmt.setInt(7, section.getCapacity());
            
            stmt.executeUpdate();
            return true;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 2. Fetch ALL Sections
    public List<Section> getAllSections() {
        List<Section> list = new ArrayList<>();
        String sql = "SELECT s.*, u.username as instructor_name " +
                     "FROM sections s " +
                     "LEFT JOIN univ_auth.users_auth u ON s.instructor_id = u.user_id " +
                     "ORDER BY s.course_code, s.section_name";

        try (Connection conn = DBconnection.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Section s = new Section();
                s.setSectionId(rs.getInt("section_id"));
                s.setCourseCode(rs.getString("course_code"));
                s.setSectionName(rs.getString("section_name"));
                
                int instId = rs.getInt("instructor_id");
                if (rs.wasNull()) {
                    s.setInstructorId(-1); 
                    s.setInstructorName("[Unassigned]");
                } else {
                    s.setInstructorId(instId);
                    s.setInstructorName(rs.getString("instructor_name"));
                }

                s.setDayOfWeek(rs.getString("day_of_week"));
                s.setStartTime(rs.getString("start_time"));
                s.setRoom(rs.getString("room"));
                s.setCapacity(rs.getInt("capacity"));
                s.setEnrolled(rs.getInt("enrolled_count"));
                list.add(s);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // 3. Update Instructor
    public boolean updateInstructor(int sectionId, int newInstructorId) {
        String sql = "UPDATE sections SET instructor_id = ? WHERE section_id = ?";
        try (Connection conn = DBconnection.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            if (newInstructorId == -1) {
                stmt.setNull(1, Types.INTEGER);
            } else {
                stmt.setInt(1, newInstructorId);
            }
            stmt.setInt(2, sectionId);
            int rows = stmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 4. Get Enrolled Students
    public List<Map<String, String>> getEnrolledStudents(int sectionId) {
        List<Map<String, String>> list = new ArrayList<>();
        String sql = "SELECT e.enrollment_id, e.student_id, u.username, s.roll_no " +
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
                row.put("student_id", String.valueOf(rs.getInt("student_id")));
                row.put("name", rs.getString("username"));
                row.put("roll", rs.getString("roll_no"));
                list.add(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // 5. Force Remove Student
    public boolean removeStudentFromSection(int studentId, int sectionId) {
        Connection conn = null;
        try {
            conn = DBconnection.getErpConnection();
            conn.setAutoCommit(false); 

            int enrollmentId = -1;
            String findSql = "SELECT enrollment_id FROM enrollments WHERE student_id = ? AND section_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(findSql)) {
                stmt.setInt(1, studentId);
                stmt.setInt(2, sectionId);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) enrollmentId = rs.getInt("enrollment_id");
            }

            if (enrollmentId != -1) {
                String delGrades = "DELETE FROM grades WHERE enrollment_id = ?";
                try (PreparedStatement stmt = conn.prepareStatement(delGrades)) {
                    stmt.setInt(1, enrollmentId);
                    stmt.executeUpdate();
                }

                String delEnroll = "DELETE FROM enrollments WHERE enrollment_id = ?";
                try (PreparedStatement stmt = conn.prepareStatement(delEnroll)) {
                    stmt.setInt(1, enrollmentId);
                    stmt.executeUpdate();
                }

                String updateSec = "UPDATE sections SET enrolled_count = enrolled_count - 1 WHERE section_id = ?";
                try (PreparedStatement stmt = conn.prepareStatement(updateSec)) {
                    stmt.setInt(1, sectionId);
                    stmt.executeUpdate();
                }
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            try { if(conn != null) conn.rollback(); } catch(Exception ex) {}
            e.printStackTrace();
            return false;
        } finally {
            try { if(conn != null) conn.close(); } catch(Exception ex) {}
        }
    }

    // 6. NEW: Delete Section (Cascading)
    public String deleteSection(int sectionId) {
        Connection conn = null;
        try {
            conn = DBconnection.getErpConnection();
            conn.setAutoCommit(false); // Transaction

            // A. Check for enrollments first to be safe, but we will force delete
            // B. Delete Grades for all students in this section
            // Syntax: DELETE grades FROM grades JOIN enrollments ... (MySQL specific)
            // Simpler ANSI SQL: Delete grades where enrollment_id IN (select ...)
            String delGrades = "DELETE FROM grades WHERE enrollment_id IN (SELECT enrollment_id FROM enrollments WHERE section_id = ?)";
            try (PreparedStatement stmt = conn.prepareStatement(delGrades)) {
                stmt.setInt(1, sectionId);
                stmt.executeUpdate();
            }

            // C. Delete Enrollments
            String delEnroll = "DELETE FROM enrollments WHERE section_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(delEnroll)) {
                stmt.setInt(1, sectionId);
                stmt.executeUpdate();
            }

            // D. Delete the Section itself
            String delSec = "DELETE FROM sections WHERE section_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(delSec)) {
                stmt.setInt(1, sectionId);
                int rows = stmt.executeUpdate();
                if (rows == 0) return "Error: Section not found.";
            }

            conn.commit();
            return "Success";

        } catch (SQLException e) {
            try { if(conn != null) conn.rollback(); } catch(Exception ex) {}
            e.printStackTrace();
            return "Error: " + e.getMessage();
        } finally {
            try { if(conn != null) conn.close(); } catch(Exception ex) {}
        }
    }
}