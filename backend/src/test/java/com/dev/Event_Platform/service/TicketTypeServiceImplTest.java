package com.dev.Event_Platform.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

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
import com.dev.Event_Platform.services.impl.QrCodeServiceImpl;
import com.dev.Event_Platform.services.impl.TicketTypeServiceImpl;

@ExtendWith(MockitoExtension.class)
public class TicketTypeServiceImplTest {
        @Mock
        private UserRepository userRepository;

        @Mock
        private TicketTypeRepository ticketTypeRepository;

        @Mock
        private TicketRepository ticketRepository;

        @Mock
        private QrCodeServiceImpl qrCodeService;

        @Mock
        private ApplicationEventPublisher eventPublisher;

        @InjectMocks
        private TicketTypeServiceImpl ticketTypeService;

        @Test
        void purchaseTicket_HappyPath_SavesPurchasedTicketGeneratesQrAndPublishesEvent() {
                // Arrange
                UUID userId = UUID.randomUUID();
                UUID ticketTypeId = UUID.randomUUID();
                UUID savedTicketId = UUID.randomUUID();

                User user = new User();
                user.setName("Aarav");
                user.setEmail("aarav@example.com");

                Event event = new Event();
                event.setName("Spring Conf");
                event.setVenue("Pune Hall");

                TicketType ticketType = new TicketType();
                ticketType.setId(ticketTypeId);
                ticketType.setTotalAvailable(10);
                ticketType.setEvent(event);

                Ticket savedTicket = new Ticket();
                savedTicket.setId(savedTicketId);
                savedTicket.setStatus(TicketStatusEnum.PURCHASED);

                when(userRepository.findById(userId)).thenReturn(Optional.of(user));
                when(ticketTypeRepository.findByIdWithLock(ticketTypeId)).thenReturn(Optional.of(ticketType));
                when(ticketRepository.countByTicketTypeId(ticketTypeId)).thenReturn(5);
                when(ticketRepository.save(any(Ticket.class))).thenReturn(savedTicket);

                // Act
                Ticket result = ticketTypeService.purchaseTicket(userId, ticketTypeId);

                // Assert return value
                assertSame(savedTicket, result);

                // Assert order and captured arguments
                ArgumentCaptor<Ticket> ticketCaptor = ArgumentCaptor.forClass(Ticket.class);

                ArgumentCaptor<TicketPurchasedEvent> eventCaptor = ArgumentCaptor.forClass(TicketPurchasedEvent.class);

                InOrder inOrder = inOrder(ticketRepository, qrCodeService, eventPublisher);

                // 1. First save creates the ticket with PURCHASED status and links
                inOrder.verify(ticketRepository).save(ticketCaptor.capture());
                Ticket initialTicket = ticketCaptor.getValue();
                assertEquals(TicketStatusEnum.PURCHASED, initialTicket.getStatus());
                assertSame(ticketType, initialTicket.getTicketType());
                assertSame(user, initialTicket.getPurchaser());

                // 2. QR code is generated for the saved ticket
                inOrder.verify(qrCodeService).generatedQrCode(savedTicket);

                // 3. Updated ticket is saved a second time
                inOrder.verify(ticketRepository).save(savedTicket);

                // 4. Event payload is published with all fields intact
                inOrder.verify(eventPublisher)
                                .publishEvent(eventCaptor.capture());

                TicketPurchasedEvent publishedEvent = eventCaptor.getValue();
                assertEquals(savedTicketId, publishedEvent.ticketId());
                assertEquals("aarav@example.com", publishedEvent.userEmail());
                assertEquals("Aarav", publishedEvent.userName());
                assertEquals("Spring Conf", publishedEvent.eventName());
                assertEquals("Pune Hall", publishedEvent.eventVenue());
        }

        @Test
        void purchaseTicket_WhenSoldOut_ThrowsExceptionAndSavesNothing() {
                // Arrange
                UUID userId = UUID.randomUUID();
                UUID ticketTypeId = UUID.randomUUID();

                User user = new User();

                TicketType ticketType = new TicketType();
                ticketType.setId(ticketTypeId);
                ticketType.setTotalAvailable(10);

                when(userRepository.findById(userId)).thenReturn(Optional.of(user));
                when(ticketTypeRepository.findByIdWithLock(ticketTypeId)).thenReturn(Optional.of(ticketType));
                when(ticketRepository.countByTicketTypeId(ticketTypeId)).thenReturn(10); // 10 + 1 > 10

                // Act & Assert
                assertThrows(
                                TicketSoldOutException.class,
                                () -> ticketTypeService.purchaseTicket(userId, ticketTypeId));

                verify(ticketRepository, never()).save(any(Ticket.class));
                verifyNoInteractions(qrCodeService);
                verifyNoInteractions(eventPublisher);
        }

