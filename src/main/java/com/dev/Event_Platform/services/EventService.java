package com.dev.Event_Platform.services;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.dev.Event_Platform.domain.CreateEventRequest;
import com.dev.Event_Platform.domain.entities.Event;

public interface EventService {
    Event createEvent(UUID organizerId,CreateEventRequest event);
    Page<Event> listEventForOrganizer(UUID organizerId,Pageable pageable);
    

}
