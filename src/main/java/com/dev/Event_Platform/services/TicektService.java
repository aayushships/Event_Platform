package com.dev.Event_Platform.services;

import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;

import com.dev.Event_Platform.domain.entities.Ticket;

public interface TicektService {

    Page<Ticket> listTicketsForUser(UUID userId,Pageable pageable);
    Optional<Ticket> getTicketForUser(UUID userId, UUID ticketId);


}
