package User_management;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.text.DecimalFormat;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

// IMPORTANT: This file MUST be named StudentEligibilityApp.java
// and now acts as a PANEL, not a standalone window.
public class StudentEligibilityApp extends JPanel {

    // --- Configuration ---
    private static final String DATA_FILE_NAME = "grades.csv";
    
    // --- Data Structure to store Student Records (ID, Name, CGPA, Failed Courses) ---
    private final Map<String, StudentRecord> studentData;

    // --- UI Components ---
    private JTextField studentIdField;
    private JTextArea resultArea;

    // --- Inner Class to hold student data ---
    private static class StudentRecord {
        final String name;
        final double cgpa;
        final int failedCourses;

        public StudentRecord(String name, double cgpa, int failedCourses) {
            this.name = name;
            this.cgpa = cgpa;
            this.failedCourses = failedCourses;
        }
    }

    // --- Constructor to set up the UI ---
    public StudentEligibilityApp() {

    studentData = loadData();

    // Outer background = transparent panel so MainMenuFrame gradient shows
    setOpaque(false);
    setLayout(new BorderLayout(15, 15));
    setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

    // -----------------------------
    // TOP HEADER (Lookup Panel)
    // -----------------------------
    JPanel lookupPanel = createLookupPanel();
    lookupPanel.setOpaque(false); // allow gradient behind it
    styleLookupPanelWhite(lookupPanel);
    add(lookupPanel, BorderLayout.NORTH);

    // -----------------------------
    // INNER CONTENT BOX (dark solid)
    // -----------------------------
    JPanel innerBox = new JPanel(new BorderLayout()) {
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        GradientPaint gp = new GradientPaint(
                0, 0, new Color(10, 40, 90),    // top color (same as CRS)
                0, getHeight(), new Color(5, 10, 25) // bottom color
        );

        g2d.setPaint(gp);
        g2d.fillRect(0, 0, getWidth(), getHeight());
    }
};

innerBox.setOpaque(false);
innerBox.setBorder(BorderFactory.createLineBorder(new Color(80, 100, 140), 1));

    // Result area inside the box
    resultArea = new JTextArea(15, 50);
    resultArea.setFont(new Font("Consolas", Font.PLAIN, 14));
    resultArea.setForeground(Color.WHITE);
    resultArea.setBackground(new Color(20, 30, 50)); // slightly lighter than outer box
    resultArea.setCaretColor(Color.WHITE);
    resultArea.setEditable(false);

    JScrollPane scrollPane = new JScrollPane(resultArea);
    scrollPane.setOpaque(false);
    scrollPane.getViewport().setOpaque(false);
    scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

    innerBox.add(scrollPane, BorderLayout.CENTER);

