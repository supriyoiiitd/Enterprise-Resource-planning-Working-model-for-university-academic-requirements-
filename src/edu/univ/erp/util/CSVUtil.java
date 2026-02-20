package edu.univ.erp.util;

import edu.univ.erp.data.DBconnection;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class CSVUtil {

    public static String exportStudentTranscript(int studentId, String username) {
        // Save to project root folder
        String fileName = username + "_transcript.csv";
        
        // Query: Course Code, Title, Assessment, Score
        String sql = "SELECT c.course_code, c.title, g.component_name, g.score " +
                     "FROM enrollments e " +
                     "JOIN sections s ON e.section_id = s.section_id " +
                     "JOIN courses c ON s.course_code = c.course_code " +
                     "JOIN grades g ON e.enrollment_id = g.enrollment_id " +
                     "WHERE e.student_id = ? " +
                     "ORDER BY c.course_code";

        try (Connection conn = DBconnection.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             PrintWriter writer = new PrintWriter(new FileWriter(fileName))) {

            stmt.setInt(1, studentId);
            ResultSet rs = stmt.executeQuery();

            // Write Header
            writer.println("Course Code,Course Title,Assessment Component,Score");

            // Write Data Rows
            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                writer.printf("%s,%s,%s,%.2f%n", 
                    rs.getString("course_code"),
                    rs.getString("title"),
                    rs.getString("component_name"),
                    rs.getDouble("score")
                );
            }

            if (hasData) {
                return "Success! Transcript saved to: " + fileName;
            } else {
                return "No grades found to export.";
            }

        } catch (Exception e) {
            e.printStackTrace();
            return "Error exporting CSV: " + e.getMessage();
        }
    }
}