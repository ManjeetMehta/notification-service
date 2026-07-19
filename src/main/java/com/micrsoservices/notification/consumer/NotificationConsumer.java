package com.micrsoservices.notification.consumer;

import com.micrsoservices.notification.events.UserCreatedEvent;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class NotificationConsumer {

    private static final Logger logger = LoggerFactory.getLogger(NotificationConsumer.class);

    @Autowired
    private JavaMailSender mailSender;

    @KafkaListener(topics = "user-created", groupId = "notification-group")
    public void handleUserCreated(UserCreatedEvent event) {
        logger.info("Received UserCreatedEvent for userId: {}", event.getUserId());
        sendWelcomeEmail(event);
    }

    private void sendWelcomeEmail(UserCreatedEvent event) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setTo(event.getEmail());
            helper.setSubject("Welcome to Our Platform!");
            helper.setText("Hi " + event.getName() + ",\n\nYour account has been created successfully.\nYour User ID is: " + event.getUserId(), false);
            mailSender.send(message);
            logger.info("Welcome email sent to {}", event.getEmail());
        } catch (MessagingException e) {
            logger.error("Failed to send email for userId: {}", event.getUserId(), e);
        }
    }
}
