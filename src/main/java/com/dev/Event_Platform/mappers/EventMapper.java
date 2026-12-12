package com.dev.Event_Platform.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import com.dev.Event_Platform.domain.CreateEventRequest;
import com.dev.Event_Platform.domain.CreateTicketTypeRequest;
import com.dev.Event_Platform.domain.dtos.CreateEventRequestDto;
import com.dev.Event_Platform.domain.dtos.CreateEventResponseDto;
import com.dev.Event_Platform.domain.dtos.CreateTicketTypeRequestDto;
import com.dev.Event_Platform.domain.entities.Event;

@Mapper(componentModel = "spring",unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface EventMapper {

    CreateTicketTypeRequest fromDto(CreateTicketTypeRequestDto dto);
    CreateEventRequest fromDto(CreateEventRequestDto dto);
    CreateEventResponseDto toDto(Event event);

    

}
