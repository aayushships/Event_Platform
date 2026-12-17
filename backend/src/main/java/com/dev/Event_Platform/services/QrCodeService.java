package com.dev.Event_Platform.services;

import java.util.UUID;

import com.dev.Event_Platform.domain.entities.QrCode;
import com.dev.Event_Platform.domain.entities.Ticket;

public interface QrCodeService {

    QrCode generatedQrCode(Ticket ticket);
    byte[] getQrCodeImageForUserAndTicekt(UUID userId,UUID ticketId);

}
