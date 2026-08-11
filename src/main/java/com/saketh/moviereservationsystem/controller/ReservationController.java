package com.saketh.moviereservationsystem.controller;

import com.saketh.moviereservationsystem.dto.ReservationRequest;
import com.saketh.moviereservationsystem.dto.ReservationResponse;
import com.saketh.moviereservationsystem.dto.SeatResponse;
import com.saketh.moviereservationsystem.entity.User;
import com.saketh.moviereservationsystem.exception.InvalidTokenException;
import com.saketh.moviereservationsystem.repository.UserRepository;
import com.saketh.moviereservationsystem.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reservations")
public class ReservationController {

    private final ReservationService reservationService;
    private final UserRepository userRepository;

    public ReservationController(ReservationService reservationService, UserRepository userRepository) {
        this.reservationService = reservationService;
        this.userRepository = userRepository;
    }

    @GetMapping("/available-seats/{showtimeId}")
    public ResponseEntity<List<SeatResponse>> getAvailableSeats(@PathVariable Long showtimeId) {
        return ResponseEntity.ok(reservationService.getAvailableSeats(showtimeId));
    }

    @PostMapping
    public ResponseEntity<ReservationResponse> createReservation(
            @Valid @RequestBody ReservationRequest request,
            Authentication authentication) {
        User user = getCurrentUser(authentication);
        ReservationResponse reservationResponse = reservationService.createReservation(request,user);
        return ResponseEntity.status(HttpStatus.CREATED).body(reservationResponse);
    }

    @PostMapping("/{id}/confirm")
    public ResponseEntity<ReservationResponse> confirmReservation(
            @PathVariable Long id,
            Authentication authentication) {
        User user = getCurrentUser(authentication);
        return ResponseEntity.ok(reservationService.confirmReservation(id,user));
    }

    @GetMapping("/my")
    public ResponseEntity<List<ReservationResponse>> getMyReservations(Authentication authentication) {
        User user = getCurrentUser(authentication);
        List<ReservationResponse> reservationResponses = reservationService.getMyReservations(user);
        return ResponseEntity.ok(reservationResponses);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelReservation(
            @PathVariable Long id,
            Authentication authentication) {
        User user = getCurrentUser(authentication);
        reservationService.cancelReservation(id,user);
        return ResponseEntity.noContent().build();
    }

    private User getCurrentUser(Authentication authentication) {
        String email = authentication.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new InvalidTokenException("Authenticated user no longer exists"));
    }
}