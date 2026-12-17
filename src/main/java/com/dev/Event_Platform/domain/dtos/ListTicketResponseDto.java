package com.dev.Event_Platform.domain.dtos;

import java.util.UUID;

import com.dev.Event_Platform.domain.entities.TicketStatusEnum;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ListTicketResponseDto {
  private UUID id;
  private TicketStatusEnum status;
  private ListEventTicketTypeResponseDto ticketType;
}