package com.dev.Event_Platform.services.impl;

import com.dev.Event_Platform.repositories.QrCodeRepository;
import com.dev.Event_Platform.repositories.TicketRepository;
import com.dev.Event_Platform.repositories.TicketValidationRepository;

import java.util.UUID;

import org.springframework.stereotype.Service;

import com.dev.Event_Platform.domain.entities.QrCode;
import com.dev.Event_Platform.domain.entities.QrCodeStatusEnum;
import com.dev.Event_Platform.domain.entities.Ticket;
import com.dev.Event_Platform.domain.entities.TicketValidation;
import com.dev.Event_Platform.domain.entities.TicketValidationMethod;
import com.dev.Event_Platform.domain.entities.TicketValidationStatusEnum;
import com.dev.Event_Platform.exceptions.QrCodeNotFoundException;
import com.dev.Event_Platform.exceptions.TicketNotFoundException;
import com.dev.Event_Platform.exceptions.TicketTypeNotFoundException;
import com.dev.Event_Platform.services.TicketValidationService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
@Transactional
public class TicketValidationServiceImpl implements TicketValidationService{
    
   private final QrCodeRepository qrCodeRepository;
  private final TicketValidationRepository ticketValidationRepository;
  private final TicketRepository ticketRepository;

    @Override
  public TicketValidation validateTicketByQrCode(UUID qrCodeId) {
    QrCode qrCode = qrCodeRepository.findByIdAndStatus(qrCodeId, QrCodeStatusEnum.ACTIVE)
        .orElseThrow(() -> new QrCodeNotFoundException(
            String.format(
                "QR Code with ID %s was not found", qrCodeId
            )
        ));

    Ticket ticket = qrCode.getTicket();

    return validateTicket(ticket, TicketValidationMethod.QR_SCAN);
  }

  private TicketValidation validateTicket(Ticket ticket,
      TicketValidationMethod ticketValidationMethod) {
    TicketValidation ticketValidation = new TicketValidation();
    ticketValidation.setTicket(ticket);
    ticketValidation.setValidationMethod(ticketValidationMethod);

    TicketValidationStatusEnum ticketValidationStatus = ticket.getValidations().stream()
        .filter(v -> TicketValidationStatusEnum.VALID.equals(v.getStatus()))
        .findFirst()
        .map(v -> TicketValidationStatusEnum.INVALID)
        .orElse(TicketValidationStatusEnum.VALID);

    ticketValidation.setStatus(ticketValidationStatus);

    return ticketValidationRepository.save(ticketValidation);
  }

    @Override
  public TicketValidation validateTicketManually(UUID ticketId) {
    Ticket ticket = ticketRepository.findById(ticketId)
        .orElseThrow(TicketNotFoundException::new);
    return validateTicket(ticket, TicketValidationMethod.MANUAL);
  }

}