        @Test
        void purchaseTicket_WhenOneTicketAvailable() {

                // Arrange
                UUID userId = UUID.randomUUID();
                UUID ticketTypeId = UUID.randomUUID();
                UUID ticketId = UUID.randomUUID();

                User user = new User();
                user.setName("Aarav");
                user.setEmail("aarav@example.com");

                Event event = new Event();
                event.setName("Spring Conference");
                event.setVenue("Pune");

                TicketType ticketType = new TicketType();
                ticketType.setId(ticketTypeId);
                ticketType.setTotalAvailable(10);
                ticketType.setEvent(event);
                Ticket savedTicket = new Ticket();
                savedTicket.setId(ticketId);

                when(userRepository.findById(userId)).thenReturn(Optional.of(user));
                when(ticketTypeRepository.findByIdWithLock(ticketTypeId)).thenReturn(Optional.of(ticketType));
                when(ticketRepository.countByTicketTypeId(ticketTypeId)).thenReturn(9);
                when(ticketRepository.save(any(Ticket.class)))
                                .thenReturn(savedTicket);

                Ticket result = ticketTypeService.purchaseTicket(userId, ticketTypeId);
                assertSame(savedTicket, result);
                ArgumentCaptor<TicketPurchasedEvent> eventCaptor = ArgumentCaptor.forClass(TicketPurchasedEvent.class);
                InOrder inOrder = inOrder(ticketRepository, qrCodeService, eventPublisher);

                inOrder.verify(ticketRepository).save(any(Ticket.class));
                inOrder.verify(qrCodeService).generatedQrCode(savedTicket);
                inOrder.verify(ticketRepository).save(any(Ticket.class));

                inOrder.verify(eventPublisher).publishEvent(eventCaptor.capture());

                TicketPurchasedEvent actualEvent = eventCaptor.getValue();

                assertEquals(ticketId, actualEvent.ticketId());
                assertEquals("aarav@example.com", actualEvent.userEmail());
                assertEquals("Aarav", actualEvent.userName());
                assertEquals("Spring Conference", actualEvent.eventName());
                assertEquals("Pune", actualEvent.eventVenue());

        }

        @Test
        void checkUserNotFoundException() {

                UUID userId = UUID.randomUUID();
                UUID ticketTypeId = UUID.randomUUID();
                when(userRepository.findById(userId)).thenReturn(Optional.empty());

                assertThrows(UserNotFoundException.class,
                                () -> ticketTypeService.purchaseTicket(userId, ticketTypeId));

                verify(userRepository).findById(userId);

                verifyNoInteractions(ticketTypeRepository);
                verifyNoInteractions(ticketRepository);
                verifyNoInteractions(qrCodeService);
                verifyNoInteractions(eventPublisher);

        }

        @Test
        void checkTicketNotFoundException() {

                UUID userId = UUID.randomUUID();
                UUID ticketTypeId = UUID.randomUUID();
                // User exists
                when(userRepository.findById(userId))
                                .thenReturn(Optional.of(new User()));

                when(ticketTypeRepository.findByIdWithLock(ticketTypeId)).thenReturn(Optional.empty());

                assertThrows(TicketTypeNotFoundException.class,
                                () -> ticketTypeService.purchaseTicket(userId, ticketTypeId));

                verify(userRepository).findById(userId);
                verify(ticketTypeRepository).findByIdWithLock(ticketTypeId);

                verifyNoInteractions(ticketRepository);
                verifyNoInteractions(qrCodeService);
                verifyNoInteractions(eventPublisher);

        }

        @Test
        void purchaseTicket_WhenSoldOut_DoesNotPublishEvent() {

                UUID userId = UUID.randomUUID();
                UUID ticketTypeId = UUID.randomUUID();

                User user = new User();

                TicketType ticketType = new TicketType();
                ticketType.setId(ticketTypeId);
                ticketType.setTotalAvailable(10);

                when(userRepository.findById(userId))
                                .thenReturn(Optional.of(user));

                when(ticketTypeRepository.findByIdWithLock(ticketTypeId))
                                .thenReturn(Optional.of(ticketType));

                when(ticketRepository.countByTicketTypeId(ticketTypeId))
                                .thenReturn(10);

                assertThrows(
                                TicketSoldOutException.class,
                                () -> ticketTypeService.purchaseTicket(userId, ticketTypeId));

                verify(eventPublisher, never())
                                .publishEvent(any(TicketPurchasedEvent.class));
        }

}
