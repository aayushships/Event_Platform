package com.dev.Event_Platform.services.impl;
import com.dev.Event_Platform.config.RabbitMQConfig;
import com.dev.Event_Platform.domain.dtos.TicketPurchasedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
@Slf4j
public class TicketEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onTicketPurchased(TicketPurchasedEvent event) {
        log.info("DB transaction committed. Publishing ticket {} to RabbitMQ", event.ticketId());

        rabbitTemplate.convertAndSend(
            RabbitMQConfig.TICKET_EXCHANGE,
            RabbitMQConfig.TICKET_ROUTING_KEY,
            event
        );
    }
}