package com.booking.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {
    
    private final JavaMailSender mailSender;
    
    @Value("${application.frontend.url}")
    private String frontendUrl;
    
    @Value("${spring.mail.username:noreply@booking.com}")
    private String fromEmail;
    
    @Async
    public void sendVerificationEmail(String to, String token) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject("Verify Your Email - Booking Platform");
            message.setText("Welcome to Booking Platform!\n\n" +
                    "Please click the link below to verify your email address:\n\n" +
                    frontendUrl + "/api/auth/verify-email?token=" + token + "\n\n" +
                    "This link will expire in 24 hours.\n\n" +
                    "If you did not create an account, please ignore this email.");
            
            mailSender.send(message);
            log.info("Verification email sent to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send verification email to: {}", to, e);
        }
    }
    
    @Async
    public void sendPasswordResetEmail(String to, String token) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject("Password Reset Request - Booking Platform");
            message.setText("Hello,\n\n" +
                    "We received a request to reset your password.\n\n" +
                    "Please click the link below to reset your password:\n\n" +
                    frontendUrl + "/reset-password?token=" + token + "\n\n" +
                    "This link will expire in 1 hour.\n\n" +
                    "If you did not request a password reset, please ignore this email.");
            
            mailSender.send(message);
            log.info("Password reset email sent to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send password reset email to: {}", to, e);
        }
    }
    
    @Async
    public void sendBookingConfirmation(String to, String propertyName, String confirmationCode) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject("Booking Confirmation - " + propertyName);
            message.setText("Hello,\n\n" +
                    "Your booking has been confirmed!\n\n" +
                    "Property: " + propertyName + "\n" +
                    "Confirmation Code: " + confirmationCode + "\n\n" +
                    "Thank you for choosing our platform!\n\n" +
                    "Best regards,\nBooking Platform Team");
            
            mailSender.send(message);
            log.info("Booking confirmation email sent to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send booking confirmation email to: {}", to, e);
        }
    }
    
    @Async
    public void sendPaymentConfirmation(String to, String amount, String transactionId) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject("Payment Confirmation - Booking Platform");
            message.setText("Hello,\n\n" +
                    "Your payment has been processed successfully!\n\n" +
                    "Amount: $" + amount + "\n" +
                    "Transaction ID: " + transactionId + "\n\n" +
                    "Thank you for your payment!\n\n" +
                    "Best regards,\nBooking Platform Team");
            
            mailSender.send(message);
            log.info("Payment confirmation email sent to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send payment confirmation email to: {}", to, e);
        }
    }
}
