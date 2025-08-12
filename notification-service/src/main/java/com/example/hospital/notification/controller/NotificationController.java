package com.example.hospital.notification.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Receives notification requests and attempts to send an email via configured SMTP.
 */
@RestController
@RequestMapping("/api/v1/notify")
public class NotificationController {

    private static final Logger log = LoggerFactory.getLogger(NotificationController.class);
    private final JavaMailSender mailSender;

    @Value("${NOTIFY_TO_EMAIL:test@example.com}")
    private String defaultRecipient;

    @Value("${spring.mail.username:no-reply@example.com}")
    private String fromAddress;

    public NotificationController(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    /**
     * Sends an email notification. In dev, Mailhog UI will show captured emails.
     */
    @PostMapping
    public ResponseEntity<Void> notifyStatus(@RequestBody Map<String, Object> body) {
        String patientId = String.valueOf(body.getOrDefault("patientId", "unknown"));
        String observationId = String.valueOf(body.getOrDefault("observationId", "unknown"));
        String status = String.valueOf(body.getOrDefault("status", "unknown"));
        String to = String.valueOf(body.getOrDefault("email", defaultRecipient));

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(to);
        message.setSubject("Report status updated");
        message.setText("Patient " + patientId + ", Observation " + observationId + " is now " + status);
        try {
            mailSender.send(message);
        } catch (Exception ex) {
            log.warn("Email send failed in dev env", ex);
        }
        return ResponseEntity.accepted().build();
    }
}