package com.dev.Event_Platform.services;

import java.util.UUID;

import com.dev.Event_Platform.domain.CreateEventRequest;
import com.dev.Event_Platform.domain.entities.Event;

public interface EventService {
    Event createEvent(UUID organizerId
        ,CreateEventRequest event);

}
