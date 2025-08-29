package Hospital_Management;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.*;
import java.sql.Date;
import java.util.*;

import DS.Ds_Imple;

public class Patient_Manager {
    private static Connection connection;
    private Scanner scanner;

    public Patient_Manager(Connection connection, Scanner scanner) {
        this.connection = connection;
        this.scanner = scanner;
    }

    static Ds_Imple dsImplementation1 = new Ds_Imple();

    public static void loadData() {
        dsImplementation1.clear();
        String query = "select * from patient";
        try {
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                int id = resultSet.getInt("patient_id");
                String name = resultSet.getString("full_name");
                String disease = resultSet.getString("disease");
                int age = resultSet.getInt("age");
                if (!dsImplementation1.contains(new Patient(id, name, disease, age) {
                })) {
                    dsImplementation1.add(new Patient(id, name, disease, age) {
                    });
                }
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    public void addPatient() {
        System.out.println("Enter Patient Name");
        String name = scanner.nextLine();
        System.out.println("Enter Patient's Disease");
        String disease = scanner.nextLine();
        System.out.println("Enter Patient's Age");
        int age = scanner.nextInt();
        try {
            String query = "INSERT INTO patient(full_name, age, disease) VALUES (?, ?, ?)";
            String query1 = "SELECT*FROM patient";
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setString(1, name);
            preparedStatement.setInt(2, age);
            preparedStatement.setString(3, disease);
            int affectedRows = preparedStatement.executeUpdate();
            if (affectedRows > 0) {
                System.out.println("Patients Added Successfully");
            } else {
                System.out.println("Failed to add Patients");
            }
            ResultSet resultSet = preparedStatement.executeQuery(query1);
            while (resultSet.next()) {
                int id = resultSet.getInt("patient_id");
                String name1 = resultSet.getString("full_name");
                String disease1 = resultSet.getString("disease");
                int age1 = resultSet.getInt("age");
                // CHANGED: use anonymous subclass because Patient is abstract
                if (!dsImplementation1.contains(new Patient(id, name1, disease1, age1) {
                })) {
                    dsImplementation1.add(new Patient(id, name1, disease1, age1) {
                    });
                }
            }
            loadData();
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

    }

    //Print From Database
    public void viewPatient() {
        String query = "select*from patient";
        try {
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            ResultSet resultSet = preparedStatement.executeQuery();
            System.out.println("Total Patients:  ");
            System.out.println("+----+----------------+------------------+------+");
            System.out.println("| ID | Name           | Disease          | age  |");
            System.out.println("+----+----------------+------------------+------+");
            while (resultSet.next()) {
                int id = resultSet.getInt("patient_id");
                int age = resultSet.getInt("age");
                String name = resultSet.getString("full_name");
                String disease = resultSet.getString("disease");
                System.out.printf("| %-2s | %-14s | %-16s | %-4s |\n", id, name, disease, age);
                System.out.println("+----+----------------+------------------+------+");
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    //Print From Linkedlist
    public void viewPatient1() {
        loadData();
        dsImplementation1.display();
    }

    //Delete Patient
    public void deletePatient() {
        System.out.println("Enter Patient Id You Want TO Delete");
        int id = scanner.nextInt();

        String checkAppointments = "SELECT COUNT(*) FROM appointment WHERE patient_id = ?";
        String deletePatient = "DELETE FROM patient WHERE patient_id = ?";

        try (
                PreparedStatement ps = connection.prepareStatement(checkAppointments);
                PreparedStatement psDel = connection.prepareStatement(deletePatient)
        ) {
            // 1) Check appointments
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                // COUNT(*) always returns one row, so call next() exactly once
                if (rs.next()) {
                    int apptCount = rs.getInt(1);
                    if (apptCount > 0) {
                        System.out.println("❌ Cannot delete: Patient has appointments.");
                        return;
                    }
                } else {
                    System.out.println("❌ Unexpected error reading appointment count.");
                    return;
                }
            }
            //2) Safe to delete (no appointments)
            psDel.setInt(1, id);
            int affectedRows = psDel.executeUpdate();
            if (affectedRows > 0) {
                System.out.println(affectedRows + " row(s) deleted successfully");
                loadData();
            } else {
                System.out.println("No patient found for this id");
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        loadData();
    }

    //Reaturn Patient Object
    public static Patient getPatientByName(String nameToFind) {
        Ds_Imple.Node current = dsImplementation1.head;
        while (current != null) {
            if (current.data.getName().equalsIgnoreCase(nameToFind)) {
                return current.data; // return first match
            }
            current = current.next;
        }
        if (current == null) {
            return null;
        }
        return null; // if not found
    }

    //Sorting Patient By Age
    public void sortPatient() {
        loadData();
        ArrayList<Patient> list2 = new ArrayList<>();
        Ds_Imple.Node current = dsImplementation1.head;
        while (current != null) {
            Patient p = current.data;
            list2.add(new Patient(p.id, p.name, p.disease, p.age) {
            });
            current = current.next;
        }
        Collections.sort(list2, Comparator.comparing(Patient::getAge).reversed());
        loadData();
        System.out.println("=============== PATIENT TABLE ===================");
        System.out.println("| ID   | Name           | Disease        | Age  |");
        System.out.println("-------------------------------------------------");

        for (Patient p : list2) {
            System.out.println(p.toTableRow());
        }
        System.out.println("------------------------------------------------");
    }

    //Update patient Details
    public void update() {
        System.out.println("Press 1 For Update Name");
        System.out.println("Press 2 For Update Age");
        System.out.println("Press 3 For Update Disease");
        int choice = scanner.nextInt();
        switch (choice) {
            case 1:
                System.out.println("Enter User Id:");
                int id = scanner.nextInt();
                scanner.nextLine();
                System.out.println("Enter New Name:");
                String name = scanner.nextLine();
                String query = "UPDATE patient SET full_name = ? WHERE patient_id = ?";
                try {
                    PreparedStatement ps = connection.prepareStatement(query);
                    ps.setString(1, name);
                    ps.setInt(2, id);
                    ps.executeUpdate();
                    boolean found = false;
                    Ds_Imple.Node current = dsImplementation1.head;

                    while (current != null) {
                        if (current.data.getId() == id) {
                            current.data.setName(name);
                            found = true;
                            System.out.println("Patient's Name updated successfully.");
                            break;
                        }
                        current = current.next;
                    }
                    if (!found) {
                        System.out.println("Patient not found.");
                    }

                } catch (SQLException e) {
                    System.out.println("Error: " + e.getMessage());
                }
                break;
            case 2:
                System.out.println("Enter User Id:");
                int id1 = scanner.nextInt();
                System.out.println("Enter New Age:");
                int age = scanner.nextInt();
                String query1 = "UPDATE patient SET age = ? WHERE patient_id = ?";
                try {
                    PreparedStatement pstmt = connection.prepareStatement(query1);
                    pstmt.setInt(1, age);
                    pstmt.setInt(2, id1);
                    pstmt.executeUpdate();
                    boolean found = false;
                    Ds_Imple.Node current = dsImplementation1.head;

                    while (current != null) {
                        if (current.data.getId() == id1) {
                            current.data.setAge(age); // update age
                            found = true;
                            System.out.println("Patient age updated successfully.");
                            break;
                        }
                        current = current.next;
                    }

                    if (!found) {
                        System.out.println("Patient not found.");
                    }

                } catch (SQLException e) {
                    System.out.println("Error: " + e.getMessage());
                }
                break;

            case 3:
                System.out.println("Enter User Id:");
                int id2 = scanner.nextInt();
                scanner.nextLine();
                System.out.println("Enter New Disease:");
                String disease = scanner.nextLine();
                String query2 = "UPDATE patient SET disease = ? WHERE patient_id = ?";
                try {
                    PreparedStatement ps = connection.prepareStatement(query2);
                    ps.setString(1, disease);
                    ps.setInt(2, id2);
                    ps.executeUpdate();
                    boolean found = false;
                    Ds_Imple.Node current = dsImplementation1.head;

                    while (current != null) {
                        if (current.data.getId() == id2) {
                            current.data.setDisease(disease); // update disease
                            found = true;
                            System.out.println("Patient's Disease updated successfully.");
                            break;
                        }
                        current = current.next;
                    }

                    if (!found) {
                        System.out.println("Patient not found.");
                    }

                } catch (SQLException e) {
                    System.out.println("Error: " + e.getMessage());
                }
                break;
            default:
                System.out.println("Enter Valid Numbers");
                break;
        }
    }

    public void printToFile() {
        loadData();
        // Write patient data
        try {
            File file = new File("Patient_File.txt");
            BufferedWriter writer = new BufferedWriter(new FileWriter(file));

            writer.write("=============== PATIENT TABLE ===================\n");
            writer.write("| ID   | Name           | Disease        | Age  |\n");
            writer.write("-------------------------------------------------\n");

            Ds_Imple.Node current = dsImplementation1.head;
            while (current != null) {
                writer.write(current.data.toTableRow() + "\n");
                current = current.next;
            }

            writer.write("-------------------------------------------------\n");
            writer.close();

            System.out.println("✅ Patient data written to Patient_File.txt");

        } catch (IOException e) {
            System.out.println("❌ Error writing to Patient_File.txt");
            e.printStackTrace();
        }

        // Write appointment data
        try {
            File file1 = new File("Appointment.txt");
            BufferedWriter writer1 = new BufferedWriter(new FileWriter(file1));

            String query1 = "SELECT " +
                    "a.appointment_id, " +
                    "p.full_name AS patient_name, " +
                    "d.full_name AS doctor_name, " +
                    "d.specialization, " +
                    "a.appointment_date, " +
                    "a.appointment_time, " +
                    "a.treatment_status, " +
                    "a.status " +
                    "FROM appointments a " +
                    "JOIN patient p ON a.patient_id = p.patient_id " +
                    "JOIN doctor d ON a.doctor_id = d.doctor_id " +
                    "ORDER BY a.appointment_date, a.appointment_time";

            PreparedStatement ps1 = connection.prepareStatement(query1);
            ResultSet resultSet1 = ps1.executeQuery();

            writer1.write("Total Appointments:\n");
            writer1.write("+----+--------------+--------------------+--------------------+------------------+------------------+-----------+\n");
            writer1.write("| ID | Patient_name | Doctor_name        | Specialization     | Appointment_Date | Appointment_Time | Status    |\n");
            writer1.write("+----+--------------+--------------------+--------------------+------------------+------------------+-----------+\n");

            while (resultSet1.next()) {
                int id1 = resultSet1.getInt("appointment_id");
                String pname1 = resultSet1.getString("patient_name");
                String dname1 = resultSet1.getString("doctor_name");
                String specialization1 = resultSet1.getString("specialization");
                String adate1 = resultSet1.getDate("appointment_date").toString();
                String atime1 = resultSet1.getTime("appointment_time").toString();
                String status1 = resultSet1.getString("status");

                String line = String.format("| %-2d | %-12s | %-18s | %-18s | %-16s | %-16s | %-9s |\n",
                        id1, pname1, dname1, specialization1, adate1, atime1, status1);
                writer1.write(line);
                writer1.write("+----+--------------+--------------------+--------------------+------------------+------------------+-----------+\n");
            }

            writer1.close();
            System.out.println("✅ Appointment data written to Appointment.txt");

        } catch (Exception e) {
            System.out.println("❌ Error writing to Appointment.txt");
            e.printStackTrace();
        }
    }

    public void viewAppointment() {
        String query = "SELECT \n" +
                "    a.appointment_id,\n" +
                "    p.full_name AS patient_name,\n" +
                "    d.full_name AS doctor_name,\n" +
                "    d.specialization,\n" +
                "    a.appointment_date,\n" +
                "    a.appointment_time,\n" +
                "    a.treatment_status,\n" +
                "    a.status\n" +
                "FROM appointments a\n" +
                "JOIN patient p ON a.patient_id = p.patient_id\n" +
                "JOIN doctor d ON a.doctor_id = d.doctor_id\n" +
                "ORDER BY a.appointment_date, a.appointment_time;";

        try {
            PreparedStatement ps = connection.prepareStatement(query);
            ResultSet resultSet = ps.executeQuery();
            System.out.println("Total Appointments:  ");
            System.out.println("+----+--------------+--------------------+--------------------+------------------+------------------+-----------+");
            System.out.println("| ID | Patient_name | Doctor_name        | specialization     | appointment_date | appointment_time | status    |");
            System.out.println("+----+--------------+--------------------+--------------------+------------------+------------------+-----------+");
            while (resultSet.next()) {
                int id = resultSet.getInt("appointment_id");
                String pname = resultSet.getString("patient_name");
                String dname = resultSet.getString("doctor_name");
                String specialization = resultSet.getString("specialization");
                String adate = resultSet.getDate("appointment_date").toString();
                String atime = resultSet.getTime("appointment_time").toString();
                String status = resultSet.getString("status");
                System.out.printf("| %-2s | %-12s | %-18s | %-18s | %-16s | %-16s | %-9s |\n"
                        , id, pname, dname, specialization, adate, atime, status);
                System.out.println("+----+--------------+--------------------+--------------------+------------------+------------------+-----------+");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void bookAppointment() {
        String query = "SELECT * FROM doctor";
        try {
            PreparedStatement ps = connection.prepareStatement(query);
            ResultSet rs = ps.executeQuery();
            System.out.println("Total Doctors:  ");
            System.out.println("+----+--------------------+--------------------+");
            System.out.println("| ID | full_name          | specialization     |");
            System.out.println("+----+--------------------+--------------------+");
            while (rs.next()) {
                int id = rs.getInt("doctor_id");
                String name = rs.getString("full_name");
                String specialization = rs.getString("specialization");
                System.out.printf("| %-2s | %-18s | %-18s |\n", id, name, specialization);
                System.out.println("+----+--------------------+--------------------+");
            }
            System.out.print("Enter Patient ID: ");
            int pid = scanner.nextInt();
            System.out.print("Enter Doctors ID: ");
            int did = scanner.nextInt();
            scanner.nextLine();
            System.out.print("Enter Appointment Date(YYYY-MM-DD): ");
            String date = scanner.nextLine();
            System.out.print("Enter Appointment Time(HH:MM:SS): ");
            String time = scanner.nextLine();
            String query1 = "INSERT INTO appointments (patient_id, doctor_id, appointment_date, appointment_time) VALUES(?,?,?,?)";
            PreparedStatement ps1 = connection.prepareStatement(query1);
            ps1.setInt(1, pid);
            ps1.setInt(2, did);
            ps1.setDate(3, Date.valueOf(date));
            ps1.setTime(4, Time.valueOf(time));
            int i = ps1.executeUpdate();
            if (i > 0) {
                System.out.println("Appointment Booked Successfully");
            } else {
                System.out.println("Error!!");
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
}
