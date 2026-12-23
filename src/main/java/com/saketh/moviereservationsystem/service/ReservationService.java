package com.saketh.moviereservationsystem.service;

import com.saketh.moviereservationsystem.dto.ReservationRequest;
import com.saketh.moviereservationsystem.dto.ReservationResponse;
import com.saketh.moviereservationsystem.dto.SeatResponse;
import com.saketh.moviereservationsystem.entity.*;
import com.saketh.moviereservationsystem.exception.*;
import com.saketh.moviereservationsystem.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final ReservationSeatRepository reservationSeatRepository;
    private final SeatRepository seatRepository;
    private final ShowtimeRepository showtimeRepository;
    private final int holdDurationMinutes;

    public ReservationService(
            ReservationRepository reservationRepository,
            ReservationSeatRepository reservationSeatRepository,
            SeatRepository seatRepository,
            ShowtimeRepository showtimeRepository,
            @Value("${reservation.hold-duration-minutes}") int holdDurationMinutes) {
        this.reservationRepository = reservationRepository;
        this.reservationSeatRepository = reservationSeatRepository;
        this.seatRepository = seatRepository;
        this.showtimeRepository = showtimeRepository;
        this.holdDurationMinutes = holdDurationMinutes;
    }

    public List<SeatResponse> getAvailableSeats(Long showtimeId) {
        Showtime showtime = showtimeRepository.findById(showtimeId)
                .orElseThrow(() -> new ShowtimeNotFoundException("Showtime not found for the provided id" + showtimeId));
        List<Seat> seatList = seatRepository.findByScreenId(showtime.getScreen().getId());

        List<Long> bookedSeats = reservationSeatRepository.findBookedSeatIdsForShowtime(showtimeId);

        List<Seat> filteredSeats = seatList.stream().filter(seat -> !bookedSeats.contains(seat.getId())).toList();

        return filteredSeats.stream()
                .map(s -> new SeatResponse(s.getId(), s.getRowLabel(), s.getSeatNumber())).toList();
    }

    @Transactional
    public ReservationResponse createReservation(ReservationRequest request, User currentUser) {
        Showtime showtime = showtimeRepository.findById(request.getShowtimeId())
                .orElseThrow(() -> new ShowtimeNotFoundException("Showtime not found for the given id " + request.getShowtimeId()));

        Set<Long> resolvedSeatIds = request.getSeats().stream()
                .map(selection -> seatRepository.findByScreenIdAndRowLabelAndSeatNumber(
                                showtime.getScreen().getId(), selection.getRowLabel(), selection.getSeatNumber())
                        .orElseThrow(() -> new SeatNotAvailableException(
                                "Seat " + selection.getRowLabel() + selection.getSeatNumber() + " does not exist on this screen")))
                .map(Seat::getId)
                .collect(Collectors.toSet());

        List<Seat> lockedSeats = seatRepository.findAllByIdForUpdate(resolvedSeatIds);

        if (lockedSeats.size() != resolvedSeatIds.size()) {
            throw new SeatNotAvailableException("One or more requested seats have been sold out");
        }

        // Still holding the seat locks, so nobody else can be releasing or taking these seats.
        reservationRepository.expireLapsedHolds(showtime.getId(), resolvedSeatIds);

        List<Long> bookedSeatIdsForShowtime = reservationSeatRepository.findBookedSeatIdsForShowtime(showtime.getId());
        boolean hasAlreadyBookedSeats = bookedSeatIdsForShowtime.stream()
                .anyMatch(resolvedSeatIds::contains);

        if (hasAlreadyBookedSeats) {
            throw new SeatNotAvailableException("One or more selected seats are already booked.");
        }

        reservationSeatRepository.deleteReleasedSeats(showtime.getId(), resolvedSeatIds);

        Reservation newReservation = new Reservation();
        newReservation.setUser(currentUser);
        newReservation.setShowtime(showtime);
        newReservation.setStatus(ReservationStatus.PENDING);
        newReservation.setTotalAmount(showtime.getPrice().multiply(BigDecimal.valueOf(lockedSeats.size())));
        newReservation.setExpiresAt(OffsetDateTime.now().plusMinutes(holdDurationMinutes));

        Reservation savedReservation = reservationRepository.save(newReservation);

        List<ReservationSeat> reservationSeats = lockedSeats.stream()
                .map(seat -> {
                    ReservationSeat reservationSeat = new ReservationSeat();
                    reservationSeat.setReservation(savedReservation);
                    reservationSeat.setSeat(seat);
                    reservationSeat.setShowtime(showtime);
                    reservationSeat.setPriceAtBooking(showtime.getPrice());
                    return reservationSeat;
                }).toList();

        List<ReservationSeat> savedReservationSeats = reservationSeatRepository.saveAll(reservationSeats);

        return toResponse(savedReservation, savedReservationSeats);
    }

    @Transactional
    public ReservationResponse confirmReservation(Long reservationId, User currentUser) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ReservationNotFoundException("Reservation not found for the reservation id " + reservationId));

        if (!Objects.equals(reservation.getUser().getId(), currentUser.getId())) {
            throw new UnauthorizedReservationAccessException("Unauthorized user, not allowed.");
        }

        int rows = reservationRepository.confirmIfStillValid(reservationId);
        if (rows == 0) {
            throw new ReservationExpiredException("Reservation has already expired");
        }
        reservation.setStatus(ReservationStatus.CONFIRMED);
        reservation.setExpiresAt(null);
        List<ReservationSeat> reservationSeatList = reservationSeatRepository.findByReservationId(reservationId);

        return toResponse(reservation, reservationSeatList);
    }

    public List<ReservationResponse> getMyReservations(User currentUser) {
        List<Reservation> reservations = reservationRepository.findByUserId(currentUser.getId());

        return reservations.stream()
                .map(reservation -> {
                    List<ReservationSeat> seats = reservationSeatRepository.findByReservationId(reservation.getId());
                    return toResponse(reservation, seats);
                })
                .toList();
    }

    @Transactional
    public void cancelReservation(Long reservationId, User currentUser) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ReservationNotFoundException("Reservation not found for the reservation id " + reservationId));

        if (!Objects.equals(reservation.getUser().getId(), currentUser.getId())) {
            throw new UnauthorizedReservationAccessException("Unauthorized user, not allowed.");
        }

        if (!reservation.getShowtime().getStartTime().isAfter(OffsetDateTime.now())) {
            throw new ReservationCancellationException("Cannot cancel a reservation for a showtime that has already started");
        }

        if (reservation.getStatus() == ReservationStatus.CANCELLED
                || reservation.getStatus() == ReservationStatus.EXPIRED) {
            throw new ReservationCancellationException("This reservation is not active");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);
    }

    private ReservationResponse toResponse(Reservation reservation, List<ReservationSeat> reservationSeats) {
        List<SeatResponse> seatResponses = reservationSeats.stream()
                .map(rs -> new SeatResponse(rs.getSeat().getId(), rs.getSeat().getRowLabel(), rs.getSeat().getSeatNumber()))
                .toList();

        return new ReservationResponse(
                reservation.getId(),
                reservation.getShowtime().getId(),
                reservation.getShowtime().getMovie().getTitle(),
                reservation.getShowtime().getStartTime(),
                reservation.getStatus().name(),
                reservation.getTotalAmount(),
                reservation.getExpiresAt(),
                reservation.getCreatedAt(),
                seatResponses
        );
    }
}