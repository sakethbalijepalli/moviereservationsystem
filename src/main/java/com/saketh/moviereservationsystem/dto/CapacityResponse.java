package com.saketh.moviereservationsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CapacityResponse {
    private Long showtimeId;
    private String movieTitle;
    private int bookedSeats;
    private int totalSeats;
    private double capacityPercentage;
}