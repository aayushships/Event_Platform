package com.dev.Event_Platform.domain.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateTicketTypeRequestDto {
    
    @NotBlank(message = "Ticket name is required")
    private String name;

    @NotNull(message = "Price is required")
    private Double price;

    private String description;
    private Integer totalAvailable;
}
