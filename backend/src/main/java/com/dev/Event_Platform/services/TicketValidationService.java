package com.dev.Event_Platform.services;

import java.util.UUID;

import com.dev.Event_Platform.domain.entities.TicketValidation;

public interface TicketValidationService {
    TicketValidation validateTicketByQrCode(UUID qrCodeId);
    TicketValidation validateTicketManually(UUID ticketId);

}
