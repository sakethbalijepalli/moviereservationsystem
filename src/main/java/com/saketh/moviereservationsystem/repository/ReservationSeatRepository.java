package com.saketh.moviereservationsystem.repository;

import com.saketh.moviereservationsystem.entity.ReservationSeat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Set;

public interface ReservationSeatRepository extends JpaRepository<ReservationSeat, Long> {

    @Query("SELECT rs.seat.id FROM ReservationSeat rs " +
            "WHERE rs.showtime.id = :showtimeId " +
            "AND (rs.reservation.status = 'CONFIRMED' " +
            "OR (rs.reservation.status = 'PENDING' AND rs.reservation.expiresAt > CURRENT_TIMESTAMP))")
    List<Long> findBookedSeatIdsForShowtime(@Param("showtimeId") Long showtimeId);

    /**
     * Removes seat rows left behind by expired and cancelled reservations. Without this the unique
     * constraint on (showtime_id, seat_id) would keep refusing a seat that is free again.
     */
    @Modifying
    @Query("DELETE FROM ReservationSeat rs " +
            "WHERE rs.showtime.id = :showtimeId AND rs.seat.id IN :seatIds " +
            "AND rs.reservation.id IN (SELECT r.id FROM Reservation r WHERE r.status IN ('EXPIRED', 'CANCELLED'))")
    int deleteReleasedSeats(@Param("showtimeId") Long showtimeId, @Param("seatIds") Set<Long> seatIds);

    List<ReservationSeat> findByReservationId(Long reservationId);
}