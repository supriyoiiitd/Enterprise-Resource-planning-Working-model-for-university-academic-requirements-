package edu.univ.erp.ui;

import edu.univ.erp.data.CourseDAO;
import edu.univ.erp.domain.Course;
import javax.swing.*;
import java.awt.*;

public class AddCourseDialog extends JDialog {

    private JTextField codeField, titleField;
    private JSpinner creditSpinner;

    public AddCourseDialog(JFrame parent) {
        super(parent, "Add New Course", true);
        setSize(350, 250);
        setLocationRelativeTo(parent);
        setLayout(new GridLayout(4, 2, 10, 10));

        add(new JLabel("Course Code (e.g., CS101):"));
        codeField = new JTextField();
        add(codeField);

        add(new JLabel("Course Title:"));
        titleField = new JTextField();
        add(titleField);

        add(new JLabel("Credits:"));
        creditSpinner = new JSpinner(new SpinnerNumberModel(4, 1, 10, 1));
        add(creditSpinner);

        JButton saveBtn = new JButton("Save Course");
        saveBtn.addActionListener(e -> saveCourse());
        add(saveBtn);

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.addActionListener(e -> dispose());
        add(cancelBtn);
    }

    private void saveCourse() {
        String code = codeField.getText().trim();
        String title = titleField.getText().trim();
        int credits = (Integer) creditSpinner.getValue();

        if (code.isEmpty() || title.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields");
            return;
        }

        // Save to DB
        CourseDAO dao = new CourseDAO();
        boolean success = dao.save(new Course(code, title, credits));

        if (success) {
            JOptionPane.showMessageDialog(this, "Course Added Successfully!");
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Error: Course Code might already exist.");
        }
    }
}