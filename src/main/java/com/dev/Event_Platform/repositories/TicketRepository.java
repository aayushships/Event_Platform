package com.dev.Event_Platform.repositories;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.dev.Event_Platform.domain.entities.Ticket;

@Repository
public interface TicketRepository extends  JpaRepository<Ticket,UUID>{

    int countByTicketTypeId(UUID ticketTypeId);

}
