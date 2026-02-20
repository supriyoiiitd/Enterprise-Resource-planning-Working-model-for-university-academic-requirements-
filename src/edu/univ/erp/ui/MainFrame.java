package edu.univ.erp.ui;

import edu.univ.erp.domain.User;
import edu.univ.erp.service.MaintenanceService;
import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private CardLayout cardLayout;
    private JPanel mainPanel;
    private User currentUser;
    private JLabel maintenanceBanner;

    public MainFrame() {
        setTitle("University ERP System");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel rootPanel = new JPanel(new BorderLayout());
        
        maintenanceBanner = new JLabel("⚠ SYSTEM UNDER MAINTENANCE - READ ONLY MODE ⚠", SwingConstants.CENTER);
        maintenanceBanner.setOpaque(true);
        maintenanceBanner.setBackground(Color.RED);
        maintenanceBanner.setForeground(Color.WHITE);
        maintenanceBanner.setVisible(false); 
        rootPanel.add(maintenanceBanner, BorderLayout.NORTH);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        mainPanel.add(new LoginPanel(this), "LOGIN");
        mainPanel.add(new AdminDashboard(this), "ADMIN");
        mainPanel.add(new StudentDashboard(this), "STUDENT");
        mainPanel.add(new InstructorDashboard(this), "INSTRUCTOR");

        rootPanel.add(mainPanel, BorderLayout.CENTER);
        add(rootPanel);
        setVisible(true);
        refreshMaintenanceStatus();
    }

    public void refreshMaintenanceStatus() {
        maintenanceBanner.setVisible(MaintenanceService.isMaintenanceEnabled());
    }

    public void showCard(String cardName) {
        cardLayout.show(mainPanel, cardName);
        refreshMaintenanceStatus();
    }

    public void setSession(User user) { this.currentUser = user; }
    public User getSession() { return currentUser; }
    public void logout() {
        this.currentUser = null;
        showCard("LOGIN");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame());
    }
}