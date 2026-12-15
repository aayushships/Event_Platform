package com.dev.Event_Platform.services.impl;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.dev.Event_Platform.domain.CreateEventRequest;
import com.dev.Event_Platform.domain.UpdateEventRequest;
import com.dev.Event_Platform.domain.UpdateTicketTypeRequest;
import com.dev.Event_Platform.domain.entities.Event;
import com.dev.Event_Platform.domain.entities.EventStatusEnum;
import com.dev.Event_Platform.domain.entities.TicketType;
import com.dev.Event_Platform.domain.entities.User;
import com.dev.Event_Platform.exceptions.EventNotFoundException;
import com.dev.Event_Platform.exceptions.EventUpdateException;
import com.dev.Event_Platform.exceptions.TicketTypeNotFoundException;
import com.dev.Event_Platform.exceptions.UserNotFoundException;
import com.dev.Event_Platform.repositories.EventRepository;
import com.dev.Event_Platform.repositories.UserRepository;
import com.dev.Event_Platform.services.EventService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EventServiceImpl implements EventService{

    private final UserRepository userRepository;
    private final EventRepository eventRepository;

    @Override
    public Event createEvent(UUID organizerId, CreateEventRequest event) {
        User organizer  = userRepository.findById(organizerId).orElseThrow(
            ()-> new UserNotFoundException(
                String.format("User with Id '%s' not found", organizerId))
        );

        Event eventToCreate = new Event();

        List<TicketType> ticketTypesToCreate = event.getTicketTypes().stream().map(
            ticketType-> {
                TicketType ticketTypeToCreate = new TicketType();
                ticketTypeToCreate.setName(ticketType.getName());
                ticketTypeToCreate.setPrice(ticketType.getPrice());
                ticketTypeToCreate.setDescription(ticketType.getDescription());
                ticketTypeToCreate.setTotalAvailable(ticketType.getTotalAvailable());
                ticketTypeToCreate.setEvent(eventToCreate);
                return ticketTypeToCreate;
            }
        ).toList();


        
        eventToCreate.setName(event.getName());
        eventToCreate.setStart(event.getStart());
        eventToCreate.setEnd(event.getEnd());
        eventToCreate.setVenue(event.getVenue());
        eventToCreate.setSalesStart(event.getSalesStart());
        eventToCreate.setSalesEnd(event.getSalesEnd());
        eventToCreate.setStatus(event.getStatus());
        eventToCreate.setOrganizer(organizer);
        eventToCreate.setTicketTypes(ticketTypesToCreate);

        return eventRepository.save(eventToCreate);


        
    }

    @Override
    public Page<Event> listEventForOrganizer(UUID organizerId, Pageable pageable) {

        return eventRepository.findByOrganizerId(organizerId, pageable);
    }

    @Override
    public Optional<Event> getEventForOrganizer(UUID organizerId, UUID id) {
        return eventRepository.findByOrganizerIdAndId(organizerId, id);
    }

    @Override
    @Transactional
    public Event updateEventForOrganizer(UUID organizerId, UUID id, UpdateEventRequest event) {
        if(null==event.getId()){
            throw new EventUpdateException("Event ID cannot be empty");
        }


        if(!id.equals(event.getId())){
            throw new EventUpdateException("Provided IDs do not Match");
        }

        Event existingEvent=eventRepository.
            findByOrganizerIdAndId(organizerId,id)
            .orElseThrow(()->new EventNotFoundException(
                String.format("Event with ID '%s' does not exists",id))
            );

            existingEvent.setName(event.getName());
            existingEvent.setStart(event.getStart());
            existingEvent.setEnd(event.getEnd());
            existingEvent.setVenue(event.getVenue());
            existingEvent.setSalesStart(event.getSalesStart());
            existingEvent.setSalesEnd(event.getSalesEnd());
            existingEvent.setStatus(event.getStatus());

            Set<UUID>requestTicketTypeIds = 
            event.getTicketTypes()
            .stream()
            .map(UpdateTicketTypeRequest::getId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());

            existingEvent.getTicketTypes()
            .removeIf(existingTicketType->!requestTicketTypeIds.contains(existingTicketType.getId()));

            Map<UUID, TicketType> existingTicketTypesIndex = existingEvent.getTicketTypes().stream()
        .collect(Collectors.toMap(TicketType::getId, Function.identity()));

    for (UpdateTicketTypeRequest ticketType : event.getTicketTypes()) {
      if (null == ticketType.getId()) {
        // Create
        TicketType ticketTypeToCreate = new TicketType();
        ticketTypeToCreate.setName(ticketType.getName());
        ticketTypeToCreate.setPrice(ticketType.getPrice());
        ticketTypeToCreate.setDescription(ticketType.getDescription());
        ticketTypeToCreate.setTotalAvailable(ticketType.getTotalAvailable());
        ticketTypeToCreate.setEvent(existingEvent);
        existingEvent.getTicketTypes().add(ticketTypeToCreate);

      } else if (existingTicketTypesIndex.containsKey(ticketType.getId())) {
        // Update
        TicketType existingTicketType = existingTicketTypesIndex.get(ticketType.getId());
        existingTicketType.setName(ticketType.getName());
        existingTicketType.setPrice(ticketType.getPrice());
        existingTicketType.setDescription(ticketType.getDescription());
        existingTicketType.setTotalAvailable(ticketType.getTotalAvailable());
      } else {
        throw new TicketTypeNotFoundException(String.format(
            "Ticket type with ID '%s' does not exist", ticketType.getId()
        ));
      }
    }

    return eventRepository.save(existingEvent);
            
    }

    @Override
    @Transactional
    public void deleteEventForOrganizer(UUID organizerId, UUID id) {
        getEventForOrganizer(organizerId, id).ifPresent(eventRepository::delete);
    }
    
    @Override
    public Page<Event> listPublishedEvents(Pageable pageable) {
        return eventRepository.findByStatus(EventStatusEnum.PUBLISHED, pageable);
    }


    @Override
    public Page<Event> searchPublishedEvents(String query, Pageable pageable) {
    return eventRepository.searchEvents(query, pageable);
    }

     @Override
  public Optional<Event> getPublishedEvent(UUID id) {
    return eventRepository.findByIdAndStatus(id, EventStatusEnum.PUBLISHED);
  }
       
}
