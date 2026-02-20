package edu.univ.erp.ui;

import edu.univ.erp.data.SectionDAO;
import edu.univ.erp.domain.Section;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ManageSectionsPanel extends JDialog {

    private JTable table;
    private DefaultTableModel model;
    private MainFrame mainFrame;

    public ManageSectionsPanel(MainFrame frame) {
        super(frame, "Manage Course Sections", true);
        this.mainFrame = frame;
        setSize(900, 500); // Made wider for the new button
        setLocationRelativeTo(frame);
        setLayout(new BorderLayout());

        // Header
        JLabel title = new JLabel("All Active Sections", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 18));
        title.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        add(title, BorderLayout.NORTH);

        // Table
        String[] cols = {"ID", "Course", "Sec", "Instructor", "Time", "Enrolled", "Capacity"};
        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Buttons
        JPanel btnPanel = new JPanel();
        
        JButton refreshBtn = new JButton("Refresh List");
        refreshBtn.addActionListener(e -> loadData());
        btnPanel.add(refreshBtn);

        JButton addBtn = new JButton("Add New Section");
        addBtn.setBackground(new Color(46, 139, 87));
        addBtn.setForeground(Color.WHITE);
        addBtn.addActionListener(e -> {
            new AddSectionDialog(frame).setVisible(true);
            loadData();
        });
        btnPanel.add(addBtn);

        JButton viewBtn = new JButton("Manage Selected Section");
        viewBtn.setBackground(new Color(70, 130, 180));
        viewBtn.setForeground(Color.WHITE);
        viewBtn.addActionListener(e -> openSectionDetails());
        btnPanel.add(viewBtn);

        // NEW: Remove Button
        JButton removeBtn = new JButton("Remove Section");
        removeBtn.setBackground(Color.RED);
        removeBtn.setForeground(Color.WHITE);
        removeBtn.addActionListener(e -> deleteSelectedSection());
        btnPanel.add(removeBtn);

        add(btnPanel, BorderLayout.SOUTH);
        
        loadData();
    }

    private void loadData() {
        model.setRowCount(0);
        SectionDAO dao = new SectionDAO();
        List<Section> list = dao.getAllSections();
        for (Section s : list) {
            model.addRow(new Object[]{
                s.getSectionId(),
                s.getCourseCode(),
                s.getSectionName(),
                s.getInstructorName() == null ? "[Unassigned]" : s.getInstructorName(),
                s.getDayOfWeek() + " " + s.getStartTime(),
                s.getEnrolled(),
                s.getCapacity()
            });
        }
    }

    private void openSectionDetails() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a section.");
            return;
        }
        
        int sectionId = (Integer) model.getValueAt(row, 0);
        String courseCode = (String) model.getValueAt(row, 1);
        String secName = (String) model.getValueAt(row, 2);
        Object instObj = model.getValueAt(row, 3);
        String instName = (instObj == null) ? "[Unassigned]" : instObj.toString();

        SectionDetailDialog dialog = new SectionDetailDialog(mainFrame, sectionId, courseCode + " - " + secName, instName);
        dialog.setVisible(true);
        loadData();
    }

    // NEW: Delete Logic
    private void deleteSelectedSection() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a section to remove.");
            return;
        }

        int sectionId = (Integer) model.getValueAt(row, 0);
        String courseInfo = model.getValueAt(row, 1) + " - " + model.getValueAt(row, 2);
        int enrolled = (Integer) model.getValueAt(row, 5);

        String warning = "Are you sure you want to delete Section " + courseInfo + "?";
        if (enrolled > 0) {
            warning += "\n\nWARNING: " + enrolled + " students are enrolled!";
            warning += "\nThis will DELETE all enrollments and grades associated with this section.";
            warning += "\nThis action cannot be undone.";
        }

        int confirm = JOptionPane.showConfirmDialog(this, warning, "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            SectionDAO dao = new SectionDAO();
            String result = dao.deleteSection(sectionId);
            
            if ("Success".equals(result)) {
                JOptionPane.showMessageDialog(this, "Section deleted successfully.");
                loadData();
            } else {
                JOptionPane.showMessageDialog(this, result);
            }
        }
    }
}