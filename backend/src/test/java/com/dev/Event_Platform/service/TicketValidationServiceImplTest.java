package com.dev.Event_Platform.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.dev.Event_Platform.domain.entities.QrCode;
import com.dev.Event_Platform.domain.entities.QrCodeStatusEnum;
import com.dev.Event_Platform.domain.entities.Ticket;
import com.dev.Event_Platform.domain.entities.TicketValidation;
import com.dev.Event_Platform.domain.entities.TicketValidationMethod;
import com.dev.Event_Platform.domain.entities.TicketValidationStatusEnum;
import com.dev.Event_Platform.exceptions.QrCodeNotFoundException;
import com.dev.Event_Platform.exceptions.TicketTypeNotFoundException;
import com.dev.Event_Platform.repositories.QrCodeRepository;
import com.dev.Event_Platform.repositories.TicketRepository;
import com.dev.Event_Platform.repositories.TicketValidationRepository;
import com.dev.Event_Platform.services.impl.TicketValidationServiceImpl;


@ExtendWith(MockitoExtension.class)
public class TicketValidationServiceImplTest {

 @Mock
    private QrCodeRepository qrCodeRepository;

    @Mock
    private TicketValidationRepository ticketValidationRepository;

    @Mock
    private TicketRepository ticketRepository;

    @InjectMocks
    private TicketValidationServiceImpl ticketValidationService;

@Test
    void validateTicket_WhenScannedFirstTime_ReturnsValid() {

        // Arrange
        UUID qrCodeId = UUID.randomUUID();

        Ticket ticket = new Ticket();

        // No previous validations
        ticket.setValidations(new ArrayList<>());
        QrCode qrCode = new QrCode();
        qrCode.setTicket(ticket);

        when(qrCodeRepository.findByIdAndStatus(
                qrCodeId, QrCodeStatusEnum.ACTIVE))
                .thenReturn(Optional.of(qrCode));

        when(ticketValidationRepository.save(any(TicketValidation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        TicketValidation result =
                ticketValidationService.validateTicketByQrCode(qrCodeId);

        // Assert
        assertEquals(TicketValidationStatusEnum.VALID, result.getStatus());

        assertEquals(TicketValidationMethod.QR_SCAN,
                result.getValidationMethod());

        assertSame(ticket, result.getTicket());

        verify(qrCodeRepository).findByIdAndStatus(
                qrCodeId, QrCodeStatusEnum.ACTIVE);

        verify(ticketValidationRepository).save(any(TicketValidation.class));

        verifyNoInteractions(ticketRepository);
    }

    @Test
void validateTicket_WhenScannedAgain_ReturnsInvalid() {

    // Arrange
    UUID qrCodeId = UUID.randomUUID();

    Ticket ticket = new Ticket();

    TicketValidation previousValidation = new TicketValidation();
    previousValidation.setStatus(TicketValidationStatusEnum.VALID);

    ticket.setValidations(new ArrayList<>(List.of(previousValidation)));

    QrCode qrCode = new QrCode();
    qrCode.setTicket(ticket);

    when(qrCodeRepository.findByIdAndStatus(
            qrCodeId, QrCodeStatusEnum.ACTIVE))
            .thenReturn(Optional.of(qrCode));

    when(ticketValidationRepository.save(any(TicketValidation.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

    // Act
    TicketValidation result =
            ticketValidationService.validateTicketByQrCode(qrCodeId);

    // Assert
    assertEquals(TicketValidationStatusEnum.INVALID, result.getStatus());

    assertEquals(TicketValidationMethod.QR_SCAN,
            result.getValidationMethod());

    verify(ticketValidationRepository).save(any(TicketValidation.class));
}
@Test
void validateTicket_WhenQrCodeNotFound_ThrowsException() {

    // Arrange
    UUID qrCodeId = UUID.randomUUID();

    when(qrCodeRepository.findByIdAndStatus(
            qrCodeId, QrCodeStatusEnum.ACTIVE))
            .thenReturn(Optional.empty());

    // Act & Assert
    assertThrows(
            QrCodeNotFoundException.class,
            () -> ticketValidationService.validateTicketByQrCode(qrCodeId)
    );

    // Verify
    verify(qrCodeRepository).findByIdAndStatus(
            qrCodeId, QrCodeStatusEnum.ACTIVE);

    verifyNoInteractions(ticketValidationRepository);
    verifyNoInteractions(ticketRepository);
}

@Test
void validateTicket_WhenQrCodeInactive_ThrowsException() {

    // Arrange
    UUID qrCodeId = UUID.randomUUID();

    when(qrCodeRepository.findByIdAndStatus(
            qrCodeId, QrCodeStatusEnum.ACTIVE))
            .thenReturn(Optional.empty());

    // Act & Assert
    assertThrows(
            QrCodeNotFoundException.class,
            () -> ticketValidationService.validateTicketByQrCode(qrCodeId)
    );

    // Verify
    verify(qrCodeRepository).findByIdAndStatus(
            qrCodeId, QrCodeStatusEnum.ACTIVE);

    verifyNoInteractions(ticketValidationRepository);
    verifyNoInteractions(ticketRepository);
}

@Test
void validateTicketByQrCode_RecordsQrScanMethod() {

    // Arrange
    UUID qrCodeId = UUID.randomUUID();

    Ticket ticket = new Ticket();
    ticket.setValidations(new ArrayList<>());

    QrCode qrCode = new QrCode();
    qrCode.setTicket(ticket);

    when(qrCodeRepository.findByIdAndStatus(
            qrCodeId, QrCodeStatusEnum.ACTIVE))
            .thenReturn(Optional.of(qrCode));

    when(ticketValidationRepository.save(any(TicketValidation.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

    // Act
    TicketValidation result =
            ticketValidationService.validateTicketByQrCode(qrCodeId);

    // Assert
    assertEquals(
            TicketValidationMethod.QR_SCAN,
            result.getValidationMethod()
    );
}
@Test
void validateTicketManually_RecordsManualMethod() {

    // Arrange
    UUID ticketId = UUID.randomUUID();

    Ticket ticket = new Ticket();
    ticket.setValidations(new ArrayList<>());

    when(ticketRepository.findById(ticketId))
            .thenReturn(Optional.of(ticket));

    when(ticketValidationRepository.save(any(TicketValidation.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

    // Act
    TicketValidation result =
            ticketValidationService.validateTicketManually(ticketId);

    // Assert
    assertEquals(
            TicketValidationMethod.MANUAL,
            result.getValidationMethod()
    );

    assertEquals(TicketValidationStatusEnum.VALID, result.getStatus());

    verify(ticketRepository).findById(ticketId);
    verify(ticketValidationRepository).save(any(TicketValidation.class));
    verifyNoInteractions(qrCodeRepository);
}

@Test
void validateTicketManually_WhenTicketNotFound_ThrowsException() {

    // Arrange
    UUID ticketId = UUID.randomUUID();

    when(ticketRepository.findById(ticketId))
            .thenReturn(Optional.empty());

    // Act & Assert
    assertThrows(
            TicketTypeNotFoundException.class,
            () -> ticketValidationService.validateTicketManually(ticketId)
    );

    // Verify
    verify(ticketRepository).findById(ticketId);

    verifyNoInteractions(qrCodeRepository);
    verifyNoInteractions(ticketValidationRepository);
}


}
