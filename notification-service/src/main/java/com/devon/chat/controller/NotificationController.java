package com.devon.chat.controller;

import com.devon.event.dto.NotificationEvent;
import com.devon.chat.dto.request.Recipient;
import com.devon.chat.dto.request.SendEmailRequest;
import com.devon.chat.service.EmailService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class NotificationController {

    EmailService emailService;

    @KafkaListener(topics = "notification-delivery-v4")
    public void listen(NotificationEvent message) {
        log.info("Received message: {}", message);
        emailService.sendEmail(SendEmailRequest.builder().to(List.of(Recipient.builder().email(message.getRecipient()).build()))
                .subject(message.getSubject())
                .htmlContent(message.getHtmlContent())
                .build());
    }
}
