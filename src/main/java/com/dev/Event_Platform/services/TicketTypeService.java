package com.dev.Event_Platform.services;

import java.util.UUID;

import com.dev.Event_Platform.domain.entities.Ticket;

public interface TicketTypeService {

    Ticket purchaseTicket(UUID userId,UUID ticketTypeId);

}
