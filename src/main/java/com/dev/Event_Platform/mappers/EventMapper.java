package com.dev.Event_Platform.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import com.dev.Event_Platform.domain.CreateEventRequest;
import com.dev.Event_Platform.domain.CreateTicketTypeRequest;
import com.dev.Event_Platform.domain.UpdateEventRequest;
import com.dev.Event_Platform.domain.UpdateTicketTypeRequest;
import com.dev.Event_Platform.domain.dtos.CreateEventRequestDto;
import com.dev.Event_Platform.domain.dtos.CreateEventResponseDto;
import com.dev.Event_Platform.domain.dtos.CreateTicketTypeRequestDto;
import com.dev.Event_Platform.domain.dtos.GetEventDetailsResponseDto;
import com.dev.Event_Platform.domain.dtos.GetEventDetailsTicketTypesResponseDto;
import com.dev.Event_Platform.domain.dtos.GetPublishedEventDetailsResponseDto;
import com.dev.Event_Platform.domain.dtos.GetPublishedEventDetailsTicketTypesResponseDto;
import com.dev.Event_Platform.domain.dtos.ListEventResponseDto;
import com.dev.Event_Platform.domain.dtos.ListEventTicketTypeResponseDto;
import com.dev.Event_Platform.domain.dtos.ListPublishedEventResponseDto;
import com.dev.Event_Platform.domain.dtos.UpdateEventRequestDto;
import com.dev.Event_Platform.domain.dtos.UpdateEventResponseDto;
import com.dev.Event_Platform.domain.dtos.UpdateTicketTypeRequestDto;
import com.dev.Event_Platform.domain.dtos.UpdateTicketTypeResponseDto;
import com.dev.Event_Platform.domain.entities.Event;
import com.dev.Event_Platform.domain.entities.TicketType;

@Mapper(componentModel = "spring",unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface EventMapper {

    CreateTicketTypeRequest fromDto(CreateTicketTypeRequestDto dto);
    CreateEventRequest fromDto(CreateEventRequestDto dto);
    CreateEventResponseDto toDto(Event event);

    ListEventTicketTypeResponseDto toDto(TicketType ticketType);

    ListEventResponseDto toListEventResponseDto(Event event);

    GetEventDetailsTicketTypesResponseDto toGetEventDetailsTicketTypeResponseDto(TicketType ticketType);

    GetEventDetailsResponseDto toGetEventDetailsResponseDto(Event event);

    UpdateTicketTypeRequest fromDto(UpdateTicketTypeRequestDto dto);

    UpdateEventRequest fromDto(UpdateEventRequestDto dto);

  UpdateTicketTypeResponseDto toUpdateTicketTypeResponseDto(TicketType ticketType);

  UpdateEventResponseDto toUpdateEventResponseDto(Event event);

  ListPublishedEventResponseDto toListPublishedEventResponseDto(Event event);

  GetPublishedEventDetailsTicketTypesResponseDto toGetPublishedEventDetailsTicketTypesResponseDto(TicketType ticketType);

  GetPublishedEventDetailsResponseDto toGetPublishedEventDetailsResponseDto(Event event);

}
