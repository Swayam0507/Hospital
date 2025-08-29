package Hospital_Management;

import DS.Ds_Imple;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Scanner;

public class Doctor_Management {
    Connection connection;
    Scanner scanner;

    public Doctor_Management(Connection conn, Scanner sc) {
        this.connection = conn;
        this.scanner = sc;
    }

    public void run(int doctorId) {
        System.out.println("Doctor ID: " + doctorId + " logged in.");
        try {
            doctorPortal(this.connection, doctorId, this.scanner);
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public void viewDoctors() throws SQLException {
        String sql = "SELECT * FROM doctor";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            System.out.println("=============DOCTOR'S LIST============");
            System.out.println("| ID | DOCTOR'S NAME | SPECIALIZATION |");
            System.out.println("---------------------------------------");
            while (rs.next()) {
                int id = rs.getInt(1);
                String dname = rs.getString(2);
                String dspecialization = rs.getString(3);
                System.out.printf("| %-2s | %-12s | %-14s |\n", id, dname, dspecialization);
                System.out.println("---------------------------------------");
            }
        }
    }

    public void doctorPortal(Connection conn, int doctorId, Scanner scanner) throws SQLException {
        String query = "SELECT a.appointment_id, p.full_name AS patient_name, a.appointment_date, a.appointment_time, a.treatment_status " +
                "FROM appointments a " +
                "JOIN patient p ON a.patient_id = p.patient_id " +
                "WHERE a.doctor_id = ? AND a.status = 'booked'";

        PreparedStatement ps = conn.prepareStatement(query);
        ps.setInt(1, doctorId);
        ResultSet rs = ps.executeQuery();

        System.out.println("Your Appointments:");
        ArrayList<Integer> appointmentIds = new ArrayList<>();
        System.out.println("Total Appointments:  ");
        System.out.println("+----+----------------+------------------+------------------+------------------+");
        System.out.println("| id | patient_name   | appointment_date | appointment_time | treatment_status |");
        System.out.println("+----+----------------+------------------+------------------+------------------+");
        while (rs.next()) {
            int id = rs.getInt("appointment_id");
            appointmentIds.add(id);
            String pname = rs.getString("patient_name");
            String adate = rs.getDate("appointment_date").toString();
            String atime = rs.getTime("appointment_time").toString();
            String tstatus = rs.getString("treatment_status");
            System.out.printf("| %-2s | %-14s | %-16s | %-16s | %-16s |\n", id, pname, adate, atime, tstatus);
            System.out.println("+----+----------------+------------------+------------------+------------------+");
        }

        if (appointmentIds.isEmpty()) {
            System.out.println("No appointments.");
            return;
        }

        System.out.print("Enter Appointment ID to update treatment: ");
        int appointmentId = scanner.nextInt();
        scanner.nextLine();  // flush

        if (!appointmentIds.contains(appointmentId)) {
            System.out.println("Invalid appointment ID.");
            return;
        }

        System.out.print("Enter Treatment Status (done/pending): ");
        String tStatus = scanner.nextLine().trim().toLowerCase();

        if (tStatus.equals("done")) {
            // Mark treatment done and remove appointment (delete)
            Ds_Imple.removeById(appointmentId);
            String deleteQuery = "DELETE FROM appointments WHERE appointment_id = ?";
            PreparedStatement del = conn.prepareStatement(deleteQuery);
            del.setInt(1, appointmentId);
            int rows = del.executeUpdate();
            if (rows > 0) {
                System.out.println("Appointment marked as 'done' and removed.");
            }
        } else if (tStatus.equals("pending")) {
            // Just update treatment_status
            String updateQuery = "UPDATE appointments SET treatment_status = 'pending' WHERE appointment_id = ?";
            PreparedStatement upd = conn.prepareStatement(updateQuery);
            upd.setInt(1, appointmentId);
            upd.executeUpdate();
            System.out.println("Treatment marked as 'pending'.");
        } else {
            System.out.println("Invalid status entered.");
        }
    }
}
