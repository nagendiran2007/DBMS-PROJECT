package DHR;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

class PatientsFrame extends JFrame {

    private String username;
    private JTextField nameField, ageField, genderField, contactField, diseaseField;
    private JTable table;
    private DefaultTableModel model;
    private Image backgroundImage;

    public PatientsFrame(String username) {
        this.username = username;

        setTitle("Digital Health Record - Patients");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setLayout(null);

        // Load background image
        backgroundImage = new ImageIcon(getClass().getResource("img_3.png")).getImage();

        // Background panel
        JPanel bgPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (backgroundImage != null)
                    g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
                else {
                    g.setColor(new Color(25, 25, 25));
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };
        bgPanel.setLayout(null);
        bgPanel.setBounds(0, 0, getWidth(), getHeight());
        add(bgPanel);

        // Header
        JLabel header = new JLabel("🧍 Patient Management", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 28));
        header.setForeground(Color.BLACK);
        header.setBounds(0, 20, getWidth(), 40);
        bgPanel.add(header);

        // Logged-in user label
        JLabel userLabel = new JLabel("Logged in as: " + username);
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        userLabel.setForeground(Color.BLACK);
        userLabel.setBounds(20, 20, 250, 30);
        bgPanel.add(userLabel);

        // Form section (Left side)
        int startY = 100;
        String[] labels = {"Name:", "Age:", "Gender:", "Contact:", "Disease:"};
        JTextField[] fields = new JTextField[5];

        for (int i = 0; i < labels.length; i++) {
            JLabel lbl = new JLabel(labels[i]);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
            lbl.setForeground(Color.BLACK);
            lbl.setBounds(60, startY + (i * 45), 100, 25);
            bgPanel.add(lbl);

            JTextField tf = new JTextField();
            tf.setBounds(160, startY + (i * 45), 180, 30);
            tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            tf.setBorder(BorderFactory.createLineBorder(new Color(0, 0, 0)));
            bgPanel.add(tf);
            fields[i] = tf;
        }

        nameField = fields[0];
        ageField = fields[1];
        genderField = fields[2];
        contactField = fields[3];
        diseaseField = fields[4];

        // Buttons section (Bottom) - FIXED with custom painting
        JButton insertBtn = createButton("➕ Insert", new Color(0, 180, 0));
        JButton updateBtn = createButton("✏ Update", new Color(255, 140, 0));
        JButton deleteBtn = createButton("🗑 Delete", new Color(255, 60, 60));
        JButton backBtn = createButton("⬅ Back Dashboard", new Color(255, 0, 0));

        int bx = 150;
        int by = 400;
        int gap = 160;

        insertBtn.setBounds(bx, by, 130, 45);
        updateBtn.setBounds(bx + gap, by, 130, 45);
        deleteBtn.setBounds(bx + gap * 2, by, 130, 45);
        backBtn.setBounds(bx + gap * 3, by, 150, 45);

        bgPanel.add(insertBtn);
        bgPanel.add(updateBtn);
        bgPanel.add(deleteBtn);
        bgPanel.add(backBtn);

        // Table for patients (Right side)
        model = new DefaultTableModel(new String[]{"ID", "Name", "Age", "Gender", "Contact", "Disease"}, 0);
        table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(25);
        table.setSelectionBackground(new Color(0, 120, 215));
        table.setGridColor(new Color(0, 0, 0));

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBounds(400, 100, 560, 250);
        bgPanel.add(scroll);

        // ✅ Table row click to populate fields
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row != -1) {
                    nameField.setText(model.getValueAt(row, 1).toString());
                    ageField.setText(model.getValueAt(row, 2).toString());
                    genderField.setText(model.getValueAt(row, 3).toString());
                    contactField.setText(model.getValueAt(row, 4).toString());
                    diseaseField.setText(model.getValueAt(row, 5).toString());
                }
            }
        });

        // Button actions
        insertBtn.addActionListener(e -> addPatient());
        updateBtn.addActionListener(e -> updatePatient());
        deleteBtn.addActionListener(e -> deletePatient());
        backBtn.addActionListener(e -> {
            dispose();
            SwingUtilities.invokeLater(() -> new Dash(username));
        });

        // Load initial data
        loadPatients();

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

    // --- CRUD Methods ---
    private void addPatient() {
        String name = nameField.getText().trim();
        String age = ageField.getText().trim();
        String gender = genderField.getText().trim();
        String contact = contactField.getText().trim();
        String disease = diseaseField.getText().trim();

        if (name.isEmpty() || age.isEmpty() || gender.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill required fields!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sql = "INSERT INTO patients (name, age, gender, contact, disease) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, name);
            pst.setInt(2, Integer.parseInt(age));
            pst.setString(3, gender);
            pst.setString(4, contact);
            pst.setString(5, disease);
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "✅ Patient added successfully!");
            clearFields();
            loadPatients();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updatePatient() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a patient to update!");
            return;
        }
        int id = (int) model.getValueAt(row, 0);
        String sql = "UPDATE patients SET name=?, age=?, gender=?, contact=?, disease=? WHERE patient_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, nameField.getText());
            pst.setInt(2, Integer.parseInt(ageField.getText()));
            pst.setString(3, genderField.getText());
            pst.setString(4, contactField.getText());
            pst.setString(5, diseaseField.getText());
            pst.setInt(6, id);
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "✅ Patient updated!");
            clearFields();
            loadPatients();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deletePatient() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a patient to delete!");
            return;
        }
        int id = (int) model.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure to delete this patient?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            String sql = "DELETE FROM patients WHERE patient_id=?";
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement pst = con.prepareStatement(sql)) {
                pst.setInt(1, id);
                pst.executeUpdate();
                JOptionPane.showMessageDialog(this, "🗑️ Patient deleted!");
                clearFields();
                loadPatients();
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void loadPatients() {
        model.setRowCount(0);
        String sql = "SELECT * FROM patients";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("patient_id"),
                        rs.getString("name"),
                        rs.getInt("age"),
                        rs.getString("gender"),
                        rs.getString("contact"),
                        rs.getString("disease")
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void clearFields() {
        nameField.setText("");
        ageField.setText("");
        genderField.setText("");
        contactField.setText("");
        diseaseField.setText("");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PatientsFrame("Admin"));
    }
}