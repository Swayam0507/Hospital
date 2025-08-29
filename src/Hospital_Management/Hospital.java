package Hospital_Management;

import Registration.Patient_Login;

import java.sql.SQLException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.InputMismatchException;
import java.util.Scanner;

import static Hospital_Management.Patient_Manager.*;
import static Registration.Patient_Login.*;

public class Hospital {
    public static void main(String[] args) throws Exception {
        String url = "jdbc:mysql://localhost:3306/hospital";
        String username = "root";
        String password = "Swayam@9728#";
        Scanner sc = new Scanner(System.in);
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }

        try {
            Connection connection = DriverManager.getConnection(url, username, password);
            System.out.println("Connection Successfully");
            Patient_Manager patientManager = new Patient_Manager(connection, sc);
            Doctor_Management doctorManagement = new Doctor_Management(connection, sc);
            System.out.println("1. Login (Admin/Doctors)");
            System.out.println("2. Register (Only Admin)");
            System.out.print("Enter choice: ");
            try {
                int choice1 = sc.nextInt();
                sc.nextLine(); // clear the newline

                switch (choice1) {
                    case 1:
                        Patient_Login.LoginResult loginResult = loginpatient(sc); // call login
                        if (loginResult.success) {
                            if ("admin".equalsIgnoreCase(loginResult.role)) {
                                showAdminMenu(patientManager, doctorManagement, sc); // You can define this method separately
                            } else if ("doctor".equalsIgnoreCase(loginResult.role)) {
                                doctorManagement.run(loginResult.userId); // doctor menu
                            } else {
                                System.out.println("❌ Unknown role.");
                            }
                        } else {
                            System.out.println("❌ Login failed.");
                            return;
                        }
                        break;

                    case 2:
                        boolean registered = registerPatient(sc); // call register
                        if (registered) {
                            System.out.println("Registered successfully.");
                        } else {
                            System.out.println("❌ Registration failed.");
                        }
                        return;

                    default:
                        System.out.println("Invalid choice.");
                        return;
                }
            } catch (InputMismatchException e) {
                System.out.println("❌ Please enter a valid number.");
                return;
            }

            patientManager.loadData();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void showAdminMenu(Patient_Manager patientManager, Doctor_Management doctorManagement, Scanner sc) throws SQLException {
        boolean running = true;

        while (running) {
            System.out.println("\n======= Admin Menu =======");
            System.out.println("1. Manage Patients");
            System.out.println("2. View Doctor List");
            System.out.println("3. View Appointments");
            System.out.println("4. Print Patient Data to File");
            System.out.println("5. Logout / Exit");
            System.out.print("Enter your choice: ");

            int choice;
            try {
                choice = sc.nextInt();
                sc.nextLine(); // flush
            } catch (InputMismatchException e) {
                System.out.println("❌ Invalid input! Enter numeric choice.");
                sc.nextLine(); // discard wrong input
                continue;
            }

            switch (choice) {
                case 1:
                    showPatientSubMenu(patientManager, sc);
                    break;
                case 2:
                    doctorManagement.viewDoctors();
                    break;
                case 3:
                    patientManager.viewAppointment();
                    break;
                case 4:
                    patientManager.printToFile();
                    break;
                case 5:
                    System.out.println("✅ Logging out...");
                    running = false;
                    break;
                default:
                    System.out.println("❌ Please enter a valid option.");
            }
        }
    }

    public static void showPatientSubMenu(Patient_Manager patientManager, Scanner sc) {
        boolean back = false;

        while (!back) {
            System.out.println("\n------ Manage Patients ------");
            System.out.println("1. Add Patient");
            System.out.println("2. View Patients");
            System.out.println("3. Update Patient");
            System.out.println("4. Delete Patient");
            System.out.println("5. Search by Name");
            System.out.println("6. Sort by Age");
            System.out.println("7. Book Appointment");
            System.out.println("8. Back to Admin Menu");
            System.out.print("Enter your choice: ");

            int choice;
            try {
                choice = sc.nextInt();
                sc.nextLine(); // flush
            } catch (InputMismatchException e) {
                System.out.println("❌ Invalid input! Enter numeric choice.");
                sc.nextLine(); // discard
                continue;
            }

            switch (choice) {
                case 1:
                    patientManager.addPatient();
                    break;
                case 2:
                    patientManager.viewPatient1();
                    break;
                case 3:
                    patientManager.update();
                    break;
                case 4:
                    patientManager.deletePatient();
                    break;
                case 5:
                    System.out.print("Enter name: ");
                    String name = sc.nextLine();
                    Patient p = getPatientByName(name);
                    if (p != null) {
                        System.out.println("Found: " + p.getName() + " | " + p.getDisease() + " | " + p.getAge());
                    } else {
                        System.out.println("❌ Patient not found.");
                    }
                    break;
                case 6:
                    patientManager.sortPatient();
                    break;
                case 7:
                    patientManager.bookAppointment();
                    break;
                case 8:
                    back = true;
                    break;
                default:
                    System.out.println("❌ Please enter a valid option.");
            }
        }
    }

}

