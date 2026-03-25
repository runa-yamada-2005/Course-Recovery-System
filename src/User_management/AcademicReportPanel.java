package User_management;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.*;
import java.util.*;
import java.util.List;
/**
 *
 * @author Runa Yamada
 */
public class AcademicReportPanel extends JPanel {

    // --- Internal data structure
    private static class StudentInfo {
        String id;
        String firstName;
        String lastName;
        String majorId;

        StudentInfo(String id, String firstName, String lastName, String majorId) {
            this.id = id;
            this.firstName = firstName;
            this.lastName = lastName;
            this.majorId = majorId;
        }

        String getFullName() {
            return firstName + " " + lastName;
        }
    }

    private static class CourseInfo {
        String id;
        String title;
        int credit;

        CourseInfo(String id, String title, int credit) {
            this.id = id;
            this.title = title;
            this.credit = credit;
        }
    }

    // --- UI components
    private JComboBox<String> cmbStudentId;
    private JButton btnLoad;
    private JButton btnPdf;

    private JTable tblCourses;
    private DefaultTableModel tableModel;

    private JLabel lblStudentName;
    private JLabel lblProgram;
    private JLabel lblCgpa;

    // --- Data containers
    private Map<String, StudentInfo> students = new HashMap<>();
    private Map<String, String> majors = new HashMap<>();
    private Map<String, CourseInfo> courses = new HashMap<>();
    private Map<String, Double> gradePoints = new HashMap<>();

    private double currentCgpa = 0.0;

    public AcademicReportPanel() {
        setOpaque(false);
        setLayout(new BorderLayout(20, 20));
        initGradePointMap();
        loadStudents();
        loadMajors();
        loadCourses();
        buildUI();
    }

    // --- Grade-to-point mapping
    private void initGradePointMap() {
        gradePoints.put("A+", 4.00);
        gradePoints.put("A", 3.70);
        gradePoints.put("B+", 3.30);
        gradePoints.put("B", 3.00);
        gradePoints.put("C+", 2.70);
        gradePoints.put("C", 2.30);
        gradePoints.put("C-", 2.00);
        gradePoints.put("D", 1.70);
        gradePoints.put("F+", 1.30);
        gradePoints.put("F", 1.00);
        gradePoints.put("F-", 0.00);
    }

    // --- Load students.csv
    private void loadStudents() {
        students.clear();
        try (BufferedReader br = new BufferedReader(new FileReader("students.csv"))) {
            String line = br.readLine(); // skip header
            while ((line = br.readLine()) != null) {
                String[] p = line.split(",", -1);
                if (p.length < 6) continue;
                String id = p[0].trim();
                String first = p[1].trim();
                String last = p[2].trim();
                String majorId = p[5].trim();
                students.put(id, new StudentInfo(id, first, last, majorId));
            }
        } catch (Exception e) {
            showError("Failed to read students.csv\n" + e.getMessage());
        }
    }

    // --- Load major.csv
    private void loadMajors() {
        majors.clear();
        try (BufferedReader br = new BufferedReader(new FileReader("major.csv"))) {
            String line = br.readLine(); // skip header
            while ((line = br.readLine()) != null) {
                String[] p = line.split(",", -1);
                if (p.length < 2) continue;
                String id = p[0].trim();
                String name = p[1].trim();
                majors.put(id, name);
            }
        } catch (Exception e) {
            showError("Failed to read major.csv\n" + e.getMessage());
        }
    }

    // --- Load courses.csv
    private void loadCourses() {
        courses.clear();
        try (BufferedReader br = new BufferedReader(new FileReader("courses.csv"))) {
            String line = br.readLine(); // skip header
            while ((line = br.readLine()) != null) {
                String[] p = line.split(",", -1);
                if (p.length < 3) continue;
                String id = p[0].trim();
                String title = p[1].trim();
                int credit;
                try {
                    credit = Integer.parseInt(p[2].trim());
                } catch (NumberFormatException ex) {
                    credit = 0;
                }
                courses.put(id, new CourseInfo(id, title, credit));
            }
        } catch (Exception e) {
            showError("Failed to read courses.csv\n" + e.getMessage());
        }
    }

    // --- Build main UI layout
    private void buildUI() {
        // --- Top section: title + controls
        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BorderLayout());

        JLabel title = new JLabel("Academic Performance Reporting");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        top.add(title, BorderLayout.NORTH);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        controls.setOpaque(false);

        JLabel lblId = new JLabel("Student ID:");
        lblId.setForeground(Color.WHITE);
        lblId.setFont(new Font("Segoe UI", Font.BOLD, 14));

        cmbStudentId = new JComboBox<>();
        for (String id : new TreeSet<>(students.keySet())) {
            cmbStudentId.addItem(id);
        }
        cmbStudentId.setPreferredSize(new Dimension(90, 28));

        btnLoad = new JButton("Load Report");
        styleTopButton(btnLoad);
        btnLoad.addActionListener(this::onLoadReport);

        controls.add(lblId);
        controls.add(cmbStudentId);
        controls.add(btnLoad);

