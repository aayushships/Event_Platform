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
import com.dev.Event_Platform.domain.dtos.CreateEventRequestDto;
import com.dev.Event_Platform.domain.dtos.CreateEventResponseDto;
import com.dev.Event_Platform.domain.dtos.ListEventResponseDto;
import com.dev.Event_Platform.domain.entities.Event;
import com.dev.Event_Platform.mappers.EventMapper;
import com.dev.Event_Platform.services.EventService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping(params = "/api/v1/events")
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


        @GetMapping("path")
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
        
    
     
}
