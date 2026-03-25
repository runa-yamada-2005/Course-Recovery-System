/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package User_management;

/**
 *
 * @author 2ndUF
 */
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.table.DefaultTableModel;

public class MainMenuFrame extends JFrame {
    private UserManager userManager;
    private LoginLogger logger;
    private User loggedInUser;

    private JPanel contentPanel;          // right side, uses CardLayout
    private static final String CARD_HOME = "HOME";
    private static final String CARD_USER = "USER";
    private static final String CARD_RECOVERY = "RECOVERY";
    private static final String CARD_REPORT = "REPORT";
    private static final String CARD_TASK_DETAILS = "TASK_DETAILS"; 
    private static final String CARD_ELIGIBILITY = "ELIGIBILITY";

    public MainMenuFrame(UserManager userManager, LoginLogger logger, User user) {
        this.userManager = userManager;
        this.logger = logger;
        this.loggedInUser = user;

        setTitle("Course Recovery System - Main Menu");
        setSize(1100, 650);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        GradientPanel root = new GradientPanel();
        setContentPane(root);
        root.setLayout(new BorderLayout());

        buildSidebar(root);
        buildContentArea(root);
    }

    /* =================== LEFT SIDEBAR =================== */

    private void buildSidebar(JPanel root) {
        JPanel sideBar = new JPanel();
        sideBar.setPreferredSize(new Dimension(220, 460));
        sideBar.setBackground(new Color(10, 20, 40, 230));
        sideBar.setLayout(new BoxLayout(sideBar, BoxLayout.Y_AXIS));
        sideBar.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel appTitle = new JLabel("<html><b>CRS</b></html>");
        appTitle.setForeground(Color.WHITE);
        appTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        appTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel appSub = new JLabel("<html>Course Recovery System<br>for Educational Institutions</html>");
        appSub.setForeground(new Color(180, 180, 180));
        appSub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        appSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        sideBar.add(appTitle);
        sideBar.add(appSub);
        sideBar.add(Box.createVerticalStrut(15));

        JLabel lblUser = new JLabel(
                "<html><b>User:</b> " + loggedInUser.getUsername() +
                        "<br><b>Role:</b> " + loggedInUser.getRole() + "</html>"
        );
        lblUser.setForeground(new Color(210, 210, 210));
        lblUser.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblUser.setAlignmentX(Component.LEFT_ALIGNMENT);
        sideBar.add(lblUser);
        sideBar.add(Box.createVerticalStrut(20));

        JLabel navLabel = new JLabel("Modules");
        navLabel.setForeground(new Color(120, 200, 200));
        navLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        navLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        sideBar.add(navLabel);
        sideBar.add(Box.createVerticalStrut(10));

        // smaller teal buttons
        Dimension btnSize = new Dimension(180, 36);

        RoundedHoverButton btnHome = new RoundedHoverButton("Dashboard");
        btnHome.setMaximumSize(btnSize);
        btnHome.addActionListener(e -> showCard(CARD_HOME));
        sideBar.add(btnHome);
        sideBar.add(Box.createVerticalStrut(8));

        RoundedHoverButton btnUserMgmt = new RoundedHoverButton("User Management");
        btnUserMgmt.setMaximumSize(btnSize);
        btnUserMgmt.addActionListener(e -> showCard(CARD_USER));
        sideBar.add(btnUserMgmt);
        sideBar.add(Box.createVerticalStrut(8));

        RoundedHoverButton btnReport = new RoundedHoverButton("Academic Reporting");
        btnReport.setMaximumSize(btnSize);
        btnReport.setEnabled(true);
        btnReport.addActionListener(e -> showCard(CARD_REPORT));
        sideBar.add(btnReport);
        sideBar.add(Box.createVerticalStrut(8));

        // StudentEligibilityApp
        RoundedHoverButton btnEligibility = new RoundedHoverButton("Eligibility & Enrolment");
        btnEligibility.setMaximumSize(btnSize);
        // enable & wire to card
        btnEligibility.addActionListener(e -> showCard(CARD_ELIGIBILITY));
        sideBar.add(btnEligibility);
        sideBar.add(Box.createVerticalStrut(8));

        RoundedHoverButton btnRecovery = new RoundedHoverButton("Course Recovery Plan");
        btnRecovery.setMaximumSize(btnSize);
        btnRecovery.setEnabled(true);
        btnRecovery.addActionListener(e -> showCard(CARD_RECOVERY));
        sideBar.add(btnRecovery);
        sideBar.add(Box.createVerticalStrut(8));
        
        RoundedHoverButton btnEmail = new RoundedHoverButton("Email");
        btnEmail.setMaximumSize(btnSize);
        btnEmail.setEnabled(true);
        sideBar.add(btnEmail);
        sideBar.add(Box.createVerticalStrut(8));

        // bottom buttons: change password & logout
        RoundedHoverButton btnChangePass = new RoundedHoverButton("Change Password");
        btnChangePass.setMaximumSize(btnSize);
        btnChangePass.addActionListener(e -> changePassword());
        sideBar.add(btnChangePass);
        sideBar.add(Box.createVerticalStrut(8));

        RoundedHoverButton btnLogout = new RoundedHoverButton("Logout");
        btnLogout.setMaximumSize(btnSize);
        btnLogout.addActionListener(e -> logout());
        sideBar.add(btnLogout);

        root.add(sideBar, BorderLayout.WEST);
    }

