package com.dev.Event_Platform.controllers;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.dev.Event_Platform.domain.dtos.GetPublishedEventDetailsResponseDto;
import com.dev.Event_Platform.domain.dtos.ListPublishedEventResponseDto;
import com.dev.Event_Platform.domain.entities.Event;
import com.dev.Event_Platform.mappers.EventMapper;
import com.dev.Event_Platform.services.EventService;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;


@RestController
@RequestMapping(path = "/api/v1/published-events")
@RequiredArgsConstructor
public class PublishedEventController {

    private final EventService eventService;
    private final EventMapper eventMapper;

    @GetMapping
    public ResponseEntity<Page<ListPublishedEventResponseDto>> listPublishEvents(
    @RequestParam(required = false) String q,
    Pageable pageable){
        Page<Event> events;
        if(null!=q&&!q.trim().isEmpty()){
            events = eventService.searchPublishedEvents(q, pageable);
        }else{
            events = eventService.listPublishedEvents(pageable);
        }
        return ResponseEntity.ok(
        events.map(eventMapper::toListPublishedEventResponseDto));
    }


    @GetMapping(path = "/{eventId}")
  public ResponseEntity<GetPublishedEventDetailsResponseDto> getPublishedEventDetails(
      @PathVariable UUID eventId
  ) {
    return eventService.getPublishedEvent(eventId)
        .map(eventMapper::toGetPublishedEventDetailsResponseDto)
        .map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
  }





}
