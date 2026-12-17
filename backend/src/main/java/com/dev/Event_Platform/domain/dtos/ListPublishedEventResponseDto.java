package com.dev.Event_Platform.domain.dtos;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.Data;



@Data
public class ListPublishedEventResponseDto {

  private UUID id;
  private String name;
  private LocalDateTime start;
  private LocalDateTime end;
  private String venue;
}
