package com.dev.Event_Platform.domain.dtos;

import java.util.UUID;

import com.dev.Event_Platform.domain.entities.TicketValidationMethod;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TicketValidationRequestDto {
  private UUID id;
  private TicketValidationMethod method;
}
