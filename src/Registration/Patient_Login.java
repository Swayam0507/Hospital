package Registration;

import java.sql.*;
import java.util.Objects;
import java.util.Scanner;

public class Patient_Login {
    public static class LoginResult {
        public boolean success;
        public String role;
        public int userId;

        public LoginResult(boolean success, String role, int userId) {
            this.success = success;
            this.role = role;
            this.userId = userId;
        }
    }

    private static final String url = "jdbc:mysql://localhost:3306/hospital";
    private static final String username = "root";
    private static final String password = "Swayam@9728#";

    public static LoginResult loginpatient(Scanner sc) throws Exception {
        System.out.print("Username: ");
        String username1 = sc.nextLine();
        System.out.print("Password: ");
        String password1 = sc.nextLine();

        try (Connection conn = DriverManager.getConnection(url, username, password)) {
            String adminSql = "SELECT * FROM plogin WHERE username = ? AND password = ?";
            String doctorSql = "SELECT * FROM doctor WHERE username = ? AND password = ?";

            PreparedStatement adminStmt = conn.prepareStatement(adminSql);
            adminStmt.setString(1, username1);
            adminStmt.setString(2, password1);

            PreparedStatement doctorStmt = conn.prepareStatement(doctorSql);
            doctorStmt.setString(1, username1);
            doctorStmt.setString(2, password1);

            ResultSet adminRs = adminStmt.executeQuery();
            ResultSet doctorRs = doctorStmt.executeQuery();

            if (adminRs.next()) {
                String email = adminRs.getString("email");
                String fullname = adminRs.getString("fullname");
                OTP_Sender sender = new OTP_Sender(email, fullname);
                String otp1 = sender.otpGeneration();
                while (true) {
                    System.out.print("Enter Otp: ");
                    String otp = sc.next();
                    if (Objects.equals(otp1, otp)) {
                        System.out.println("Login successful! Welcome " + adminRs.getString("fullname"));
                        return new LoginResult(true, "admin", 0);
                    } else {
                        System.out.println("Wrong OTP!!!");
                    }
                }
//                System.out.println("Login successful! Welcome " + adminRs.getString("fullname"));
//                return new LoginResult(true, "admin", 0);
            } else if (doctorRs.next()) {
                int doctorId = doctorRs.getInt("doctor_id");
                System.out.println("Login successful! Welcome Dr. " + doctorRs.getString("full_name"));
                return new LoginResult(true, "doctor", doctorId);
            } else {
                System.out.println("❌ Invalid credentials.");
                return new LoginResult(false, "", -1);
            }
        }
    }

    public static boolean registerPatient(Scanner sc) throws Exception {
        System.out.print("Choose Username: ");
        String username1 = sc.nextLine();
        System.out.print("Choose Password: ");
        String password1 = sc.nextLine();
        System.out.print("Full Name: ");
        String fullName = sc.nextLine();
        String email;
        while (true) {
            System.out.print("Email: ");
            email = sc.nextLine();
            if (email.toLowerCase().contains("@gmail.com")) {
                OTP_Sender sender = new OTP_Sender(email, fullName);
                String otp1 = sender.otpGeneration();
                while (true) {
                    System.out.print("Enter Otp: ");
                    String otp = sc.next();
                    if (Objects.equals(otp1, otp)) {
                        System.out.println("Email Verification Complete");
                        break;
                    } else {
                        System.out.println("Wrong OTP!!!");
                    }
                }
                break;
            } else {
                System.out.println("Enter Valid Email Address");
            }
        }
        long mobile;
        while (true) {
            System.out.print("Mobile No: ");
            mobile = sc.nextLong();
            if (String.valueOf(mobile).length() == 10) {
                break;
            } else {
                System.out.println("Enter Valid Mobile Number");
            }
        }
        String m1 = String.valueOf(mobile);
        try (Connection conn = DriverManager.getConnection(url, username, password)) {
            String sql = "{CALL user_registration(?, ?, ?, ?, ?)}";
            CallableStatement stmt = conn.prepareCall(sql);
            stmt.setString(1, username1);
            stmt.setString(2, password1);
            stmt.setString(3, fullName);
            stmt.setString(4, email);
            stmt.setString(5, m1);
            int rows = stmt.executeUpdate();

            if (rows > 0) {
                System.out.println("Registration successful!");
                return true;
            } else {
                System.out.println("❌ Registration failed.");
                return false;
            }
        }
    }
}