    /* =================== RIGHT CONTENT AREA =================== */

    private void buildContentArea(JPanel root) {
        contentPanel = new JPanel(new CardLayout());
        contentPanel.setOpaque(false);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        // HOME / DASHBOARD CARD
        JPanel home = new JPanel();
        home.setOpaque(false);
        home.setLayout(new BoxLayout(home, BoxLayout.Y_AXIS));

        JLabel lblTitle = new JLabel("Welcome to Course Recovery System");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSub = new JLabel(
                "<html>Select a module from the left sidebar to begin.<br>" +
                        "You currently have access to User Management and password settings.</html>");
        lblSub.setForeground(new Color(210, 210, 210));
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        home.add(lblTitle);
        home.add(Box.createVerticalStrut(10));
        home.add(lblSub);

        contentPanel.add(home, CARD_HOME);

        // USER MANAGEMENT CARD
        UserManagementPanel umPanel = new UserManagementPanel();
        contentPanel.add(umPanel, CARD_USER);

        root.add(contentPanel, BorderLayout.CENTER);

        showCard(CARD_HOME);  // default
        
        // RECOVERY CARD
        CourseRecoveryPanel recoveryPanel = new CourseRecoveryPanel();
        contentPanel.add(recoveryPanel, CARD_RECOVERY);
        
        // ACADEMIC REPORT
        AcademicReportPanel reportPanel = new AcademicReportPanel();
        contentPanel.add(reportPanel, CARD_REPORT);
        
        // TASK MANAGER CARD
        PlanDetailsPanel detailsPanel = new PlanDetailsPanel(); 
        contentPanel.add(detailsPanel, CARD_TASK_DETAILS);
        
        // ⭐ NEW: ELIGIBILITY CARD
        StudentEligibilityApp eligibilityPanel = new StudentEligibilityApp();
        contentPanel.add(eligibilityPanel, CARD_ELIGIBILITY);
        
    }

    private void showCard(String name) {
        CardLayout cl = (CardLayout) contentPanel.getLayout();
        cl.show(contentPanel, name);
    }

    /* =================== ACTIONS =================== */

    private void changePassword() {
        String newPass = JOptionPane.showInputDialog(this, "Enter new password:");
        if (newPass != null && !newPass.trim().isEmpty()) {
            userManager.changePassword(loggedInUser.getUsername(), newPass.trim());
            userManager.save();
            JOptionPane.showMessageDialog(this, "Password changed successfully!");
        }
    }

    private void logout() {
        logger.log(loggedInUser.getUsername(), "LOGOUT");
        userManager.save();
        dispose();
        new LoginFrame(userManager, logger).setVisible(true);
    }

    /* =================== USER MANAGEMENT PANEL =================== */

    class UserManagementPanel extends JPanel {
    private DefaultListModel<User> listModel;
    private JList<User> lstUsers;