        top.add(controls, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        // --- Center: table
        String[] cols = {"Course ID", "Course Title", "Credit", "Grade", "Point"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        tblCourses = new JTable(tableModel);
        styleTable(tblCourses);

        JScrollPane scroll = new JScrollPane(tblCourses);
        scroll.getViewport().setBackground(new Color(10, 30, 70));
        add(scroll, BorderLayout.CENTER);

        // --- Bottom: student info + PDF button
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        JPanel infoPanel = new JPanel();
        infoPanel.setOpaque(false);
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));

        lblStudentName = new JLabel("Student Name: ");
        lblProgram = new JLabel("Program: ");
        lblCgpa = new JLabel("CGPA: ");

        lblStudentName.setForeground(Color.WHITE);
        lblProgram.setForeground(Color.WHITE);
        lblCgpa.setForeground(new Color(255, 215, 0));

        lblStudentName.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblProgram.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblCgpa.setFont(new Font("Segoe UI", Font.BOLD, 16));

        infoPanel.add(lblStudentName);
        infoPanel.add(lblProgram);
        infoPanel.add(Box.createVerticalStrut(5));
        infoPanel.add(lblCgpa);

        bottom.add(infoPanel, BorderLayout.WEST);

        btnPdf = new JButton("Generate PDF Report");
        styleTopButton(btnPdf);
        btnPdf.setPreferredSize(new Dimension(170, 40));
        btnPdf.addActionListener(this::onGeneratePdf);

        JPanel pdfPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pdfPanel.setOpaque(false);
        pdfPanel.add(btnPdf);

        bottom.add(pdfPanel, BorderLayout.EAST);

        add(bottom, BorderLayout.SOUTH);
    }

    private void styleTopButton(JButton btn) {
        btn.setFocusPainted(false);
        btn.setBackground(new Color(230, 230, 230));
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
    }

    private void styleTable(JTable table) {
        table.setBackground(new Color(20, 40, 80));
        table.setForeground(Color.WHITE);
        table.setGridColor(new Color(70, 90, 130));
        table.setRowHeight(24);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(10, 25, 60));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
    }

    // --- Load report button logic
    private void onLoadReport(ActionEvent evt) {
        String id = (String) cmbStudentId.getSelectedItem();
        if (id == null || !students.containsKey(id)) {
            showError("Please select a valid Student ID.");
            return;
        }

        StudentInfo stu = students.get(id);

        tableModel.setRowCount(0);
        currentCgpa = 0.0;

        double quality = 0.0;
        int credits = 0;

        try (BufferedReader br = new BufferedReader(new FileReader("grades.csv"))) {
            String line = br.readLine(); // skip header
            while ((line = br.readLine()) != null) {
                String[] p = line.split(",", -1);
                if (p.length < 3) continue;

                if (!p[0].trim().equals(id)) continue;

                String courseId = p[1].trim();
                String grade = p[2].trim();

                CourseInfo c = courses.get(courseId);
                if (c == null) continue;

                double point = gradePoints.getOrDefault(grade, 0.0);

                tableModel.addRow(new Object[]{
                        courseId,
                        c.title,
                        c.credit,
                        grade,
                        String.format("%.2f", point)
                });

                quality += point * c.credit;
                credits += c.credit;
            }
        } catch (Exception e) {
            showError("Failed to read grades.csv\n" + e.getMessage());
            return;
        }

        lblStudentName.setText("Student Name: " + stu.getFullName());

        String majorName = majors.getOrDefault(stu.majorId, "Unknown");
        lblProgram.setText("Program: Bachelor of " + majorName);

        currentCgpa = (credits > 0) ? (quality / credits) : 0.0;

        lblCgpa.setText(String.format("CGPA: %.2f", currentCgpa));
    }

    // --- Generate PDF
    private void onGeneratePdf(ActionEvent evt) {
        String id = (String) cmbStudentId.getSelectedItem();
        if (id == null || !students.containsKey(id)) {
            showError("Please load a student report first.");
            return;
        }
        if (tableModel.getRowCount() == 0) {
            showError("Please click 'Load Report' before generating PDF.");
            return;
        }

        StudentInfo stu = students.get(id);
        String majorName = majors.getOrDefault(stu.majorId, "Unknown");
        String programText = "Bachelor of " + majorName;

        List<ReportPDFWriter.CourseLine> lines = new ArrayList<>();
        for (int r = 0; r < tableModel.getRowCount(); r++) {
            String courseId = tableModel.getValueAt(r, 0).toString();
            String title = tableModel.getValueAt(r, 1).toString();
            int credit = Integer.parseInt(tableModel.getValueAt(r, 2).toString());
            String grade = tableModel.getValueAt(r, 3).toString();
            double point = Double.parseDouble(tableModel.getValueAt(r, 4).toString());
            lines.add(new ReportPDFWriter.CourseLine(courseId, title, credit, grade, point));
        }

        try {
            String path = ReportPDFWriter.writePDF(
                    id,
                    stu.getFullName(),
                    programText,
                    "Semester 1",
                    lines,
                    currentCgpa
            );
            JOptionPane.showMessageDialog(this,
                    "PDF generated:\n" + path,
                    "PDF Created",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            showError("Failed to generate PDF.\n" + e.getMessage());
        }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}