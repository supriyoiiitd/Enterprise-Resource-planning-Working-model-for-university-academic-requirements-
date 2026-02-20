package edu.univ.erp.ui;

import edu.univ.erp.data.InstructorDAO;
import edu.univ.erp.domain.Section;
import edu.univ.erp.domain.User;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class InstructorDashboard extends JPanel {
    private MainFrame mainFrame;
    
    // Gradebook Components
    private JComboBox<String> sectionBox;
    private JTable studentTable;
    private DefaultTableModel studentModel;
    private List<Section> mySections; 

    // Timetable Components
    private JTable timetableTable;
    private DefaultTableModel timetableModel;

    public InstructorDashboard(MainFrame frame) {
        this.mainFrame = frame;
        setLayout(new BorderLayout());

        // Header
        JLabel title = new JLabel("INSTRUCTOR DASHBOARD", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        add(title, BorderLayout.NORTH);

        // --- TABS ---
        JTabbedPane tabbedPane = new JTabbedPane();

        // Tab 1: Gradebook
        JPanel gradePanel = createGradebookPanel();
        tabbedPane.addTab("Gradebook & Students", gradePanel);

        // Tab 2: Timetable
        JPanel calendarPanel = createTimetablePanel();
        tabbedPane.addTab("My Weekly Schedule", calendarPanel);

        add(tabbedPane, BorderLayout.CENTER);

        // Footer
        JPanel footer = new JPanel();
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> mainFrame.logout());
        footer.add(logoutBtn);
        add(footer, BorderLayout.SOUTH);

        tabbedPane.addChangeListener(e -> {
            if (tabbedPane.getSelectedIndex() == 0) loadSections();
            else loadTimetable();
        });
    }

    // --- PANEL 1: GRADEBOOK ---
    private JPanel createGradebookPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Select Section to Grade:"));
        sectionBox = new JComboBox<>();
        sectionBox.addActionListener(e -> loadStudents());
        topPanel.add(sectionBox);
        
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> loadSections());
        topPanel.add(refreshBtn);
        panel.add(topPanel, BorderLayout.NORTH);

        String[] cols = {"Enrollment ID", "Student Name", "Roll No"};
        studentModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        studentTable = new JTable(studentModel);
        panel.add(new JScrollPane(studentTable), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel();
        JButton gradeBtn = new JButton("Add Grade");
        gradeBtn.setBackground(new Color(100, 149, 237)); 
        gradeBtn.setForeground(Color.WHITE);
        gradeBtn.addActionListener(e -> openGradingDialog());
        bottomPanel.add(gradeBtn);

        JButton viewBtn = new JButton("View Grades");
        viewBtn.addActionListener(e -> viewStudentGrades());
        bottomPanel.add(viewBtn);

        JButton statsBtn = new JButton("Class Stats");
        statsBtn.addActionListener(e -> showStats());
        bottomPanel.add(statsBtn);

        panel.add(bottomPanel, BorderLayout.SOUTH);
        return panel;
    }

    // --- PANEL 2: TIMETABLE ---
    private JPanel createTimetablePanel() {
        JPanel panel = new JPanel(new BorderLayout());

        String[] days = {"Time", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};
        timetableModel = new DefaultTableModel(days, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };

        timetableTable = new JTable(timetableModel);
        timetableTable.setRowHeight(50);
        timetableTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        timetableTable.setShowGrid(true);
        timetableTable.setGridColor(Color.LIGHT_GRAY);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < timetableTable.getColumnCount(); i++) {
            timetableTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        panel.add(new JScrollPane(timetableTable), BorderLayout.CENTER);
        
        JPanel btnPanel = new JPanel();
        JButton refreshCalBtn = new JButton("Refresh Calendar");
        refreshCalBtn.addActionListener(e -> loadTimetable());
        btnPanel.add(refreshCalBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }

    // --- LOGIC ---

    private void loadTimetable() {
        User user = mainFrame.getSession();
        if (user == null) return;

        timetableModel.setRowCount(0);
        String[] timeSlots = { "08:00", "09:00", "10:00", "11:00", "12:00", "13:00", "14:00", "15:00", "16:00", "17:00" };

        String[][] data = new String[timeSlots.length][6];
        for (int i = 0; i < timeSlots.length; i++) {
            data[i][0] = timeSlots[i];
            for (int j = 1; j < 6; j++) data[i][j] = "";
        }

        InstructorDAO dao = new InstructorDAO();
        List<Section> sections = dao.getMySections(user.getId());

        for (Section s : sections) {
            int colIndex = getDayColumnIndex(s.getDayOfWeek());
            int rowIndex = getTimeRowIndex(s.getStartTime());
            if (colIndex != -1 && rowIndex != -1) {
                String cell = "<html><center><b>" + s.getCourseCode() + "</b><br>" + s.getRoom() + "</center></html>";
                data[rowIndex][colIndex] = cell;
            }
        }

        for (String[] row : data) timetableModel.addRow(row);
    }

    private int getDayColumnIndex(String day) {
        if (day == null) return -1;
        switch (day.toUpperCase()) {
            case "MONDAY": return 1;
            case "TUESDAY": return 2;
            case "WEDNESDAY": return 3;
            case "THURSDAY": return 4;
            case "FRIDAY": return 5;
            default: return -1;
        }
    }

    private int getTimeRowIndex(String time) {
        if (time == null) return -1;
        try {
            int hour = Integer.parseInt(time.split(":")[0]);
            int index = hour - 8;
            if (index >= 0 && index <= 9) return index;
        } catch (Exception e) { return -1; }
        return -1;
    }

    public void loadSections() {
        User user = mainFrame.getSession();
        if (user == null) return;

        sectionBox.removeAllItems();
        InstructorDAO dao = new InstructorDAO();
        mySections = dao.getMySections(user.getId());

        for (Section s : mySections) {
            sectionBox.addItem(s.getCourseCode() + " (" + s.getDayOfWeek() + " " + s.getStartTime() + ")");
        }
    }

    private void loadStudents() {
        int index = sectionBox.getSelectedIndex();
        if (index < 0 || mySections == null || mySections.isEmpty()) return;

        int sectionId = mySections.get(index).getSectionId();
        
        studentModel.setRowCount(0); 
        InstructorDAO dao = new InstructorDAO();
        List<Map<String, String>> students = dao.getStudentsInSection(sectionId);

        for (Map<String, String> s : students) {
            studentModel.addRow(new Object[]{
                s.get("enrollment_id"),
                s.get("name"),
                s.get("roll")
            });
        }
    }

    private void openGradingDialog() {
        int row = studentTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a student first!");
            return;
        }

        String enrollIdStr = (String) studentModel.getValueAt(row, 0);
        int enrollId = Integer.parseInt(enrollIdStr);
        String name = (String) studentModel.getValueAt(row, 1);

        String component = JOptionPane.showInputDialog(this, "Enter Component (e.g. Midterm):");
        if (component == null || component.trim().isEmpty()) return;

        String scoreStr = JOptionPane.showInputDialog(this, "Enter Score (0-100) for " + name + ":");
        if (scoreStr == null) return;

        try {
            double score = Double.parseDouble(scoreStr);
            InstructorDAO dao = new InstructorDAO();
            if (dao.addGrade(enrollId, component, score)) {
                JOptionPane.showMessageDialog(this, "Grade Saved!");
            } else {
                JOptionPane.showMessageDialog(this, "Error saving grade.");
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid score number.");
        }
    }

    private void viewStudentGrades() {
        int row = studentTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a student to view grades.");
            return;
        }

        String enrollIdStr = (String) studentModel.getValueAt(row, 0);
        int enrollId = Integer.parseInt(enrollIdStr);
        String name = (String) studentModel.getValueAt(row, 1);

        InstructorDAO dao = new InstructorDAO();
        String grades = dao.getStudentGradeDetails(enrollId);

        JOptionPane.showMessageDialog(this, 
            "Grades for " + name + ":\n\n" + grades, 
            "Student Transcript", 
            JOptionPane.INFORMATION_MESSAGE);
    }

    private void showStats() {
        int index = sectionBox.getSelectedIndex();
        if (index < 0) return;
        int sectionId = mySections.get(index).getSectionId();
        
        InstructorDAO dao = new InstructorDAO();
        String stats = dao.getClassStats(sectionId);
        
        JOptionPane.showMessageDialog(this, stats, "Class Statistics", JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    public void setVisible(boolean aFlag) {
        super.setVisible(aFlag);
        if (aFlag) loadSections();
    }
}