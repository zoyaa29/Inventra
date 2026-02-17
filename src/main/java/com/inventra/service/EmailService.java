package com.inventra.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Email Service
 * 
 * Handles email sending functionality for password reset
 */
@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    /**
     * Send password reset email
     * @param toEmail - recipient email address
     * @param resetToken - password reset token
     */
    public void sendPasswordResetEmail(String toEmail, String resetToken) {
        try {
            String resetLink = "http://localhost:8080/reset-password.html?token=" + resetToken;

            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("Inventra - Password Reset Request");
            message.setText("Hello,\n\n"
                    + "You have requested to reset your password for Inventra.\n\n"
                    + "Please click the link below to reset your password:\n"
                    + resetLink + "\n\n"
                    + "This link will expire in 1 hour.\n\n"
                    + "If you did not request this, please ignore this email.\n\n"
                    + "Best regards,\n"
                    + "Inventra Team");

            mailSender.send(message);
            System.out.println("Password reset email sent successfully to: " + toEmail);
            
        } catch (Exception e) {
            System.err.println("Error sending email: " + e.getMessage());
            throw new RuntimeException("Failed to send password reset email");
        }
    }

    /**
     * Send welcome email to new users
     * @param toEmail - recipient email address
     * @param username - username of new user
     */
    public void sendWelcomeEmail(String toEmail, String username) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("Welcome to Inventra!");
            message.setText("Hello " + username + ",\n\n"
                    + "Welcome to Inventra - Smart Inventory Management System!\n\n"
                    + "Your account has been successfully created.\n"
                    + "You can now log in and start managing your inventory.\n\n"
                    + "Best regards,\n"
                    + "Inventra Team");

            mailSender.send(message);
            System.out.println("Welcome email sent successfully to: " + toEmail);
            
        } catch (Exception e) {
            System.err.println("Error sending welcome email: " + e.getMessage());
            // Don't throw exception for welcome email failure
        }
    }
}