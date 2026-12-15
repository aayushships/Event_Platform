package com.dev.Event_Platform.controllers;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dev.Event_Platform.domain.CreateEventRequest;
import com.dev.Event_Platform.domain.UpdateEventRequest;
import com.dev.Event_Platform.domain.dtos.CreateEventRequestDto;
import com.dev.Event_Platform.domain.dtos.CreateEventResponseDto;
import com.dev.Event_Platform.domain.dtos.GetEventDetailsResponseDto;
import com.dev.Event_Platform.domain.dtos.ListEventResponseDto;
import com.dev.Event_Platform.domain.dtos.UpdateEventRequestDto;
import com.dev.Event_Platform.domain.dtos.UpdateEventResponseDto;
import com.dev.Event_Platform.domain.entities.Event;
import com.dev.Event_Platform.mappers.EventMapper;
import com.dev.Event_Platform.services.EventService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;



@RestController
@RequestMapping("/api/v1/events")
@RequiredArgsConstructor
public class EventController {
    private final EventMapper eventMapper;
    private final EventService eventService;

    @PostMapping
    public ResponseEntity<CreateEventResponseDto> createEvent(
        @AuthenticationPrincipal Jwt jwt,
        @Valid @RequestBody CreateEventRequestDto createEventRequestDto){

            CreateEventRequest createEventRequest = eventMapper.fromDto(createEventRequestDto);
            UUID userId = UUID.fromString(jwt.getSubject());

            Event createdEvent = eventService.createEvent(userId,createEventRequest);

            CreateEventResponseDto createEventResponseDto = eventMapper.toDto(createdEvent);
            return new ResponseEntity<>(createEventResponseDto,HttpStatus.CREATED);
             
        }

        @PutMapping(path = "/{eventId}")
         public ResponseEntity<UpdateEventResponseDto> UpdateEvent(
        @AuthenticationPrincipal Jwt jwt,@PathVariable UUID eventId,
        @Valid @RequestBody UpdateEventRequestDto updateEventRequestDto){

            UpdateEventRequest updateEventRequest = eventMapper.fromDto(updateEventRequestDto);
            UUID userId = UUID.fromString(jwt.getSubject());

            Event updatedEvent = eventService.updateEventForOrganizer(userId,eventId,updateEventRequest);

            UpdateEventResponseDto updateEventResponseDto = eventMapper.toUpdateEventResponseDto(updatedEvent);
             return ResponseEntity.ok(updateEventResponseDto);
        }


        @GetMapping
        public ResponseEntity<Page<ListEventResponseDto>> listEvent(
            @AuthenticationPrincipal Jwt jwt,Pageable pageable
        ) {
            UUID userId  = parserUserId(jwt);
            Page<Event> events = eventService.listEventForOrganizer(userId,pageable);
            return ResponseEntity.ok(
                events.map(eventMapper::toListEventResponseDto)
            );
        }

        private UUID parserUserId(Jwt jwt){
            return UUID.fromString(jwt.getSubject());
        }


        @GetMapping(path="/{eventId}")
        public ResponseEntity<GetEventDetailsResponseDto>getEvent(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID eventId
        ) {
            UUID userId = parserUserId(jwt);
            return eventService.getEventForOrganizer(userId, eventId)
            .map(eventMapper::toGetEventDetailsResponseDto)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
        }

        @DeleteMapping(path = "/{eventId}")
        public ResponseEntity<Void> deleteEvent(
        @AuthenticationPrincipal Jwt jwt,
        @PathVariable UUID eventId
        ){
            UUID userId = parserUserId(jwt);
            eventService.deleteEventForOrganizer(userId, eventId);
            return ResponseEntity.noContent().build();
        }
        
        
        
    
     
}
