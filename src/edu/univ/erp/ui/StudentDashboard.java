package edu.univ.erp.ui;

import edu.univ.erp.data.StudentDAO;
import edu.univ.erp.domain.Section;
import edu.univ.erp.domain.User;
import edu.univ.erp.util.CSVUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class StudentDashboard extends JPanel {
    private MainFrame mainFrame;
    
    // Tab 1: Catalog
    private JTable catalogTable;
    private DefaultTableModel catalogModel;
    
    // Tab 2: My Registrations (List View for Dropping)
    private JTable myTable;
    private DefaultTableModel myModel;

    // Tab 3: Weekly Calendar (Visual View)
    private JTable timetableTable;
    private DefaultTableModel timetableModel;

    public StudentDashboard(MainFrame frame) {
        this.mainFrame = frame;
        setLayout(new BorderLayout());

        // Header
        JLabel title = new JLabel("STUDENT DASHBOARD", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        add(title, BorderLayout.NORTH);

        // --- TABS ---
        JTabbedPane tabbedPane = new JTabbedPane();

        // Tab 1: Course Catalog
        JPanel catalogPanel = createCatalogPanel();
        tabbedPane.addTab("Course Catalog", catalogPanel);

        // Tab 2: Manage Registrations (List)
        JPanel myPanel = createMyRegistrationsPanel();
        tabbedPane.addTab("Manage Registrations", myPanel);

        // Tab 3: Weekly Calendar (NEW!)
        JPanel calendarPanel = createCalendarPanel();
        tabbedPane.addTab("Weekly Calendar", calendarPanel);

        add(tabbedPane, BorderLayout.CENTER);

        // Footer
        JPanel footer = new JPanel();
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> mainFrame.logout());
        footer.add(logoutBtn);
        add(footer, BorderLayout.SOUTH);
        
        // Refresh data when switching tabs
        tabbedPane.addChangeListener(e -> {
            int idx = tabbedPane.getSelectedIndex();
            if (idx == 0) loadCatalog();
            else if (idx == 1) loadMyRegistrations();
            else if (idx == 2) loadCalendar(); // Load visual grid
        });
    }

    // --- PANEL 1: CATALOG ---
    private JPanel createCatalogPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        String[] columns = {"ID", "Course", "Instructor", "Day", "Time", "Room"};
        catalogModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        catalogTable = new JTable(catalogModel);
        panel.add(new JScrollPane(catalogTable), BorderLayout.CENTER);

        JPanel btns = new JPanel();
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> loadCatalog());
        btns.add(refreshBtn);

        JButton registerBtn = new JButton("Register Selected");
        registerBtn.setBackground(new Color(100, 149, 237));
        registerBtn.setForeground(Color.WHITE);
        registerBtn.addActionListener(e -> doRegister());
        btns.add(registerBtn);

        panel.add(btns, BorderLayout.SOUTH);
        return panel;
    }

    // --- PANEL 2: MANAGE LIST ---
    private JPanel createMyRegistrationsPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        String[] columns = {"ID", "Course", "Instructor", "Day", "Time", "Room"};
        myModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        myTable = new JTable(myModel);
        panel.add(new JScrollPane(myTable), BorderLayout.CENTER);

        JPanel btns = new JPanel();
        
        JButton dropBtn = new JButton("Drop Selected Section");
        dropBtn.setBackground(Color.RED);
        dropBtn.setForeground(Color.WHITE);
        dropBtn.addActionListener(e -> doDrop());
        btns.add(dropBtn);

        JButton exportBtn = new JButton("Download Transcript (CSV)");
        exportBtn.setBackground(new Color(46, 139, 87));
        exportBtn.setForeground(Color.WHITE);
        exportBtn.addActionListener(e -> {
            User user = mainFrame.getSession();
            if (user != null) {
                String result = CSVUtil.exportStudentTranscript(user.getId(), user.getUsername());
                JOptionPane.showMessageDialog(this, result);
            }
        });
        btns.add(exportBtn);

        panel.add(btns, BorderLayout.SOUTH);
        return panel;
    }

    // --- PANEL 3: WEEKLY CALENDAR ---
    private JPanel createCalendarPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        String[] columns = {"Time", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};
        timetableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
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
        JButton refreshBtn = new JButton("Refresh Calendar");
        refreshBtn.addActionListener(e -> loadCalendar());
        btnPanel.add(refreshBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }

    // --- LOGIC ---

    public void loadCatalog() {
        catalogModel.setRowCount(0);
        StudentDAO dao = new StudentDAO();
        List<Section> list = dao.getCatalog();
        for (Section s : list) {
            catalogModel.addRow(new Object[]{
                s.getSectionId(), s.getCourseCode(), s.getInstructorName(),
                s.getDayOfWeek(), s.getStartTime(), s.getRoom()
            });
        }
    }

    public void loadMyRegistrations() {
        myModel.setRowCount(0);
        User user = mainFrame.getSession();
        if (user == null) return;

        StudentDAO dao = new StudentDAO();
        List<Section> list = dao.getMyRegistrations(user.getId());
        for (Section s : list) {
            myModel.addRow(new Object[]{
                s.getSectionId(), s.getCourseCode(), s.getInstructorName(),
                s.getDayOfWeek(), s.getStartTime(), s.getRoom()
            });
        }
    }

    private void loadCalendar() {
        User user = mainFrame.getSession();
        if (user == null) return;

        timetableModel.setRowCount(0);
        String[] timeSlots = { "08:00", "09:00", "10:00", "11:00", "12:00", "13:00", "14:00", "15:00", "16:00", "17:00" };

        String[][] data = new String[timeSlots.length][6];
        for (int i = 0; i < timeSlots.length; i++) {
            data[i][0] = timeSlots[i];
            for (int j = 1; j < 6; j++) data[i][j] = "";
        }

        StudentDAO dao = new StudentDAO();
        List<Section> sections = dao.getMyRegistrations(user.getId());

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

    private void doRegister() {
        int row = catalogTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a section from the catalog.");
            return;
        }
        int sectionId = (Integer) catalogModel.getValueAt(row, 0);
        User user = mainFrame.getSession();
        
        StudentDAO dao = new StudentDAO();
        String result = dao.register(user.getId(), sectionId);
        JOptionPane.showMessageDialog(this, result);
    }

    private void doDrop() {
        int row = myTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a section to drop.");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to drop this section?", "Confirm Drop", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        int sectionId = (Integer) myModel.getValueAt(row, 0);
        User user = mainFrame.getSession();

        StudentDAO dao = new StudentDAO();
        String result = dao.dropSection(user.getId(), sectionId);
        
        JOptionPane.showMessageDialog(this, result);
        if ("Success".equals(result)) loadMyRegistrations();
    }

    @Override
    public void setVisible(boolean aFlag) {
        super.setVisible(aFlag);
        if (aFlag) loadCatalog();
    }
}