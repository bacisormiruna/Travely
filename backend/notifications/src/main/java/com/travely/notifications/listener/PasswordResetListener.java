package com.travely.notifications.listener;

import com.travely.notifications.config.RabbitConfig;
import com.travely.notifications.email.EmailService;
import com.travely.notifications.event.PasswordResetRequestedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PasswordResetListener {

    private final EmailService emailService;

    @RabbitListener(queues = RabbitConfig.PASSWORD_RESET_QUEUE)
    public void handlePasswordResetRequested(PasswordResetRequestedEvent event) {
        log.info("Received password reset event for {}", event.email());
        emailService.sendPasswordResetEmail(event);
    }
}
