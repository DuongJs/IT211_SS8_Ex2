package com.example.b2.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class BookTicketRequest {
    @NotBlank(message = "Flight number cannot be blank")
    private String flightNumber;

    @NotNull(message = "Passenger name cannot be null")
    @NotEmpty(message = "Passenger name cannot be empty")
    private String passengerName;
}
