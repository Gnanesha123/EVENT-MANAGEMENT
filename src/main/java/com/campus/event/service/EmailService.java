package com.campus.event.service;

import com.campus.event.model.entity.Event;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender javaMailSender;

    @Value("${spring.mail.username}")
    private String senderEmail;

    public void sendOtpEmail(String toEmail, String otp) {
        try {
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(senderEmail);
            helper.setTo(toEmail);
            helper.setSubject("Your OTP for Event Registration");
            
            String htmlContent = "<div style='font-family: Arial, sans-serif; padding: 20px; text-align: center;'>"
                               + "<h2>Smart Campus Event Management</h2>"
                               + "<p>Your One-Time Password (OTP) for event registration is:</p>"
                               + "<h1 style='color: #38bdf8; background: #020617; padding: 10px; display: inline-block; border-radius: 8px;'>" + otp + "</h1>"
                               + "<p>This OTP will expire in 5 minutes. Do not share it with anyone.</p>"
                               + "</div>";
                               
            helper.setText(htmlContent, true);
            
            javaMailSender.send(message);
            log.info("OTP email sent successfully to {}", toEmail);
        } catch (MessagingException e) {
            log.error("Failed to send OTP email to {}: {}", toEmail, e.getMessage());
            // Optionally, we could throw a custom exception here if email is mandatory
        } catch (Exception e) {
            log.error("An error occurred while sending email to {}: {}", toEmail, e.getMessage());
        }
    }

    public void sendRegistrationConfirmation(String toEmail, String studentName, Event event) {
        try {
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(senderEmail);
            helper.setTo(toEmail);
            helper.setSubject("Registration Confirmed: " + event.getTitle());
            
            String htmlContent = "<div style='font-family: Arial, sans-serif; padding: 20px;'>"
                               + "<h2>Registration Confirmation</h2>"
                               + "<p>Dear " + studentName + ",</p>"
                               + "<p>You have successfully registered for <strong>" + event.getTitle() + "</strong>.</p>"
                               + "<ul>"
                               + "<li><strong>Date:</strong> " + event.getDate() + "</li>"
                               + "<li><strong>Venue:</strong> " + event.getVenue() + "</li>"
                               + "</ul>"
                               + "<p>We look forward to seeing you there!</p>"
                               + "<br>"
                               + "<p>Best regards,</p>"
                               + "<p>Smart Campus Event Team</p>"
                               + "</div>";
                               
            helper.setText(htmlContent, true);
            
            javaMailSender.send(message);
            log.info("Registration confirmation email sent successfully to {}", toEmail);
        } catch (MessagingException e) {
            log.error("Failed to send confirmation email to {}: {}", toEmail, e.getMessage());
        } catch (Exception e) {
            log.error("An error occurred while sending email to {}: {}", toEmail, e.getMessage());
        }
    }
}
