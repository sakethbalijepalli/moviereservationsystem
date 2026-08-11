package com.saketh.moviereservationsystem.controller;

import com.saketh.moviereservationsystem.dto.ShowtimeRequest;
import com.saketh.moviereservationsystem.dto.ShowtimeResponse;
import com.saketh.moviereservationsystem.service.ShowtimeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/showtimes")
public class ShowtimeController {

    private final ShowtimeService showtimeService;

    public ShowtimeController(ShowtimeService showtimeService) {
        this.showtimeService = showtimeService;
    }

    @PostMapping
    public ResponseEntity<ShowtimeResponse> createShowtime(@Valid @RequestBody ShowtimeRequest request) {
        ShowtimeResponse showtimeResponse = showtimeService.createShowtime(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(showtimeResponse);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ShowtimeResponse> getShowtimeById(@PathVariable Long id) {
        ShowtimeResponse showtimeResponse = showtimeService.getShowtimeById(id);
        return ResponseEntity.status(HttpStatus.OK).body(showtimeResponse);
    }

    @GetMapping
    public ResponseEntity<List<ShowtimeResponse>> getAllShowtimes(
            @RequestParam(required = false) LocalDate date) {
        List<ShowtimeResponse> showtimeList;
        if (date != null) {
            showtimeList = showtimeService.getShowtimesByDate(date);
        } else {
            showtimeList = showtimeService.getAllShowtimes();
        }
        return ResponseEntity.ok(showtimeList);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteShowtime(@PathVariable Long id) {
        showtimeService.deleteShowtime(id);
        return ResponseEntity.noContent().build();
    }
}