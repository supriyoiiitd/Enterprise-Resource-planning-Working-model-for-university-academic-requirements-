package edu.univ.erp.ui;

import edu.univ.erp.service.AdminService;
import javax.swing.*;
import java.awt.*;

public class AddUserDialog extends JDialog {

    private JTextField userField, passField, rollField, progField, deptField;
    private JComboBox<String> roleBox;
    private JSpinner yearSpinner;

    public AddUserDialog(JFrame parent) {
        super(parent, "Add New User", true); // true = Modal (blocks other windows)
        setSize(400, 400);
        setLocationRelativeTo(parent);
        setLayout(new GridLayout(8, 2, 10, 10));

        // Fields
        add(new JLabel("Username:"));
        userField = new JTextField();
        add(userField);

        add(new JLabel("Password:"));
        passField = new JPasswordField();
        add(passField);

        add(new JLabel("Role:"));
        roleBox = new JComboBox<>(new String[]{"STUDENT", "INSTRUCTOR", "ADMIN"});
        add(roleBox);

        // Student Specific
        add(new JLabel("Roll No (Student):"));
        rollField = new JTextField();
        add(rollField);

        add(new JLabel("Program (Student):"));
        progField = new JTextField();
        add(progField);
        
        add(new JLabel("Year (Student):"));
        yearSpinner = new JSpinner(new SpinnerNumberModel(2024, 2000, 2030, 1));
        add(yearSpinner);

        // Instructor Specific
        add(new JLabel("Department (Instructor):"));
        deptField = new JTextField();
        add(deptField);

        // Save Button
        JButton saveBtn = new JButton("Create User");
        saveBtn.addActionListener(e -> saveUser());
        add(saveBtn);
        
        // Cancel Button
        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.addActionListener(e -> dispose());
        add(cancelBtn);
    }

    private void saveUser() {
        String user = userField.getText();
        String pass = passField.getText();
        String role = (String) roleBox.getSelectedItem();
        String roll = rollField.getText();
        String prog = progField.getText();
        int year = (Integer) yearSpinner.getValue();
        String dept = deptField.getText();

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username and Password required!");
            return;
        }

        // Call Service
        AdminService service = new AdminService();
        String result = service.addUser(user, pass, role, roll, prog, year, dept);

        if ("Success".equals(result)) {
            JOptionPane.showMessageDialog(this, "User Created Successfully!");
            dispose(); // Close dialog
        } else {
            JOptionPane.showMessageDialog(this, result);
        }
    }
}