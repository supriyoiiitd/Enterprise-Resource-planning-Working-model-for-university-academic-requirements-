package edu.univ.erp.ui;

import edu.univ.erp.data.CourseDAO;
import edu.univ.erp.data.SectionDAO;
import edu.univ.erp.data.UserDAO;
import edu.univ.erp.domain.Course;
import edu.univ.erp.domain.Section;
import edu.univ.erp.domain.User;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class AddSectionDialog extends JDialog {

    private JComboBox<String> courseBox;
    private JComboBox<String> instructorBox; 
    private JComboBox<String> dayBox;
    private JTextField timeField, roomField, secNameField;
    private JSpinner capacitySpinner;
    
    private List<Course> courses;
    private List<User> instructors;

    public AddSectionDialog(JFrame parent) {
        super(parent, "Add New Section", true);
        setSize(400, 450);
        setLocationRelativeTo(parent);
        setLayout(new GridLayout(8, 2, 10, 10));

        // 1. Course
        add(new JLabel("Course:"));
        courseBox = new JComboBox<>();
        loadCourses();
        add(courseBox);

        // 2. Section Name
        add(new JLabel("Section Name (e.g. A, B):"));
        secNameField = new JTextField("A");
        add(secNameField);

        // 3. Instructor
        add(new JLabel("Instructor:"));
        instructorBox = new JComboBox<>();
        loadInstructors();
        add(instructorBox);

        // 4. Schedule
        add(new JLabel("Day:"));
        String[] days = {"MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY"};
        dayBox = new JComboBox<>(days);
        add(dayBox);

        add(new JLabel("Time (HH:MM):"));
        timeField = new JTextField("09:00");
        add(timeField);

        add(new JLabel("Room:"));
        roomField = new JTextField("Room 101");
        add(roomField);

        add(new JLabel("Capacity:"));
        capacitySpinner = new JSpinner(new SpinnerNumberModel(30, 1, 200, 1));
        add(capacitySpinner);

        // Buttons
        JButton saveBtn = new JButton("Create Section");
        saveBtn.addActionListener(e -> saveSection());
        add(saveBtn);

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.addActionListener(e -> dispose());
        add(cancelBtn);
    }

    private void loadCourses() {
        CourseDAO dao = new CourseDAO();
        courses = dao.getAllCourses();
        for (Course c : courses) {
            courseBox.addItem(c.getCode() + " - " + c.getTitle());
        }
    }

    private void loadInstructors() {
        UserDAO dao = new UserDAO();
        instructors = dao.getAllInstructors();
        for (User u : instructors) {
            instructorBox.addItem(u.getUsername() + " (ID: " + u.getId() + ")");
        }
    }

    private void saveSection() {
        if (courses.isEmpty() || instructors.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Need courses and instructors first!");
            return;
        }

        Course selectedCourse = courses.get(courseBox.getSelectedIndex());
        User selectedInst = instructors.get(instructorBox.getSelectedIndex());
        
        String secName = secNameField.getText().trim();
        if(secName.isEmpty()) secName = "A";

        Section s = new Section(
            selectedCourse.getCode(),
            secName,
            selectedInst.getId(),
            (String) dayBox.getSelectedItem(),
            timeField.getText(),
            roomField.getText(),
            (Integer) capacitySpinner.getValue()
        );

        SectionDAO dao = new SectionDAO();
        if (dao.save(s)) {
            JOptionPane.showMessageDialog(this, "Section Created Successfully!");
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Error saving section.");
        }
    }
}