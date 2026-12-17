package com.dev.Event_Platform.domain.dtos;


import java.util.UUID;

public record TicketPurchasedEvent(
    UUID ticketId,
    String userEmail,
    String userName,
    String eventName,
    String eventVenue
) {
    
}