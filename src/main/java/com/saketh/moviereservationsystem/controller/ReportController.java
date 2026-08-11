package com.saketh.moviereservationsystem.controller;

import com.saketh.moviereservationsystem.dto.CapacityResponse;
import com.saketh.moviereservationsystem.dto.RevenueResponse;
import com.saketh.moviereservationsystem.service.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/admin/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/revenue")
    public ResponseEntity<RevenueResponse> getRevenue(
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate) {
        RevenueResponse revenueResponse = reportService.getRevenue(startDate,endDate);
        return ResponseEntity.ok(revenueResponse);
    }

    @GetMapping("/showtimes/{id}/capacity")
    public ResponseEntity<CapacityResponse> getShowtimeCapacity(@PathVariable Long id) {
        CapacityResponse capacityResponse = reportService.getShowtimeCapacity(id);
        return ResponseEntity.ok(capacityResponse);
    }
}