     public UserManagementPanel() {
        // panel background
        setOpaque(false);
        setLayout(new BorderLayout(10, 10));

        /* ---------- TOP TITLE AREA ---------- */
        JLabel title = new JLabel("User Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(Color.WHITE);

        JLabel desc = new JLabel("Add, update, deactivate and delete user accounts.");
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        desc.setForeground(new Color(210, 210, 210));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.add(title);
        top.add(Box.createVerticalStrut(3));
        top.add(desc);

        add(top, BorderLayout.NORTH);

        /* ---------- CENTER: USER LIST ---------- */
        listModel = new DefaultListModel<>();
        lstUsers = new JList<>(listModel);
        lstUsers.setFont(new Font("Consolas", Font.PLAIN, 13));
        lstUsers.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // list colours
        lstUsers.setBackground(new Color(10, 20, 40));
        lstUsers.setForeground(Color.WHITE);
        lstUsers.setSelectionBackground(new Color(0, 160, 160));
        lstUsers.setSelectionForeground(Color.WHITE);

        JScrollPane scroll = new JScrollPane(lstUsers);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(40, 60, 90)));
        scroll.getViewport().setBackground(new Color(10, 20, 40));

        add(scroll, BorderLayout.CENTER);

        /* ---------- BOTTOM: ACTION BUTTONS ---------- */
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        btnPanel.setOpaque(false);

        RoundedHoverButton btnAdd        = new RoundedHoverButton("Add");
        RoundedHoverButton btnUpdate     = new RoundedHoverButton("Update");
        RoundedHoverButton btnDeactivate = new RoundedHoverButton("Deactivate");
        RoundedHoverButton btnDelete     = new RoundedHoverButton("Delete User");

        btnAdd.setPreferredSize(new Dimension(110, 32));
        btnUpdate.setPreferredSize(new Dimension(110, 32));
        btnDeactivate.setPreferredSize(new Dimension(110, 32));
        btnDelete.setPreferredSize(new Dimension(130, 32));

        btnAdd.addActionListener(e -> addUser());
        btnUpdate.addActionListener(e -> updateUser());
        btnDeactivate.addActionListener(e -> deactivateUser());
        btnDelete.addActionListener(e -> deleteUser());

        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDeactivate);
        btnPanel.add(btnDelete);

        add(btnPanel, BorderLayout.SOUTH);

