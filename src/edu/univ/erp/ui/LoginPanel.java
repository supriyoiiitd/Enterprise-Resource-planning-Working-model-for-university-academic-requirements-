package edu.univ.erp.ui;

import edu.univ.erp.data.UserDAO;
import edu.univ.erp.domain.User;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LoginPanel extends JPanel {

    private MainFrame mainFrame;
    private JTextField userField;
    private JPasswordField passField;
    private JComboBox<String> roleBox;
    private JLabel messageLabel;

    public LoginPanel(MainFrame frame) {
        this.mainFrame = frame;
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Role Selection
        gbc.gridx = 0; gbc.gridy = 0;
        add(new JLabel("Select Role:"), gbc);
        gbc.gridx = 1;
        roleBox = new JComboBox<>(new String[]{"STUDENT", "INSTRUCTOR", "ADMIN"});
        add(roleBox, gbc);

        // Username
        gbc.gridx = 0; gbc.gridy = 1;
        add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        userField = new JTextField(15);
        add(userField, gbc);

        // Password
        gbc.gridx = 0; gbc.gridy = 2;
        add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        passField = new JPasswordField(15);
        add(passField, gbc);

        // Login Button
        gbc.gridx = 1; gbc.gridy = 3;
        JButton loginBtn = new JButton("Login");
        loginBtn.setBackground(new Color(70, 130, 180));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.addActionListener(e -> doLogin());
        add(loginBtn, gbc);

        // Message Label
        gbc.gridx = 1; gbc.gridy = 4;
        messageLabel = new JLabel(" ");
        add(messageLabel, gbc);
    }

    private void doLogin() {
        String user = userField.getText();
        String pass = new String(passField.getPassword());
        String selectedRole = (String) roleBox.getSelectedItem();

        UserDAO dao = new UserDAO();
        try {
            User result = dao.authenticate(user, pass);

            if (result == null) {
                messageLabel.setForeground(Color.RED);
                messageLabel.setText("Invalid Credentials");
            } else {
                // Check if role matches
                String actualRole = result.getRole();
                if (actualRole.equalsIgnoreCase(selectedRole)) {
                    proceedToDashboard(result);
                } else {
                    int choice = JOptionPane.showConfirmDialog(this,
                        "Credentials belong to " + actualRole + ".\nLogin as " + actualRole + "?",
                        "Role Mismatch", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                    
                    if (choice == JOptionPane.YES_OPTION) proceedToDashboard(result);
                }
            }
        } catch (RuntimeException ex) {
            // Lockout Handler
            messageLabel.setForeground(Color.RED);
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Access Denied", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void proceedToDashboard(User user) {
        messageLabel.setForeground(new Color(0, 128, 0));
        messageLabel.setText("Success! Redirecting...");
        mainFrame.setSession(user);
        
        String role = user.getRole();
        if ("ADMIN".equalsIgnoreCase(role)) mainFrame.showCard("ADMIN");
        else if ("STUDENT".equalsIgnoreCase(role)) mainFrame.showCard("STUDENT");
        else if ("INSTRUCTOR".equalsIgnoreCase(role)) mainFrame.showCard("INSTRUCTOR");
    }
}