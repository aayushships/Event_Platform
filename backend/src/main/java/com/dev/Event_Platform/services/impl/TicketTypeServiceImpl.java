package com.dev.Event_Platform.services.impl;

import java.util.UUID;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import com.dev.Event_Platform.domain.dtos.TicketPurchasedEvent;
import com.dev.Event_Platform.domain.entities.Event;
import com.dev.Event_Platform.domain.entities.Ticket;
import com.dev.Event_Platform.domain.entities.TicketStatusEnum;
import com.dev.Event_Platform.domain.entities.TicketType;
import com.dev.Event_Platform.domain.entities.User;
import com.dev.Event_Platform.exceptions.TicketSoldOutException;
import com.dev.Event_Platform.exceptions.TicketTypeNotFoundException;
import com.dev.Event_Platform.exceptions.UserNotFoundException;
import com.dev.Event_Platform.repositories.TicketRepository;
import com.dev.Event_Platform.repositories.TicketTypeRepository;
import com.dev.Event_Platform.repositories.UserRepository;
import com.dev.Event_Platform.services.TicketTypeService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class TicketTypeServiceImpl implements TicketTypeService{

    private final UserRepository userRepository;
    private final TicketTypeRepository ticketTypeRepository;
    private final TicketRepository ticketRepository;
    private final QrCodeServiceImpl qrCodeService;
    private final ApplicationEventPublisher eventPublisher;




    @Transactional
    @Override
    public Ticket purchaseTicket(UUID userId,UUID ticketTypeId){
        User user = userRepository.findById(userId).orElseThrow(()->new UserNotFoundException(
            String.format("User with ID %s was not found",userId)
        ));


        TicketType ticketType = ticketTypeRepository.findByIdWithLock(ticketTypeId)
        .orElseThrow(()-> new TicketTypeNotFoundException(
            String.format("Ticket type with ID %s was not found", ticketTypeId)
        ));

        int purchasedTickets=ticketRepository.countByTicketTypeId(ticketType.getId());

        Integer totalAvailable = ticketType.getTotalAvailable();

    if(purchasedTickets + 1 > totalAvailable) {
      throw new TicketSoldOutException();
    }

    Ticket ticket = new Ticket();
    ticket.setStatus(TicketStatusEnum.PURCHASED);
    ticket.setTicketType(ticketType);
    ticket.setPurchaser(user);

    Ticket savedTicket = ticketRepository.save(ticket);
    qrCodeService.generatedQrCode(savedTicket);
    savedTicket= ticketRepository.save(savedTicket);

    Event event = ticketType.getEvent();
    TicketPurchasedEvent eventPayload = new TicketPurchasedEvent(
    savedTicket.getId(),
    user.getEmail(),
    user.getName(),
    event.getName(),
    event.getVenue()
);

eventPublisher.publishEvent(eventPayload);

return savedTicket;
    }
    

}
