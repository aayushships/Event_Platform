package com.dev.Event_Platform.services.impl;

import com.dev.Event_Platform.config.RabbitMQConfig;
import com.dev.Event_Platform.domain.dtos.TicketPurchasedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class TicketNotificationConsumer {

    private final JavaMailSender mailSender;

    @RabbitListener(queues = RabbitMQConfig.TICKET_QUEUE)
    public void handleTicketPurchased(TicketPurchasedEvent event) {
        log.info("Received TicketPurchasedEvent for ticket: {}", event.ticketId());

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("noreply@eventplatform.com");
        message.setTo(event.userEmail());
        message.setSubject("Ticket Confirmed: " + event.eventName());
        message.setText(String.format(
            "Hi %s,\n\nYour ticket is confirmed!\n\nEvent: %s\nVenue: %s\nTicket ID: %s\n\nSee you there!",
            event.userName(),
            event.eventName(),
            event.eventVenue(),
            event.ticketId()
        ));

        mailSender.send(message);
        log.info("Confirmation email sent to {}", event.userEmail());
    }
}