package com.dev.Event_Platform.services;

import com.dev.Event_Platform.domain.entities.QrCode;
import com.dev.Event_Platform.domain.entities.Ticket;

public interface QrCodeService {

    QrCode generatedQrCode(Ticket ticket);

}
