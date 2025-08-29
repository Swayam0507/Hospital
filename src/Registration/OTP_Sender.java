package Registration;

import jakarta.mail.*;
import jakarta.mail.internet.*;

import java.util.*;

public class OTP_Sender {
    static String email;
    static String fullname;

    public OTP_Sender(String email, String fullname) {
        this.email = email;
        this.fullname = fullname;
    }

    public String otpGeneration() {
        // Sender's Gmail credentials
        final String senderEmail = "s06122710@gmail.com";
        final String senderPassword = "xsfr mwsz wrwg bwqn";

        // Recipient's email
        final String recipientEmail = OTP_Sender.email;

        // Generate 6-digit OTP
        String otp = String.valueOf(new Random().nextInt(900000) + 100000);

        // SMTP properties
        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");

        // Create session
        Session session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(senderEmail, senderPassword);
            }
        });

        try {
            // Prepare message
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(senderEmail));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
            message.setSubject("Your OTP Code");
            message.setText("Dear \n" + OTP_Sender.fullname + ",\n" +
                    "\n" +
                    "Your One-Time Password (OTP) for verifying your email address on the Hospital Management System is:\n" +
                    "\n" +
                    "🔐 OTP:" + otp + "\n" +
                    "This OTP is valid for 10 minutes. Please do not share this code with anyone for security reasons.\n" +
                    "\n" +
                    "If you did not request this OTP, please ignore this email.\n" +
                    "\n" +
                    "Thank you,\n Stay healthy. Stay safe.");

            // Send message
            Transport.send(message);
            System.out.println("OTP sent successfully to " + recipientEmail);
        } catch (MessagingException e) {
            e.printStackTrace();
        }
        return otp;
    }
}