    add(innerBox, BorderLayout.CENTER);
    }
    private void styleLookupPanelWhite(JPanel p) {
    for (Component c : p.getComponents()) {
        if (c instanceof JLabel) {
            c.setForeground(Color.WHITE);
        }
        if (c instanceof JButton) {
            c.setForeground(Color.BLACK);
        }
        if (c instanceof JTextField) {
            c.setForeground(Color.BLACK);
            c.setBackground(Color.WHITE);
        }
    }
}

    // --- Method to load data from grades.csv and compute CGPA + failed courses ---
    private Map<String, StudentRecord> loadData() {
        Map<String, StudentRecord> data = new HashMap<>();

        Map<String, Double> totalPoints = new HashMap<>();
        Map<String, Integer> courseCounts = new HashMap<>();
        Map<String, Double> cgpaFromFile = new HashMap<>();
        Map<String, Integer> failedCoursesMap = new HashMap<>();
        Set<String> studentIds = new HashSet<>();

        String line;

        try (BufferedReader br = new BufferedReader(new FileReader(DATA_FILE_NAME))) {
            String header = br.readLine();
            if (header == null) {
                throw new IOException("grades.csv is empty");
            }

            String[] headerParts = header.split(",", -1);
            int idxStudent = -1;
            int idxGradePoint = -1;
            int idxOverallCgpa = -1;

            for (int i = 0; i < headerParts.length; i++) {
                String col = headerParts[i].trim().toLowerCase();
                if (col.equals("studentid")) idxStudent = i;
                else if (col.startsWith("grade point")) idxGradePoint = i;
                else if (col.startsWith("overall cgpa")) idxOverallCgpa = i;
            }

            if (idxStudent == -1 || idxGradePoint == -1) {
                throw new IOException("grades.csv missing StudentID or Grade Point columns");
            }

            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;

                String[] parts = line.split(",", -1);

                if (parts.length <= idxStudent) continue;
                String studentId = parts[idxStudent].trim();
                if (studentId.isEmpty()) continue;

                studentId = studentId.toUpperCase();
                studentIds.add(studentId);

                double gradePoint = Double.NaN;
                if (parts.length > idxGradePoint) {
                    String gpStr = parts[idxGradePoint].trim();
                    if (!gpStr.isEmpty()) {
                        try {
                            gradePoint = Double.parseDouble(gpStr);
                        } catch (NumberFormatException ignored) {}
                    }
                }

                if (idxOverallCgpa != -1 && parts.length > idxOverallCgpa) {
                    String cgpaStr = parts[idxOverallCgpa].trim();
                    if (!cgpaStr.isEmpty()) {
                        try {
                            double cgpaVal = Double.parseDouble(cgpaStr);
                            cgpaFromFile.put(studentId, cgpaVal);
                        } catch (NumberFormatException ignored) {}
                    }
                }

                if (!Double.isNaN(gradePoint)) {
                    totalPoints.put(studentId,
                            totalPoints.getOrDefault(studentId, 0.0) + gradePoint);
                    courseCounts.put(studentId,
                            courseCounts.getOrDefault(studentId, 0) + 1);

                    if (gradePoint < 2.0) {
                        failedCoursesMap.put(studentId,
                                failedCoursesMap.getOrDefault(studentId, 0) + 1);
                    }
                }
            }

            for (String id : studentIds) {
                double cgpa;

                if (cgpaFromFile.containsKey(id)) {
                    cgpa = cgpaFromFile.get(id);
                } else {
                    double total = totalPoints.getOrDefault(id, 0.0);
                    int count = courseCounts.getOrDefault(id, 0);
                    cgpa = (count > 0) ? (total / count) : 0.0;
                }

                int failed = failedCoursesMap.getOrDefault(id, 0);
                String displayName = "Student " + id;

                data.put(id, new StudentRecord(displayName, cgpa, failed));
            }

            System.out.println("Loaded eligibility for " + data.size() +
                    " students from " + DATA_FILE_NAME);

        } catch (IOException e) {
            System.err.println("--- ERROR: Cannot read data file ---");
            System.err.println("Details: " + e.getMessage());
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(
                    null,
                    "ERROR: Cannot read '" + DATA_FILE_NAME + "'.\n" +
                    "Make sure it is in the program's working folder.",
                    "Data Load Failed",
                    JOptionPane.ERROR_MESSAGE
            ));
        }

        return data;
    }

    private JPanel createLookupPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        
        JLabel title = new JLabel("Student Eligibility & Enrolment");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        panel.add(title);

        panel.add(new JLabel("   Enter Student ID (e.g., ST01, ST18, ST35):"));
        studentIdField = new JTextField(10);
        panel.add(studentIdField);

        JButton lookupButton = new JButton("Lookup Eligibility");
        lookupButton.addActionListener(e -> lookupEligibility()); 
        panel.add(lookupButton);
        
        return panel;
    }

    private void lookupEligibility() {
        String studentId = studentIdField.getText().trim().toUpperCase(); 

        if (resultArea != null) {
            resultArea.setText("");
        }

        if (studentId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a Student ID.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        StudentRecord record = studentData.get(studentId);

        if (record == null) {
            if (resultArea != null) {
                resultArea.setText("--- Student ID: " + studentId + " ---\n\n❌ ERROR: Student record not found in the system (or data file failed to load).");
            }
            JOptionPane.showMessageDialog(this, "Student ID " + studentId + " not found.", "Lookup Failed", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String name = record.name;
        double cgpa = record.cgpa;
        int failedCourses = record.failedCourses;
        DecimalFormat df = new DecimalFormat("0.00");

        boolean cgpaEligible = cgpa >= 2.0;
        boolean failedCoursesEligible = failedCourses <= 3;
        boolean isEligible = cgpaEligible && failedCoursesEligible;

        String resultText = "--- Eligibility Check Results for " + name + " (ID: " + studentId + ") ---\n\n";
        resultText += "Student Data Retrieved (from grades.csv):\n";
        resultText += "* CGPA (computed): " + df.format(cgpa) + "\n";
        resultText += "* Total Failed Courses (GP < 2.0): " + failedCourses + "\n\n";

        resultText += "Eligibility Criteria:\n";
        resultText += "* CGPA >= 2.0: " + (cgpaEligible ? "✅ PASSED" : "❌ FAILED") + "\n";
        resultText += "* Failed Courses <= 3: " + (failedCoursesEligible ? "✅ PASSED" : "❌ FAILED") + "\n\n";

        if (isEligible) {
            resultText += "===================================\n";
            resultText += "   ✅ ELIGIBLE TO PROGRESS\n";
            resultText += ">>> Registration Confirmed <<<\n";
            resultText += "===================================\n";
        } else {
            resultText += "===================================\n";
            resultText += "     ❌ NOT ELIGIBLE TO PROGRESS\n";
            resultText += ">>> MUST RE-ENROLL FOR THIS SEMESTER <<<\n"; 
            resultText += " (Check the criteria above for details)\n";
            resultText += "===================================\n";
        }

        if (resultArea != null) {
            resultArea.setText(resultText);
        }

        if (!isEligible) {
            JOptionPane.showMessageDialog(this, 
                "ATTENTION: " + name + " (ID " + studentId + ") is NOT eligible to progress. They must re-enroll.", 
                "Ineligible Student Found", 
                JOptionPane.WARNING_MESSAGE);
        }
    }

    // Optional: standalone tester
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("Student Eligibility Lookup");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setContentPane(new StudentEligibilityApp());
            f.pack();
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }
}
