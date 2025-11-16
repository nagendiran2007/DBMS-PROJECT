package DHR;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class DoctorFrame extends JFrame {
    private String username;
    private JTextField nameField, specField, contactField, emailField, expField;
    private JTable table;
    private DefaultTableModel model;
    private Image backgroundImage;

    public DoctorFrame(String username) {
        this.username = username;

        setTitle("Digital Health Record - Doctor Management");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setLayout(null);

        // ✅ Load background image (same style as PatientsFrame)
        backgroundImage = new ImageIcon(getClass().getResource("img_1.png")).getImage();

        // ✅ Background panel
        JPanel bgPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (backgroundImage != null)
                    g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
                else {
                    g.setColor(new Color(20, 20, 20));
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };
        bgPanel.setLayout(null);
        bgPanel.setBounds(0, 0, getWidth(), getHeight());
        add(bgPanel);

        // ✅ Header
        JLabel header = new JLabel("👨‍⚕ Doctor Management", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 28));
        header.setForeground(Color.WHITE);
        header.setBounds(0, 20, getWidth(), 40);
        bgPanel.add(header);

        // ✅ Logged-in user label
        JLabel userLabel = new JLabel("Logged in as: " + username);
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        userLabel.setForeground(Color.WHITE);
        userLabel.setBounds(20, 20, 250, 30);
        bgPanel.add(userLabel);

        // ✅ Form section (Left side)
        int startY = 100;
        String[] labels = {"Name:", "Specialization:", "Contact:", "Email:", "Experience:"};
        JTextField[] fields = new JTextField[5];

        for (int i = 0; i < labels.length; i++) {
            JLabel lbl = new JLabel(labels[i]);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
            lbl.setForeground(Color.WHITE);
            lbl.setBounds(60, startY + (i * 45), 120, 25);
            bgPanel.add(lbl);

            JTextField tf = new JTextField();
            tf.setBounds(180, startY + (i * 45), 180, 30);
            tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            tf.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
            bgPanel.add(tf);
            fields[i] = tf;
        }

        nameField = fields[0];
        specField = fields[1];
        contactField = fields[2];
        emailField = fields[3];
        expField = fields[4];

        // ✅ Buttons section (Bottom) - FIXED with custom painting
        JButton insertBtn = createButton("➕ Insert", new Color(0, 180, 0));
        JButton updateBtn = createButton("✏ Update", new Color(255, 140, 0));
        JButton deleteBtn = createButton("🗑 Delete", new Color(255, 60, 60));
        JButton backBtn = createButton("⬅ Back to Dashboard", new Color(0, 120, 255));

        int bx = 150;
        int by = 400;
        int gap = 160;

        insertBtn.setBounds(bx, by, 130, 45);
        updateBtn.setBounds(bx + gap, by, 130, 45);
        deleteBtn.setBounds(bx + gap * 2, by, 130, 45);
        backBtn.setBounds(bx + gap * 3, by, 180, 45);

        bgPanel.add(insertBtn);
        bgPanel.add(updateBtn);
        bgPanel.add(deleteBtn);
        bgPanel.add(backBtn);

        // ✅ Table (Right side)
        model = new DefaultTableModel(new String[]{"ID", "Name", "Specialization", "Contact", "Email", "Experience"}, 0);
        table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(25);
        table.setSelectionBackground(new Color(0, 120, 215));
        table.setGridColor(Color.BLACK);
        table.setForeground(Color.BLACK);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBounds(400, 100, 560, 250);
        bgPanel.add(scroll);

        // ✅ Table row click to populate fields
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row != -1) {
                    nameField.setText(model.getValueAt(row, 1).toString());
                    specField.setText(model.getValueAt(row, 2).toString());
                    contactField.setText(model.getValueAt(row, 3).toString());
                    emailField.setText(model.getValueAt(row, 4).toString());
                    expField.setText(model.getValueAt(row, 5).toString());
                }
            }
        });

        // ✅ Button actions
        insertBtn.addActionListener(e -> addDoctor());
        updateBtn.addActionListener(e -> updateDoctor());
        deleteBtn.addActionListener(e -> deleteDoctor());
        backBtn.addActionListener(e -> {
            dispose();
            SwingUtilities.invokeLater(() -> new Dash(username));
        });

        // ✅ Load doctors initially
        loadDoctors();

        // ✅ Force UI refresh
        SwingUtilities.invokeLater(() -> {
            revalidate();
            repaint();
        });

        setVisible(true);
    }

    // ===== FIXED: Custom painted button to bypass Look and Feel =====
    private JButton createButton(String text, Color color) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Check hover state
                Boolean hover = (Boolean) getClientProperty("hover");
                boolean isHovered = (hover != null && hover);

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

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.putClientProperty("hover", true);
                btn.repaint();
            }
            public void mouseExited(MouseEvent e) {
                btn.putClientProperty("hover", false);
                btn.repaint();
            }
        });

        return btn;
    }

    // --- CRUD Operations ---
    private void addDoctor() {
        String name = nameField.getText().trim();
        String spec = specField.getText().trim();
        String contact = contactField.getText().trim();
        String email = emailField.getText().trim();
        String exp = expField.getText().trim();

        if (name.isEmpty() || spec.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all required fields!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sql = "INSERT INTO doctors (name, specialization, contact, email, experience) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, name);
            pst.setString(2, spec);
            pst.setString(3, contact);
            pst.setString(4, email);
            pst.setInt(5, exp.isEmpty() ? 0 : Integer.parseInt(exp));
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "✅ Doctor added successfully!");
            clearFields();
            loadDoctors();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateDoctor() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a doctor to update!");
            return;
        }
        int id = (int) model.getValueAt(row, 0);
        String sql = "UPDATE doctors SET name=?, specialization=?, contact=?, email=?, experience=? WHERE doctor_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, nameField.getText());
            pst.setString(2, specField.getText());
            pst.setString(3, contactField.getText());
            pst.setString(4, emailField.getText());
            pst.setInt(5, Integer.parseInt(expField.getText()));
            pst.setInt(6, id);
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "✅ Doctor updated!");
            clearFields();
            loadDoctors();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteDoctor() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a doctor to delete!");
            return;
        }
        int id = (int) model.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure to delete this doctor?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            String sql = "DELETE FROM doctors WHERE doctor_id=?";
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement pst = con.prepareStatement(sql)) {
                pst.setInt(1, id);
                pst.executeUpdate();
                JOptionPane.showMessageDialog(this, "🗑 Doctor deleted!");
                clearFields();
                loadDoctors();
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void loadDoctors() {
        model.setRowCount(0);
        String sql = "SELECT * FROM doctors";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("doctor_id"),
                        rs.getString("name"),
                        rs.getString("specialization"),
                        rs.getString("contact"),
                        rs.getString("email"),
                        rs.getInt("experience")
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void clearFields() {
        nameField.setText("");
        specField.setText("");
        contactField.setText("");
        emailField.setText("");
        expField.setText("");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new DoctorFrame("Admin"));
    }
}