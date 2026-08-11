package com.saketh.moviereservationsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@AllArgsConstructor
public class RevenueResponse {
    private BigDecimal totalRevenue;
    private LocalDate periodStart;
    private LocalDate periodEnd;
}