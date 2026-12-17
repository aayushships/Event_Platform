package com.dev.Event_Platform.services.impl;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import com.dev.Event_Platform.domain.entities.Ticket;
import com.dev.Event_Platform.repositories.TicketRepository;
import com.dev.Event_Platform.services.TicektService;

import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class TiceketServiceImpl implements TicektService{
    private final TicketRepository ticketRepository;

    @Override
    public Page<Ticket> listTicketsForUser(UUID userId, Pageable pageable) {
        return ticketRepository.findByPurchaserId(userId,pageable);
    }

    @Override
    public Optional<Ticket> getTicketForUser(UUID userId, UUID ticketId) {
        return ticketRepository.findByIdAndPurchaserId(ticketId, userId);
    }
}