        loadUsers();
    }

    private void loadUsers() {
        listModel.clear();
        for (User u : userManager.getAllUsers()) {
            listModel.addElement(u);
        }
    }

    private User getSelectedUser() {
        User selected = lstUsers.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Please select a user first.");
        }
        return selected;
    }

    private void addUser() {
        String username = JOptionPane.showInputDialog(this, "New username:");
        if (username == null || username.trim().isEmpty()) return;

        String password = JOptionPane.showInputDialog(this, "Initial password:");
        if (password == null || password.trim().isEmpty()) return;

        Role role = askRole();
        if (role == null) return;

        if (!userManager.addUser(username.trim(), password.trim(), role)) {
            JOptionPane.showMessageDialog(this, "User already exists.", "Error", JOptionPane.ERROR_MESSAGE);
        } else {
            userManager.save();
            loadUsers();
        }
    }

    private void updateUser() {
        User selected = getSelectedUser();
        if (selected == null) return;

        String[] options = {"Change Role", "Cancel"};
        int choice = JOptionPane.showOptionDialog(
                this,
                "What do you want to update?",
                "Update User",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null, options, options[0]
        );

        if (choice == 0) { // change role
            Role newRole = askRole();
            if (newRole != null) {
                userManager.changeRole(selected.getUsername(), newRole);
                userManager.save();
                loadUsers();
            }
        }
    }

    private void deactivateUser() {
        User selected = getSelectedUser();
        if (selected == null) return;

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Deactivate user '" + selected.getUsername() + "'?\nThey will no longer be able to log in.",
                "Confirm Deactivate",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            userManager.deactivateUser(selected.getUsername());
            userManager.save();
            loadUsers();
            JOptionPane.showMessageDialog(this, "User deactivated.");
        }
    }

    private void deleteUser() {
        User selected = getSelectedUser();
        if (selected == null) return;

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Permanently delete user '" + selected.getUsername() + "'?\nThis cannot be undone.",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            if (userManager.deleteUser(selected.getUsername())) {
                userManager.save();
                loadUsers();
                JOptionPane.showMessageDialog(this, "User deleted successfully.");
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete user.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private Role askRole() {
        Object[] roles = {"Course Admin", "Academic Officer"};
        Object choice = JOptionPane.showInputDialog(
                this,
                "Select role:",
                "Role",
                JOptionPane.PLAIN_MESSAGE,
                null, roles, roles[0]
        );
        if (choice == null) return null;
        return choice.equals("Course Admin") ? Role.COURSE_ADMIN : Role.ACADEMIC_OFFICER;
    }
}

    /* =================== SHARED CUSTOM COMPONENTS =================== */

    // Background gradient
    class GradientPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            GradientPaint gp = new GradientPaint(
                    0, 0, new Color(10, 40, 90),
                    0, getHeight(), new Color(5, 10, 25)
            );
            g2d.setPaint(gp);
            g2d.fillRect(0, 0, getWidth(), getHeight());
        }
    }

    // Teal rounded button with hover effect
    class RoundedHoverButton extends JButton {
        private final Color normalColor = new Color(0, 155, 155);
        private final Color hoverColor = new Color(0, 200, 200);

        public RoundedHoverButton(String text) {
            super(text);
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBackground(normalColor);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (isEnabled()) setBackground(hoverColor);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    setBackground(normalColor);
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            Color fill = getBackground();
            if (!isEnabled()) {
                fill = new Color(fill.getRed(), fill.getGreen(), fill.getBlue(), 90);
            }
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

            super.paintComponent(g2);
            g2.dispose();
        }
    }
    
    /* =================== INNER CLASS: COURSE RECOVERY PANEL =================== */
    class CourseRecoveryPanel extends JPanel {
        private CourseRecoveryManager manager;
        private JTable failedTable, planTable;
        private DefaultTableModel failedModel, planModel;

        public CourseRecoveryPanel() {
            setOpaque(false); // Keeps the gradient background visible
            setLayout(new BorderLayout(10, 10));
            manager = new CourseRecoveryManager();

            // --- HEADER ---
            JPanel topText = new JPanel();
            topText.setOpaque(false);
            topText.setLayout(new BoxLayout(topText, BoxLayout.Y_AXIS));
            
            JLabel title = new JLabel("Course Recovery Dashboard");
            title.setFont(new Font("Segoe UI", Font.BOLD, 18));
            title.setForeground(Color.WHITE);
            
            JLabel desc = new JLabel("Identify failed students and assign recovery milestones.");
            desc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            desc.setForeground(new Color(210, 210, 210));
            
            topText.add(title);
            topText.add(Box.createVerticalStrut(3));
            topText.add(desc);
            add(topText, BorderLayout.NORTH);

            // --- MAIN CONTENT (Split Top/Bottom) ---
            JPanel mainContent = new JPanel(new GridLayout(2, 1, 0, 20));
            mainContent.setOpaque(false);

            // 1. TOP SECTION: Failures
            JPanel failPanel = createSectionPanel("Detected Failures (From grades.csv)");
            failedModel = new DefaultTableModel(new String[]{"Student ID", "Course ID", "Grade"}, 0);
            failedTable = styleTable(new JTable(failedModel)); // Apply dark style
            failPanel.add(new JScrollPane(failedTable), BorderLayout.CENTER);
            
            RoundedHoverButton btnScan = new RoundedHoverButton("Scan for Failures");
            btnScan.addActionListener(e -> scanFailures());
            JPanel pnlScan = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            pnlScan.setOpaque(false);
            pnlScan.add(btnScan);
            failPanel.add(pnlScan, BorderLayout.SOUTH);
            
            mainContent.add(failPanel);

            // 2. BOTTOM SECTION: Plans
            JPanel planPanel = createSectionPanel("Active Recovery Plans");
            planModel = new DefaultTableModel(new String[]{"Student ID", "Course ID", "Status"}, 0);
            planTable = styleTable(new JTable(planModel));
            planPanel.add(new JScrollPane(planTable), BorderLayout.CENTER);
            
            JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            btnPanel.setOpaque(false);
            
            RoundedHoverButton btnGen = new RoundedHoverButton("Generate Plan");
            RoundedHoverButton btnTask = new RoundedHoverButton("Manage Tasks");
            
            btnGen.addActionListener(e -> generatePlans());
            btnTask.addActionListener(e -> openTaskDetails());
            
            btnPanel.add(btnGen);
            btnPanel.add(btnTask);
            planPanel.add(btnPanel, BorderLayout.SOUTH);
            
            mainContent.add(planPanel);
            
            add(mainContent, BorderLayout.CENTER);
        }

        // --- HELPER: Create a transparent section container ---
        private JPanel createSectionPanel(String titleStr) {
            JPanel p = new JPanel(new BorderLayout());
            p.setOpaque(false);
            p.setBorder(BorderFactory.createTitledBorder(
                    BorderFactory.createLineBorder(new Color(100, 100, 150)), 
                    titleStr, 
                    0, 0, 
                    new Font("Segoe UI", Font.BOLD, 12), 
                    Color.WHITE));
            return p;
        }

        // --- HELPER: Dark Mode Table Style ---
        private JTable styleTable(JTable table) {
            table.setBackground(new Color(30, 30, 50));
            table.setForeground(Color.WHITE);
            table.setGridColor(new Color(60, 60, 80));
            table.setSelectionBackground(new Color(0, 155, 155));
            table.setSelectionForeground(Color.WHITE);
            table.setRowHeight(25);
            table.getTableHeader().setBackground(new Color(10, 20, 40));
            table.getTableHeader().setForeground(Color.WHITE);
            table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
            return table;
        }

        // --- ACTIONS ---
        private void scanFailures() {
            failedModel.setRowCount(0);
            java.util.ArrayList<CourseRecoveryManager.FailedStudent> list = manager.getFailedStudents();
            for (CourseRecoveryManager.FailedStudent s : list) {
                failedModel.addRow(new Object[]{s.studentID, s.courseID, s.grade});
            }
            if(list.isEmpty()) JOptionPane.showMessageDialog(this, "No failures found.");
        }

        private void generatePlans() {
            int[] rows = failedTable.getSelectedRows();
            if (rows.length == 0) {
                JOptionPane.showMessageDialog(this, "Select a student from the top table.");
                return;
            }
            for (int r : rows) {
                String sID = (String) failedModel.getValueAt(r, 0);
                String cID = (String) failedModel.getValueAt(r, 1);
                manager.assignRecoveryPlan(sID, cID);
                planModel.addRow(new Object[]{sID, cID, "Plan Created"});
            }
            JOptionPane.showMessageDialog(this, "Plans saved to recovery_plans.csv");
        }

        private void openTaskDetails() {
            int r = planTable.getSelectedRow();
            if (r == -1) {
                JOptionPane.showMessageDialog(this, "Select a plan from the bottom table.");
                return;
            }
            
            String sID = (String) planModel.getValueAt(r, 0);
            String cID = (String) planModel.getValueAt(r, 1);
            
            // 1. Find the Task Manager Panel (which is hiding in the main window)
            for (Component comp : contentPanel.getComponents()) {
                if (comp instanceof PlanDetailsPanel) {
                    // 2. Pass the Student ID to it so it knows whose tasks to load
                    ((PlanDetailsPanel) comp).setTarget(sID, cID); 
                    break;
                }
            }

            // 3. Switch the "Card" to show the Task Manager
            showCard(CARD_TASK_DETAILS);
        }
    }
    
    /* =================== INNER CLASS: TASK MANAGER PANEL (UPDATED) =================== */
    class PlanDetailsPanel extends JPanel {
        private JTable taskTable;
        private DefaultTableModel model;
        private JLabel lblInfo, lblStatus;
        private JTextField txtWeek, txtTask;
        private String currentStudentID, currentCourseID;
        private String filename = "recovery_plans.csv";

        public PlanDetailsPanel() {
            setOpaque(false);
            setLayout(new BorderLayout(10, 10));

            // --- HEADER ---
            JPanel topPanel = new JPanel(new BorderLayout());
            topPanel.setOpaque(false);
            
            // Back Button
            RoundedHoverButton btnBack = new RoundedHoverButton("← Back");
            btnBack.setPreferredSize(new Dimension(80, 30));
            btnBack.addActionListener(e -> showCard(CARD_RECOVERY)); 
            
            JPanel titleBox = new JPanel(new GridLayout(2, 1));
            titleBox.setOpaque(false);
            
            lblInfo = new JLabel("Managing Tasks");
            lblInfo.setFont(new Font("Segoe UI", Font.BOLD, 16));
            lblInfo.setForeground(Color.WHITE);
            
            lblStatus = new JLabel("Status: Loading...");
            lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 14));
            lblStatus.setForeground(new Color(0, 255, 127)); // Bright Green
            
            titleBox.add(lblInfo);
            titleBox.add(lblStatus);
            titleBox.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 0));

            topPanel.add(btnBack, BorderLayout.WEST);
            topPanel.add(titleBox, BorderLayout.CENTER);
            add(topPanel, BorderLayout.NORTH);

            // --- TABLE ---
            model = new DefaultTableModel(new String[]{"Week", "Task / Milestone"}, 0);
            taskTable = new JTable(model);
            
            // Dark Mode Styling
            taskTable.setBackground(new Color(30, 30, 50));
            taskTable.setForeground(Color.WHITE);
            taskTable.setGridColor(new Color(60, 60, 80));
            taskTable.setRowHeight(25);
            taskTable.getTableHeader().setBackground(new Color(10, 20, 40));
            taskTable.getTableHeader().setForeground(Color.WHITE);
            
            // Click listener to fill boxes
            taskTable.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseClicked(java.awt.event.MouseEvent evt) {
                    int row = taskTable.getSelectedRow();
                    if (row != -1) {
                        txtWeek.setText((String) model.getValueAt(row, 0));
                        txtTask.setText((String) model.getValueAt(row, 1));
                    }
                }
            });
            
            add(new JScrollPane(taskTable), BorderLayout.CENTER);

            // --- BOTTOM INPUTS ---
            JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
            bottomPanel.setOpaque(false);
            bottomPanel.setBorder(BorderFactory.createTitledBorder(null, "Manage Tasks", 0, 0, null, Color.WHITE));

            JPanel inputGrid = new JPanel(new GridLayout(2, 2, 5, 5));
            inputGrid.setOpaque(false);
            
            JLabel l1 = new JLabel("Week:"); l1.setForeground(Color.WHITE);
            JLabel l2 = new JLabel("Task:"); l2.setForeground(Color.WHITE);
            txtWeek = new JTextField();
            txtTask = new JTextField();
            
            inputGrid.add(l1); inputGrid.add(txtWeek);
            inputGrid.add(l2); inputGrid.add(txtTask);
            bottomPanel.add(inputGrid, BorderLayout.CENTER);

            // BUTTONS ROW
            JPanel btnGrid = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            btnGrid.setOpaque(false);
            
            RoundedHoverButton btnAdd = new RoundedHoverButton("Add");
            RoundedHoverButton btnUpdate = new RoundedHoverButton("Update");
            RoundedHoverButton btnDelete = new RoundedHoverButton("Delete");
            RoundedHoverButton btnComplete = new RoundedHoverButton("Mark Completed");
            btnComplete.setBackground(new Color(0, 100, 0)); // Dark Green for distinction

            btnAdd.addActionListener(e -> addTask());
            btnUpdate.addActionListener(e -> updateTask());
            btnDelete.addActionListener(e -> deleteTask());
            btnComplete.addActionListener(e -> markCompleted());
            
            btnGrid.add(btnAdd);
            btnGrid.add(btnUpdate);
            btnGrid.add(btnDelete);
            btnGrid.add(btnComplete);
            bottomPanel.add(btnGrid, BorderLayout.SOUTH);

            add(bottomPanel, BorderLayout.SOUTH);
        }

        // --- LOAD DATA ---
        public void setTarget(String sID, String cID) {
            this.currentStudentID = sID;
            this.currentCourseID = cID;
            lblInfo.setText("Tasks for: " + sID + " (" + cID + ")");
            loadTasksFromFile();
        }

        private void loadTasksFromFile() {
            model.setRowCount(0);
            String status = "Active";
            try (java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader(filename))) {
                String line;
                while ((line = br.readLine()) != null) {
                    String[] data = line.split(",");
                    if (data.length >= 5) {
                        if (data[0].equals(currentStudentID) && data[1].equals(currentCourseID)) {
                            model.addRow(new Object[]{data[3], data[4]});
                            status = data[2];
                        }
                    }
                }
                lblStatus.setText("Status: " + status);
            } catch (Exception e) {}
        }

        // --- ACTIONS ---
        private void addTask() {
            String w = txtWeek.getText();
            String t = txtTask.getText();
            if (!w.isEmpty() && !t.isEmpty()) {
                saveToFile(w, t);
                model.addRow(new Object[]{w, t});
                txtWeek.setText(""); txtTask.setText("");
            }
        }

        private void updateTask() {
            int row = taskTable.getSelectedRow();
            if (row == -1) return;
            
            String oldWeek = (String) model.getValueAt(row, 0);
            String oldTask = (String) model.getValueAt(row, 1);
            String newWeek = txtWeek.getText();
            String newTask = txtTask.getText();
            
            if(!newWeek.isEmpty() && !newTask.isEmpty()) {
                processFile(oldWeek, oldTask, newWeek, newTask, "UPDATE");
                model.setValueAt(newWeek, row, 0);
                model.setValueAt(newTask, row, 1);
                txtWeek.setText(""); txtTask.setText("");
            }
        }

        private void deleteTask() {
             int row = taskTable.getSelectedRow();
             if (row != -1) {
                 String w = (String) model.getValueAt(row, 0);
                 String t = (String) model.getValueAt(row, 1);
                 processFile(w, t, null, null, "DELETE");
                 model.removeRow(row);
                 txtWeek.setText(""); txtTask.setText("");
             }
        }
        
        private void markCompleted() {
            processFile(null, null, null, null, "COMPLETE_ALL");
            lblStatus.setText("Status: Completed");
            JOptionPane.showMessageDialog(this, "Plan marked as Completed!");
        }

        private void saveToFile(String week, String task) {
            try (java.io.FileWriter fw = new java.io.FileWriter(filename, true);
                 java.io.PrintWriter pw = new java.io.PrintWriter(fw)) {
                pw.println(currentStudentID + "," + currentCourseID + ",Active," + week + "," + task);
            } catch (Exception e) {}
        }

        // MASTER FILE PROCESSOR
        private void processFile(String targetWeek, String targetTask, String newWeek, String newTask, String mode) {
            java.util.ArrayList<String> lines = new java.util.ArrayList<>();
            java.io.File file = new java.io.File(filename);

            try (java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader(file))) {
                String line;
                while ((line = br.readLine()) != null) {
                    String[] data = line.split(",");
                    if (data.length >= 5) {
                        boolean isMyStudent = data[0].equals(currentStudentID) && data[1].equals(currentCourseID);
                        
                        if (mode.equals("COMPLETE_ALL") && isMyStudent) {
                            // Change status to Completed
                            lines.add(data[0] + "," + data[1] + ",Completed," + data[3] + "," + data[4]);
                        } 
                        else if (isMyStudent && data[3].equals(targetWeek) && data[4].equals(targetTask)) {
                            if (mode.equals("DELETE")) {
                                continue; // Skip line
                            } else if (mode.equals("UPDATE")) {
                                lines.add(data[0] + "," + data[1] + "," + data[2] + "," + newWeek + "," + newTask);
                            } else {
                                lines.add(line);
                            }
                        } else {
                            lines.add(line);
                        }
                    } else {
                        lines.add(line);
                    }
                }
            } catch (Exception e) {}

            try (java.io.PrintWriter pw = new java.io.PrintWriter(new java.io.FileWriter(file))) {
                for (String l : lines) pw.println(l);
            } catch (Exception e) {}
        }
    }
}

