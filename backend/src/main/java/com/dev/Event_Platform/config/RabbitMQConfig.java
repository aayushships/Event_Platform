package com.dev.Event_Platform.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String TICKET_QUEUE = "ticket.purchased.queue";
    public static final String TICKET_EXCHANGE = "ticket.exchange";
    public static final String TICKET_ROUTING_KEY = "ticket.purchased";

    @Bean
    public Queue ticketQueue() {
        return new Queue(TICKET_QUEUE, true); // durable = true
    }

    @Bean
    public DirectExchange ticketExchange() {
        return new DirectExchange(TICKET_EXCHANGE);
    }

    @Bean
    public Binding ticketBinding(Queue ticketQueue, DirectExchange ticketExchange) {
        return BindingBuilder.bind(ticketQueue)
                .to(ticketExchange)
                .with(TICKET_ROUTING_KEY);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
