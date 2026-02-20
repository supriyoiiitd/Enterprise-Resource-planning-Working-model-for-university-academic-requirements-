package edu.univ.erp.ui;

import edu.univ.erp.service.MaintenanceService;
import javax.swing.*;
import java.awt.*;

public class AdminDashboard extends JPanel {
    private MainFrame mainFrame;

    public AdminDashboard(MainFrame frame) {
        this.mainFrame = frame;
        setLayout(new BorderLayout());

        // Header
        JLabel title = new JLabel("ADMIN DASHBOARD", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        add(title, BorderLayout.NORTH);

        // Menu
        JPanel menuPanel = new JPanel(new GridLayout(5, 1, 10, 10));
        menuPanel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));

        // 1. Users
        JButton manageUsersBtn = new JButton("1. Manage Users (Add Student/Instructor)");
        manageUsersBtn.addActionListener(e -> new AddUserDialog(mainFrame).setVisible(true));
        menuPanel.add(manageUsersBtn);

        // 2. Courses
        JButton manageCoursesBtn = new JButton("2. Add New Course");
        manageCoursesBtn.addActionListener(e -> new AddCourseDialog(mainFrame).setVisible(true));
        menuPanel.add(manageCoursesBtn);

        // 3. Sections (Updated)
        JButton manageSectionsBtn = new JButton("3. Manage Sections (View/Add/Edit)");
        manageSectionsBtn.setFont(new Font("Arial", Font.BOLD, 14));
        manageSectionsBtn.addActionListener(e -> {
            new ManageSectionsPanel(mainFrame).setVisible(true);
        });
        menuPanel.add(manageSectionsBtn);

        // 4. Maintenance
        JButton maintenanceBtn = new JButton("4. Toggle Maintenance Mode");
        maintenanceBtn.addActionListener(e -> {
            MaintenanceService service = new MaintenanceService();
            service.toggleMaintenance();
            mainFrame.refreshMaintenanceStatus();
            boolean nowOn = MaintenanceService.isMaintenanceEnabled();
            String status = nowOn ? "ON (Read-Only)" : "OFF (Normal)";
            JOptionPane.showMessageDialog(this, "Maintenance Mode is now: " + status);
        });
        menuPanel.add(maintenanceBtn);
        
        add(menuPanel, BorderLayout.CENTER);

        // Footer
        JPanel footerPanel = new JPanel();
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> mainFrame.logout());
        footerPanel.add(logoutBtn);
        add(footerPanel, BorderLayout.SOUTH);
    }
}