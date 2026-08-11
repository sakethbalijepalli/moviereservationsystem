package com.saketh.moviereservationsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class ScreenResponse {
    private Long id;
    private String name;
    private Integer totalSeats;
    private List<SeatResponse> seats;
}