package com.dev.Event_Platform.domain.dtos;

import java.util.UUID;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetPublishedEventDetailsTicketTypesResponseDto {
 private UUID id;
  private String name;
  private Double price;
  private String description;
}
