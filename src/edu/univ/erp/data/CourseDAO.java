package edu.univ.erp.data;

import edu.univ.erp.domain.Course;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CourseDAO {

    /**
     * Saves a new course to the database.
     * Requirement: Admin > Create courses [cite: 539]
     */
    public boolean save(Course course) {
        String sql = "INSERT INTO courses (course_code, title, credits) VALUES (?, ?, ?)";
        
        try (Connection conn = DBconnection.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, course.getCode());
            stmt.setString(2, course.getTitle());
            stmt.setInt(3, course.getCredits());
            
            stmt.executeUpdate();
            return true;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    public boolean update(Course course) {
        String sql = "UPDATE courses SET title = ?, credits = ? WHERE course_code = ?";
        
        try (Connection conn = DBconnection.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, course.getTitle());
            stmt.setInt(2, course.getCredits());
            stmt.setString(3, course.getCode()); // Identifier
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Deletes a course by its code.
     */
    public boolean delete(String courseCode) {
        String sql = "DELETE FROM courses WHERE course_code = ?";
        
        try (Connection conn = DBconnection.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, courseCode);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error: Cannot delete course. It might be assigned to sections.");
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Retrieves a single course by its code.
     * Useful for validation before creating sections.
     */
    public Course getCourseByCode(String code) {
        String sql = "SELECT * FROM courses WHERE course_code = ?";
        
        try (Connection conn = DBconnection.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, code);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return new Course(
                    rs.getString("course_code"),
                    rs.getString("title"),
                    rs.getInt("credits")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Retrieves all courses sorted by code.
     * Used for dropdowns in AddSectionDialog and Student Catalog.
     */
    public List<Course> getAllCourses() {
        List<Course> list = new ArrayList<>();
        String sql = "SELECT * FROM courses ORDER BY course_code";

        try (Connection conn = DBconnection.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                list.add(new Course(
                    rs.getString("course_code"),
                    rs.getString("title"),
                    rs.getInt("credits")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}