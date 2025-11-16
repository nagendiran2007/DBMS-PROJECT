package DHR;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

class Dash extends JFrame {

    private JLabel welcomeLabel;
    private JButton logoutButton;
    private Image backgroundImage;
    private String username;

    public Dash(String username) {
        this.username = username;

        setTitle("Medicare Hospital - Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 650); // Large, modern frame
        setLocationRelativeTo(null);
        setLayout(null);
        backgroundImage = new ImageIcon(getClass().getResource("img_2.png")).getImage();
        // ✅ Load background image (place bg.png inside src/com/dhr/ui/)


        // ✅ Custom background panel
        JPanel bgPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (backgroundImage != null) {
                    // Draw background image to fit full frame
                    g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
                } else {
                    // Fallback gradient if image not found
                    Graphics2D g2d = (Graphics2D) g;
                    GradientPaint gp = new GradientPaint(0, 0,
                            new Color(0, 180, 255),
                            getWidth(), getHeight(),
                            new Color(0, 255, 180));
                    g2d.setPaint(gp);
                    g2d.fillRect(0, 0, 1000, 650);
                }
            }
        };
        bgPanel.setLayout(null);
        bgPanel.setBounds(0, 0, getWidth(), getHeight());
        add(bgPanel);

        // ✅ Hospital Title
        JLabel title = new JLabel("🏥 Medicare Hospital");
        title.setFont(new Font("Segoe UI Semibold", Font.BOLD, 34));
        title.setForeground(Color.BLACK);
        title.setBounds(340, 60, 400, 50);
        bgPanel.add(title);

        // ✅ Welcome Message
        welcomeLabel = new JLabel("Welcome, " + username + " 👋");
        welcomeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 22));
        welcomeLabel.setForeground(Color.BLACK);
        welcomeLabel.setBounds(50, 20, 400, 40);
        bgPanel.add(welcomeLabel);

        // ✅ Create Buttons
        JButton patientBtn = createGlassButton("👨‍⚕️ Patients");
        JButton doctorBtn = createGlassButton("🩺 Doctors");
        JButton appointmentBtn = createGlassButton("📅 Appointments");
        logoutButton = createGlassButton("🚪 Logout");

        // ✅ Arrange buttons neatly in center
        int startY = 200;
        int spacing = 80;

        patientBtn.setBounds(400, startY, 220, 55);
        doctorBtn.setBounds(400, startY + spacing, 220, 55);
        appointmentBtn.setBounds(400, startY + 2 * spacing, 220, 55);
        logoutButton.setBounds(400, startY + 3 * spacing, 220, 55);

        bgPanel.add(patientBtn);
        bgPanel.add(doctorBtn);
        bgPanel.add(appointmentBtn);
        bgPanel.add(logoutButton);

        // ✅ Button Actions
        patientBtn.addActionListener(e -> {
            dispose();
            new PatientsFrame(username);
        });

        doctorBtn.addActionListener(e -> {
            dispose();
            new DoctorFrame(username);
        });

        appointmentBtn.addActionListener(e -> {
            dispose();
            new AppointmentFrame(username);
        });

        logoutButton.addActionListener(e -> {
            dispose();
            new LOGIN();
        });

        setVisible(true);
    }

    // ✅ Modern "Glass" Button Creator
    private JButton createGlassButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 18));
        btn.setForeground(Color.BLACK);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        btn.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2, true));

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(new Color(255, 255, 255, 40));
                btn.setOpaque(true);
            }

            public void mouseExited(MouseEvent e) {
                btn.setOpaque(false);
            }
        });

        return btn;
    }

    // ✅ Test independently
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Dash("Admin"));
    }
}
