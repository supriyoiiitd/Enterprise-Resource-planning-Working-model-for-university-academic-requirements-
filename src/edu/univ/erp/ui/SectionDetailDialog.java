package edu.univ.erp.ui;

import edu.univ.erp.data.SectionDAO;
import edu.univ.erp.data.UserDAO;
import edu.univ.erp.domain.User;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class SectionDetailDialog extends JDialog {

    private int sectionId;
    private JLabel instructorLabel;
    private JTable studentTable;
    private DefaultTableModel studentModel;

    public SectionDetailDialog(JFrame parent, int sectionId, String sectionTitle, String currentInstructor) {
        super(parent, "Managing: " + sectionTitle, true);
        this.sectionId = sectionId;
        setSize(600, 500);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        // TOP
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBorder(BorderFactory.createTitledBorder("Instructor Assignment"));
        
        instructorLabel = new JLabel("Instructor: " + currentInstructor + "   ");
        instructorLabel.setFont(new Font("Arial", Font.BOLD, 14));
        topPanel.add(instructorLabel);

        JButton changeInstBtn = new JButton("Reassign / Remove");
        changeInstBtn.addActionListener(e -> changeInstructor());
        topPanel.add(changeInstBtn);

        add(topPanel, BorderLayout.NORTH);

        // CENTER
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBorder(BorderFactory.createTitledBorder("Enrolled Students"));

        String[] cols = {"Student ID", "Name", "Roll No"};
        studentModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        studentTable = new JTable(studentModel);
        centerPanel.add(new JScrollPane(studentTable), BorderLayout.CENTER);

        JButton removeStudentBtn = new JButton("Remove Selected Student");
        removeStudentBtn.setBackground(Color.RED);
        removeStudentBtn.setForeground(Color.WHITE);
        removeStudentBtn.addActionListener(e -> removeStudent());
        centerPanel.add(removeStudentBtn, BorderLayout.SOUTH);

        add(centerPanel, BorderLayout.CENTER);

        loadStudents();
    }

    private void loadStudents() {
        studentModel.setRowCount(0);
        SectionDAO dao = new SectionDAO();
        List<Map<String, String>> list = dao.getEnrolledStudents(sectionId);
        for (Map<String, String> row : list) {
            studentModel.addRow(new Object[]{
                row.get("student_id"),
                row.get("name"),
                row.get("roll")
            });
        }
    }

    private void changeInstructor() {
        UserDAO userDao = new UserDAO();
        List<User> instructors = userDao.getAllInstructors();
        
        String[] options = new String[instructors.size() + 1];
        options[0] = "[Remove Instructor]";
        for (int i = 0; i < instructors.size(); i++) {
            options[i+1] = instructors.get(i).getUsername() + " (ID: " + instructors.get(i).getId() + ")";
        }

        String choice = (String) JOptionPane.showInputDialog(this, 
            "Select New Instructor:", "Reassign", 
            JOptionPane.QUESTION_MESSAGE, null, options, options[0]);

        if (choice != null) {
            int newId = -1;
            if (!choice.equals("[Remove Instructor]")) {
                String idStr = choice.substring(choice.lastIndexOf(":") + 2, choice.lastIndexOf(")"));
                newId = Integer.parseInt(idStr);
            }

            SectionDAO dao = new SectionDAO();
            if (dao.updateInstructor(sectionId, newId)) {
                JOptionPane.showMessageDialog(this, "Instructor Updated!");
                // Update the label instantly
                instructorLabel.setText("Instructor: " + (newId == -1 ? "[Unassigned]" : "Updated (Close to Refresh)"));
            }
        }
    }

    private void removeStudent() {
        int row = studentTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a student to remove.");
            return;
        }
        
        String name = (String) studentModel.getValueAt(row, 1);
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Force remove student '" + name + "' from this section?", "Confirm Removal", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            int studentId = Integer.parseInt((String) studentModel.getValueAt(row, 0));
            SectionDAO dao = new SectionDAO();
            if (dao.removeStudentFromSection(studentId, sectionId)) {
                JOptionPane.showMessageDialog(this, "Student Removed.");
                loadStudents();
            } else {
                JOptionPane.showMessageDialog(this, "Error removing student.");
            }
        }
    }
}