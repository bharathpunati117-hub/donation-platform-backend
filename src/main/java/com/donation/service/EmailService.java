package com.donation.service;

import com.donation.model.User;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Service
public class EmailService {
    
    @Autowired
    private JavaMailSender mailSender;
    
    @Autowired
    private TemplateEngine templateEngine;
    
    @Value("${spring.mail.username}")
    private String fromEmail;
    
    @Value("${app.frontend.url}")
    private String frontendUrl;
    
    // Send verification email
    public void sendVerificationEmail(User user, String token) {
        try {
            String verificationUrl = frontendUrl + "/verify-email?token=" + token;
            
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(user.getEmail());
            helper.setSubject("Verify Your Email - Donation Platform");
            
            // HTML email content
            String htmlContent = getVerificationEmailContent(user.getFullName(), verificationUrl);
            helper.setText(htmlContent, true);
            
            mailSender.send(message);
            System.out.println("Verification email sent to: " + user.getEmail());
            
        } catch (MessagingException e) {
            System.out.println("Failed to send email: " + e.getMessage());
        }
    }
    
    // Send welcome email after verification
    public void sendWelcomeEmail(User user) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(user.getEmail());
            helper.setSubject("Welcome to Donation Platform! 🎉");
            
            String htmlContent = getWelcomeEmailContent(user.getFullName());
            helper.setText(htmlContent, true);
            
            mailSender.send(message);
            System.out.println("Welcome email sent to: " + user.getEmail());
            
        } catch (MessagingException e) {
            System.out.println("Failed to send email: " + e.getMessage());
        }
    }
    
    // Send password reset email
    public void sendPasswordResetEmail(User user, String token) {
        try {
            String resetUrl = frontendUrl + "/reset-password?token=" + token;
            
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(user.getEmail());
            helper.setSubject("Reset Your Password - Donation Platform");
            
            String htmlContent = getPasswordResetEmailContent(user.getFullName(), resetUrl);
            helper.setText(htmlContent, true);
            
            mailSender.send(message);
            System.out.println("Password reset email sent to: " + user.getEmail());
            
        } catch (MessagingException e) {
            System.out.println("Failed to send email: " + e.getMessage());
        }
    }
    
    // HTML template for verification email
    private String getVerificationEmailContent(String name, String verificationUrl) {
        return "<!DOCTYPE html>" +
               "<html>" +
               "<head><style>" +
               "body { font-family: Arial, sans-serif; background-color: #f4f4f4; margin: 0; padding: 0; }" +
               ".container { max-width: 600px; margin: 50px auto; background: white; border-radius: 10px; box-shadow: 0 2px 10px rgba(0,0,0,0.1); }" +
               ".header { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; padding: 30px; text-align: center; border-radius: 10px 10px 0 0; }" +
               ".content { padding: 30px; }" +
               ".button { display: inline-block; padding: 12px 30px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; text-decoration: none; border-radius: 5px; margin: 20px 0; }" +
               ".footer { text-align: center; padding: 20px; color: #666; font-size: 12px; }" +
               "</style></head>" +
               "<body>" +
               "<div class='container'>" +
               "<div class='header'>" +
               "<h1>Donation Platform</h1>" +
               "</div>" +
               "<div class='content'>" +
               "<h2>Hello " + name + "!</h2>" +
               "<p>Thank you for registering with Donation Platform. Please verify your email address to start donating and helping others.</p>" +
               "<div style='text-align: center;'>" +
               "<a href='" + verificationUrl + "' class='button'>Verify Email Address</a>" +
               "</div>" +
               "<p>This link will expire in 24 hours.</p>" +
               "<p>If you didn't create an account, please ignore this email.</p>" +
               "</div>" +
               "<div class='footer'>" +
               "<p>&copy; 2024 Donation Platform. All rights reserved.</p>" +
               "</div>" +
               "</div>" +
               "</body>" +
               "</html>";
    }
    
    // HTML template for welcome email
    private String getWelcomeEmailContent(String name) {
        return "<!DOCTYPE html>" +
               "<html>" +
               "<head><style>" +
               "body { font-family: Arial, sans-serif; background-color: #f4f4f4; margin: 0; padding: 0; }" +
               ".container { max-width: 600px; margin: 50px auto; background: white; border-radius: 10px; box-shadow: 0 2px 10px rgba(0,0,0,0.1); }" +
               ".header { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; padding: 30px; text-align: center; border-radius: 10px 10px 0 0; }" +
               ".content { padding: 30px; }" +
               ".button { display: inline-block; padding: 12px 30px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; text-decoration: none; border-radius: 5px; margin: 20px 0; }" +
               "</style></head>" +
               "<body>" +
               "<div class='container'>" +
               "<div class='header'>" +
               "<h1>Welcome to Donation Platform!</h1>" +
               "</div>" +
               "<div class='content'>" +
               "<h2>Hello " + name + "!</h2>" +
               "<p>Your email has been successfully verified. Welcome to our community!</p>" +
               "<p>You can now:</p>" +
               "<ul>" +
               "<li>✅ Donate essential items to those in need</li>" +
               "<li>✅ Participate in emergency relief drives</li>" +
               "<li>✅ Track your donations in real-time</li>" +
               "<li>✅ Receive 80G tax exemption certificates</li>" +
               "</ul>" +
               "<div style='text-align: center;'>" +
               "<a href='" + frontendUrl + "/login' class='button'>Start Donating</a>" +
               "</div>" +
               "<p>Together, we can make a difference!</p>" +
               "</div>" +
               "<div class='footer'>" +
               "<p>&copy; 2024 Donation Platform. All rights reserved.</p>" +
               "</div>" +
               "</div>" +
               "</body>" +
               "</html>";
    }
    
    // HTML template for password reset email
    private String getPasswordResetEmailContent(String name, String resetUrl) {
        return "<!DOCTYPE html>" +
               "<html>" +
               "<head><style>" +
               "body { font-family: Arial, sans-serif; background-color: #f4f4f4; margin: 0; padding: 0; }" +
               ".container { max-width: 600px; margin: 50px auto; background: white; border-radius: 10px; box-shadow: 0 2px 10px rgba(0,0,0,0.1); }" +
               ".header { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; padding: 30px; text-align: center; border-radius: 10px 10px 0 0; }" +
               ".content { padding: 30px; }" +
               ".button { display: inline-block; padding: 12px 30px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; text-decoration: none; border-radius: 5px; margin: 20px 0; }" +
               "</style></head>" +
               "<body>" +
               "<div class='container'>" +
               "<div class='header'>" +
               "<h1>Reset Your Password</h1>" +
               "</div>" +
               "<div class='content'>" +
               "<h2>Hello " + name + "!</h2>" +
               "<p>We received a request to reset your password. Click the button below to create a new password:</p>" +
               "<div style='text-align: center;'>" +
               "<a href='" + resetUrl + "' class='button'>Reset Password</a>" +
               "</div>" +
               "<p>This link will expire in 1 hour.</p>" +
               "<p>If you didn't request this, please ignore this email.</p>" +
               "</div>" +
               "<div class='footer'>" +
               "<p>&copy; 2024 Donation Platform. All rights reserved.</p>" +
               "</div>" +
               "</div>" +
               "</body>" +
               "</html>";
    }
}