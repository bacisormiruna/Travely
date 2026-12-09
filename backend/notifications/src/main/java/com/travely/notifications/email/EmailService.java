package com.travely.notifications.email;

import com.travely.notifications.event.PasswordResetRequestedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Slf4j
@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final String from;
    private final String frontendUrl;

    public EmailService(JavaMailSender mailSender,
                        @Value("${travely.mail.from}") String from,
                        @Value("${travely.frontend-url}") String frontendUrl) {
        this.mailSender = mailSender;
        this.from = from;
        this.frontendUrl = frontendUrl;
    }

    public void sendPasswordResetEmail(PasswordResetRequestedEvent event) {
        String resetLink = frontendUrl + "/reset-password?token="
                + URLEncoder.encode(event.token(), StandardCharsets.UTF_8);

        String body = """
                Hi %s,

                We received a request to reset the password for your Travely account.

                Click the link below to choose a new password:
                %s

                This link is valid for %d minutes.

                If you didn't request a password reset, you can safely ignore this email. Your password will stay the same.

                The Travely Team
                """.formatted(event.firstName(), resetLink, event.expiresInMinutes());

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(event.email());
        message.setSubject("Reset your Travely password");
        message.setText(body);

        mailSender.send(message);
        log.info("Password reset email sent to {}", event.email());
    }
}