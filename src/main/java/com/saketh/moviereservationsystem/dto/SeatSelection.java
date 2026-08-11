package com.saketh.moviereservationsystem.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SeatSelection {

    @NotBlank
    private String rowLabel;

    @NotNull
    @Positive
    private Integer seatNumber;
}