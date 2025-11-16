package DHR;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AppointmentDAO {

    // Add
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
        }
    }

    // Update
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
        }
    }

    // Delete
    public static void deleteAppointment(int id) {
        String sql = "DELETE FROM appointments WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // View All
    public static List<String[]> getAllAppointments() {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT * FROM appointments";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while(rs.next()) {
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
