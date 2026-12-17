package com.dev.Event_Platform.repositories;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.dev.Event_Platform.domain.entities.Ticket;

@Repository
public interface TicketRepository extends  JpaRepository<Ticket,UUID>{

    int countByTicketTypeId(UUID ticketTypeId);
    Page<Ticket> findByPurchaserId(UUID purchaserId, Pageable pageable);
     Optional<Ticket> findByIdAndPurchaserId(UUID id, UUID purchaserId);
}
