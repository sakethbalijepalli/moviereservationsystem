package com.saketh.moviereservationsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Getter
@AllArgsConstructor
public class ReservationResponse {
    private Long id;
    private Long showtimeId;
    private String movieTitle;
    private OffsetDateTime showtimeStart;
    private String status;
    private BigDecimal totalAmount;
    private OffsetDateTime expiresAt;
    private OffsetDateTime createdAt;
    private List<SeatResponse> seats;
}