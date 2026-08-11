package com.saketh.moviereservationsystem.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ReservationRequest {

    @NotNull
    private Long showtimeId;

    @NotEmpty
    private List<SeatSelection> seats;
}