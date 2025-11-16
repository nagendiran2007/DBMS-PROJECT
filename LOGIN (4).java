package DHR;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

class LOGIN extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton, registerButton;
    private Image backgroundImage;

    public LOGIN() {
        setTitle("Digital Health Record - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 650); // Large modern frame
        setLocationRelativeTo(null); // Center window
        setLayout(null);

        // ✅ Load background image (place img.png inside your src/com/dhr/ui folder)
        backgroundImage = new ImageIcon(getClass().getResource("img_4.png")).getImage();

        // ✅ Custom background panel with scaling image
        JPanel bgPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (backgroundImage != null) {
                    // Stretch image smoothly to fit full frame
                    g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
                } else {
                    g.setColor(new Color(30, 30, 30));
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };

        bgPanel.setLayout(null);
        bgPanel.setBounds(0, 0, getWidth(), getHeight());
        add(bgPanel);

        // ✅ Title
        JLabel title = new JLabel("DIGITAL HEALTH RECORD");
        title.setFont(new Font("Segoe UI Semibold", Font.BOLD, 30));
        title.setForeground(Color.BLACK);
        title.setBounds(350, 80, 400, 40);
        bgPanel.add(title);

        // ✅ Username
        JLabel userLabel = new JLabel("Username:");
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        userLabel.setForeground(Color.BLACK);
        userLabel.setBounds(340, 200, 120, 25);
        bgPanel.add(userLabel);

        usernameField = new JTextField();
        usernameField.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        usernameField.setBounds(470, 195, 220, 35);
        usernameField.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        bgPanel.add(usernameField);

        // ✅ Password
        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        passLabel.setForeground(Color.BLACK);
        passLabel.setBounds(340, 260, 120, 25);
        bgPanel.add(passLabel);

        passwordField = new JPasswordField();
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        passwordField.setBounds(470, 255, 220, 35);
        passwordField.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        bgPanel.add(passwordField);

        // ✅ Stylish Buttons
        loginButton = createModernButton("Login", new Color(52, 152, 219), new Color(41, 128, 185));
        loginButton.setBounds(400, 360, 130, 50);
        bgPanel.add(loginButton);

        registerButton = createModernButton("Register", new Color(231, 76, 60), new Color(192, 57, 43));
        registerButton.setBounds(560, 360, 130, 50);
        bgPanel.add(registerButton);

        // ✅ Button Actions
        loginButton.addActionListener(e -> performLogin());
        registerButton.addActionListener(e -> openRegisterDialog());

        setVisible(true);
    }

    // ✅ Modern Rounded Button Style
    private JButton createModernButton(String text, Color baseColor, Color hoverColor) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setForeground(Color.BLACK);
        button.setFont(new Font("Segoe UI", Font.BOLD, 16));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setContentAreaFilled(false);
        button.setOpaque(true);
        button.setBackground(baseColor);

        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.WHITE, 1),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));

        // Rounded corner effect
        button.setBorderPainted(false);
        button.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(button.getBackground());
                g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 25, 25);
                super.paint(g2, c);
                g2.dispose();
            }
        });

        // Hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(hoverColor);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(baseColor);
            }
        });

        return button;
    }

    // ✅ Login Logic - FIXED: Added SwingUtilities.invokeLater()
    private void performLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both fields!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String hash = PasswordUtil.hashPassword(password);
        String query = "SELECT * FROM users WHERE username=? AND password_hash=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(query)) {
            pst.setString(1, username);
            pst.setString(2, hash);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                JOptionPane.showMessageDialog(this, "✅ Login Successful! Welcome " + username);
                dispose();
                // ✅ FIX: Use invokeLater for proper thread safety
                String finalUsername = username;
                SwingUtilities.invokeLater(() -> new Dash(finalUsername));
            } else {
                JOptionPane.showMessageDialog(this, "❌ Invalid username or password", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // ✅ Register Dialog
    private void openRegisterDialog() {
        JTextField newUserField = new JTextField();
        JPasswordField newPassField = new JPasswordField();

        Object[] fields = {"Username:", newUserField, "Password:", newPassField};
        int option = JOptionPane.showConfirmDialog(this, fields, "Register New User",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (option == JOptionPane.OK_OPTION) {
            String newUser = newUserField.getText().trim();
            String newPass = new String(newPassField.getPassword()).trim();

            if (newUser.isEmpty() || newPass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Both fields required!", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String hash = PasswordUtil.hashPassword(newPass);
            String sql = "INSERT INTO users (username, password_hash, role) VALUES (?, ?, 'staff')";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement pst = con.prepareStatement(sql)) {
                pst.setString(1, newUser);
                pst.setString(2, hash);
                pst.executeUpdate();
                JOptionPane.showMessageDialog(this, "User registered successfully!");
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}
        SwingUtilities.invokeLater(LOGIN::new);
    }
}