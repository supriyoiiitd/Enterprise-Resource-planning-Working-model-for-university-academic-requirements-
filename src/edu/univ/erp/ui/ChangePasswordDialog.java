package edu.univ.erp.ui;

import edu.univ.erp.data.UserDAO;
import edu.univ.erp.domain.User;
import javax.swing.*;
import java.awt.*;

public class ChangePasswordDialog extends JDialog {

    private JPasswordField newPassField, confirmPassField;
    private User currentUser;

    public ChangePasswordDialog(JFrame parent, User user) {
        super(parent, "Change Password", true);
        this.currentUser = user;
        setSize(350, 200);
        setLocationRelativeTo(parent);
        setLayout(new GridLayout(4, 2, 10, 10));

        add(new JLabel("New Password:"));
        newPassField = new JPasswordField();
        add(newPassField);

        add(new JLabel("Confirm Password:"));
        confirmPassField = new JPasswordField();
        add(confirmPassField);

        JButton saveBtn = new JButton("Update Password");
        saveBtn.addActionListener(e -> save());
        add(saveBtn);

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.addActionListener(e -> dispose());
        add(cancelBtn);
    }

    private void save() {
        String p1 = new String(newPassField.getPassword());
        String p2 = new String(confirmPassField.getPassword());

        if (p1.isEmpty() || p2.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Fields cannot be empty.");
            return;
        }
        if (!p1.equals(p2)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.");
            return;
        }

        UserDAO dao = new UserDAO();
        if (dao.changePassword(currentUser.getId(), p1)) {
            JOptionPane.showMessageDialog(this, "Password Changed Successfully!");
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Error updating password.");
        }
    }
}