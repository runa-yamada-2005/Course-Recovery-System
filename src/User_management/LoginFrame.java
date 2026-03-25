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

public class LoginFrame extends JFrame {
    private JTextField txtUser;
    private JPasswordField txtPass;
    private UserManager userManager;
    private LoginLogger logger;

    public LoginFrame(UserManager userManager, LoginLogger logger) {
        this.userManager = userManager;
        this.logger = logger;

        setTitle("Course Recovery System (CRS)");
        setSize(500, 450);
        setResizable(false);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // gradient background
        setContentPane(new GradientPanel());

        buildUI();
    }

    private void buildUI() {
        setLayout(null);  // we will position components manually

        // Title
        JLabel loginTitle = new JLabel(
                "<html><center>COURSE RECOVERY SYSTEM (CRS) <br> FOR EDUCATIONAL INSTITUTIONS</center></html>",
                SwingConstants.CENTER
        );
        loginTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        loginTitle.setForeground(Color.WHITE);
        loginTitle.setBounds(25, 20, 450, 60);
        add(loginTitle);

        //Username
        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblUser.setForeground(new Color(230, 230, 230));
        lblUser.setBounds(70, 110, 350, 25);
        add(lblUser);
        txtUser = new PlaceholderTextField("Example: admin123");
        txtUser.setBounds(70, 140, 350, 40);
        add(txtUser);

        // Password 
        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblPass.setForeground(new Color(230, 230, 230));
        lblPass.setBounds(70, 200, 350, 25);
        add(lblPass);
        txtPass = new PlaceholderPasswordField("Password");
        txtPass.setBounds(70, 230, 350, 40);
        add(txtPass);
   // LOGIN 
        RoundedButton btnLogin = new RoundedButton("LOGIN");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setBounds(70, 300, 350, 50);   // <-- IMPORTANT: size & position
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogin.addActionListener(e -> doLogin());
        add(btnLogin);
    }

    private void doLogin() {
        String username = txtUser.getText().trim();
        String password = new String(txtPass.getPassword());
        
        User u = userManager.authenticate(username, password);
        if (u == null) {
            JOptionPane.showMessageDialog(this,
                    "Invalid Username/Password OR account is deactivated.",
                    "Login Failed", JOptionPane.ERROR_MESSAGE);
            return;
        }

        logger.log(u.getUsername(), "LOGIN");
        dispose();
        new MainMenuFrame(userManager, logger, u).setVisible(true);
    }

    
    //Custom GUI Background//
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

    // Rounded text field with placeholder
    class PlaceholderTextField extends JTextField {
        private final String placeholder;

        public PlaceholderTextField(String placeholder) {
            this.placeholder = placeholder;
            setOpaque(false);
            setForeground(Color.WHITE);
            setCaretColor(Color.WHITE);
            setFont(new Font("Segoe UI", Font.PLAIN, 14));
            setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(255, 255, 255, 60));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 25, 25);
            super.paintComponent(g2);
            if (getText().isEmpty() && !isFocusOwner()) {
                g2.setColor(new Color(220, 220, 220, 180));
                g2.setFont(getFont());
                g2.drawString(placeholder, 15, getHeight() / 2 + 5);
            }
            g2.dispose();
        }
    }

    //password field 
    class PlaceholderPasswordField extends JPasswordField {
        private final String placeholder;

        public PlaceholderPasswordField(String placeholder) {
            this.placeholder = placeholder;
            setOpaque(false);
            setForeground(Color.WHITE);
            setCaretColor(Color.WHITE);
            setFont(new Font("Segoe UI", Font.PLAIN, 14));
            setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(new Color(255, 255, 255, 60));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 25, 25);

            super.paintComponent(g2);

            if (getPassword().length == 0 && !isFocusOwner()) {
                g2.setColor(new Color(220, 220, 220, 180));
                g2.setFont(getFont());
                g2.drawString(placeholder, 15, getHeight() / 2 + 5);
            }

            g2.dispose();
        }
    }

    // Login Button Design
    class RoundedButton extends JButton {
        public RoundedButton(String text) {
            super(text);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(new Color(52, 168, 83)); // green
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 25, 25);

            super.paintComponent(g2);
            g2.dispose();
        }
    }
}