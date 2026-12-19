package com.taskflow.service;

import com.taskflow.entity.OtpPurpose;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    private final JavaMailSender mailSender;
    private final String from;

    public EmailService(JavaMailSender mailSender, @Value("${app.mail.from}") String from) {
        this.mailSender = mailSender;
        this.from = from;
    }

    public void sendOtp(String to, String code, OtpPurpose purpose, long validMinutes) {
        String action = purpose == OtpPurpose.MANAGER_LOGIN ? "sign in" : "reset your password";
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(to);
        message.setSubject("TaskFlow verification code");
        message.setText("Your code to " + action + " is " + code + ".\nIt expires in " + validMinutes
                + " minutes.\nIf you did not request it, ignore this email.");
        mailSender.send(message);
    }
}
