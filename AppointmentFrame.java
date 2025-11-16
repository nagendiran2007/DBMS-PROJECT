
package DHR;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AppointmentFrame extends JFrame {

    private JTextField patientField, doctorField, dateField, timeField;
    private JTextArea reasonArea;
    private JButton addBtn, updateBtn, deleteBtn, viewBtn, backBtn;
    private JTable appointmentTable;
    private DefaultTableModel tableModel;
    private String username;

    // ✅ Constructor
    public AppointmentFrame(String username) {
        this.username = username;

        setTitle("Digital Health Record - Appointment Management");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 700);
        setLocationRelativeTo(null);
        setResizable(false);

        // === Custom Background Panel ===
        BackgroundPanel background = new BackgroundPanel("img_4.png");
        setContentPane(background);

        // === Transparent Overlay Panel ===
        JPanel panel = new JPanel();
        panel.setBounds(80, 70, 780, 550);
        panel.setBackground(new Color(255, 255, 255, 190)); // white with transparency
        panel.setLayout(null);
        background.add(panel);

        // === Title ===
        JLabel title = new JLabel("📅 Appointment Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(new Color(30, 30, 30));
        title.setBounds(220, 20, 400, 40);
        panel.add(title);

        // === Form Fields ===
        patientField = createField(panel, "Patient Name:", 80, 90);
        doctorField = createField(panel, "Doctor Name:", 80, 140);
        dateField = createField(panel, "Date (YYYY-MM-DD):", 80, 190);
        timeField = createField(panel, "Time (e.g. 10:30 AM):", 80, 240);

        JLabel reasonLbl = new JLabel("Reason / Description:");
        reasonLbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
        reasonLbl.setBounds(80, 290, 180, 25);
        panel.add(reasonLbl);

        reasonArea = new JTextArea();
        reasonArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        reasonArea.setLineWrap(true);
        reasonArea.setWrapStyleWord(true);
        JScrollPane reasonScroll = new JScrollPane(reasonArea);
        reasonScroll.setBounds(250, 290, 400, 70);
        panel.add(reasonScroll);

        // === Buttons ===
        addBtn = createButton("➕ Add", new Color(46, 204, 113));
        updateBtn = createButton("✏️ Update", new Color(241, 196, 15));
        deleteBtn = createButton("❌ Delete", new Color(231, 76, 60));
        viewBtn = createButton("📋 View All", new Color(52, 152, 219));
        backBtn = createButton("⬅ Back", new Color(155, 89, 182));

        JPanel btnPanel = new JPanel(new GridLayout(1, 5, 15, 0));
        btnPanel.setBounds(60, 380, 660, 45);
        btnPanel.setOpaque(false);
        btnPanel.add(addBtn);
        btnPanel.add(updateBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(viewBtn);
        btnPanel.add(backBtn);
        panel.add(btnPanel);

        // === Table ===
        String[] columns = {"ID", "Patient", "Doctor", "Date", "Time", "Reason"};
        tableModel = new DefaultTableModel(columns, 0);
        appointmentTable = new JTable(tableModel);
        appointmentTable.setRowHeight(25);
        appointmentTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        appointmentTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        appointmentTable.setGridColor(Color.BLACK);
        JScrollPane scroll = new JScrollPane(appointmentTable);
        scroll.setBounds(30, 440, 720, 100);
        panel.add(scroll);

        // === Button Actions ===
        backBtn.addActionListener(e -> {
            dispose();
            SwingUtilities.invokeLater(() -> new Dash(username));
        });

        addBtn.addActionListener(e -> addAppointment());
        updateBtn.addActionListener(e -> updateAppointment());
        deleteBtn.addActionListener(e -> deleteAppointment());
        viewBtn.addActionListener(e -> loadAppointments());

        // === Table Row Click ===
        appointmentTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = appointmentTable.getSelectedRow();
                if (row != -1) {
                    patientField.setText(tableModel.getValueAt(row, 1).toString());
                    doctorField.setText(tableModel.getValueAt(row, 2).toString());
                    dateField.setText(tableModel.getValueAt(row, 3).toString());
                    timeField.setText(tableModel.getValueAt(row, 4).toString());
                    reasonArea.setText(tableModel.getValueAt(row, 5).toString());
                }
            }
        });

        loadAppointments();

        // ✅ Force UI update
        SwingUtilities.invokeLater(() -> {
            revalidate();
            repaint();
        });

        setVisible(true);
    }

    // ===== Helper for Fields =====
    private JTextField createField(JPanel parent, String label, int x, int y) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lbl.setBounds(x, y, 180, 25);
        JTextField field = new JTextField();
        field.setBounds(x + 170, y, 400, 30);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createLineBorder(new Color(180, 180, 180)));
        parent.add(lbl);
        parent.add(field);
        return field;
    }

    // ===== Helper for Buttons - FULLY CUSTOM PAINTED =====
    private JButton createButton(String text, Color color) {
        JButton btn = new JButton(text) {
            private boolean isHovered = false;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Draw background
                if (isHovered) {
                    g2.setColor(color.darker());
                } else {
                    g2.setColor(color);
                }
                g2.fillRect(0, 0, getWidth(), getHeight());

                // Draw border
                g2.setColor(color.darker().darker());
                g2.setStroke(new BasicStroke(2));
                g2.drawRect(1, 1, getWidth()-2, getHeight()-2);

                // Draw text
                g2.setColor(Color.WHITE);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();
                g2.drawString(getText(), x, y);

                g2.dispose();
            }
        };

        btn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(120, 45));

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                ((JButton)e.getSource()).putClientProperty("hover", true);
                btn.repaint();
            }
            public void mouseExited(MouseEvent e) {
                ((JButton)e.getSource()).putClientProperty("hover", false);
                btn.repaint();
            }
        });

        // Use client property for hover state
        btn.addMouseMotionListener(new MouseAdapter() {
            public void mouseMoved(MouseEvent e) {
                JButton source = (JButton) e.getSource();
                Boolean hover = (Boolean) source.getClientProperty("hover");
                if (hover == null || !hover) {
                    source.putClientProperty("hover", true);
                    ((JButton) source).repaint();
                }
            }
        });

        return btn;
    }

    // ===== CRUD Logic =====
    private void addAppointment() {
        String patient = patientField.getText();
        String doctor = doctorField.getText();
        String date = dateField.getText();
        String time = timeField.getText();
        String reason = reasonArea.getText();

        if (patient.isEmpty() || doctor.isEmpty() || date.isEmpty() || time.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields!");
            return;
        }

        AppointmentDAO.addAppointment(patient, doctor, date, time, reason);
        JOptionPane.showMessageDialog(this, "Appointment added successfully!");
        clearFields();
        loadAppointments();
    }

    private void updateAppointment() {
        int row = appointmentTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an appointment to update!");
            return;
        }
        int id = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        AppointmentDAO.updateAppointment(id, patientField.getText(), doctorField.getText(),
                dateField.getText(), timeField.getText(), reasonArea.getText());
        JOptionPane.showMessageDialog(this, "Appointment updated successfully!");
        clearFields();
        loadAppointments();
    }

    private void deleteAppointment() {
        int row = appointmentTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an appointment to delete!");
            return;
        }
        int id = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        AppointmentDAO.deleteAppointment(id);
        JOptionPane.showMessageDialog(this, "Appointment deleted!");
        clearFields();
        loadAppointments();
    }

    private void loadAppointments() {
        tableModel.setRowCount(0);
        List<String[]> data = AppointmentDAO.getAllAppointments();
        for (String[] row : data) {
            tableModel.addRow(row);
        }
    }

    private void clearFields() {
        patientField.setText("");
        doctorField.setText("");
        dateField.setText("");
        timeField.setText("");
        reasonArea.setText("");
    }

    // ===== Database DAO =====
    static class AppointmentDAO {
        public static void addAppointment(String patient, String doctor, String date, String time, String reason) {
            String sql = "INSERT INTO appointments(patient, doctor, date, time, reason) VALUES(?,?,?,?,?)";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, patient);
                ps.setString(2, doctor);
                ps.setString(3, date);
                ps.setString(4, time);
                ps.setString(5, reason);
                ps.executeUpdate();
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, "Error adding appointment: " + e.getMessage());
            }
        }

        public static void updateAppointment(int id, String patient, String doctor, String date, String time, String reason) {
            String sql = "UPDATE appointments SET patient=?, doctor=?, date=?, time=?, reason=? WHERE id=?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, patient);
                ps.setString(2, doctor);
                ps.setString(3, date);
                ps.setString(4, time);
                ps.setString(5, reason);
                ps.setInt(6, id);
                ps.executeUpdate();
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, "Error updating appointment: " + e.getMessage());
            }
        }

        public static void deleteAppointment(int id) {
            String sql = "DELETE FROM appointments WHERE id=?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                ps.executeUpdate();
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, "Error deleting appointment: " + e.getMessage());
            }
        }

        public static List<String[]> getAllAppointments() {
            List<String[]> list = new ArrayList<>();
            String sql = "SELECT * FROM appointments";
            try (Connection conn = DBConnection.getConnection();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                while (rs.next()) {
                    String[] row = new String[6];
                    row[0] = String.valueOf(rs.getInt("id"));
                    row[1] = rs.getString("patient");
                    row[2] = rs.getString("doctor");
                    row[3] = rs.getString("date");
                    row[4] = rs.getString("time");
                    row[5] = rs.getString("reason");
                    list.add(row);
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            return list;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AppointmentFrame("Admin"));
    }
}

// ✅ Fixed BackgroundPanel (loads image correctly from any location)
class BackgroundPanel extends JPanel {
    private Image backgroundImage;

    public BackgroundPanel(String imagePath) {
        try {
            // 1️⃣ Try to load from inside the JAR/classpath
            java.net.URL imgURL = getClass().getResource("/DHR/" + imagePath);
            if (imgURL != null) {
                backgroundImage = new ImageIcon(imgURL).getImage();
            } else {
                // 2️⃣ Try from filesystem (IDE run)
                java.io.File file = new java.io.File("src/DHR/" + imagePath);
                if (file.exists()) {
                    backgroundImage = new ImageIcon(file.getAbsolutePath()).getImage();
                } else {
                    System.out.println("⚠️ Image not found: " + imagePath);
                }
            }
        } catch (Exception e) {
            System.out.println("⚠️ Error loading image: " + e.getMessage());
        }

        setLayout(null);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (backgroundImage != null)
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
    }
}