package com.saketh.moviereservationsystem.repository;

import com.saketh.moviereservationsystem.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByUserId(Long userId);

    @Modifying
    @Query("UPDATE Reservation r SET r.status = 'CONFIRMED' " +
            "WHERE r.id = :id AND r.status = 'PENDING' AND r.expiresAt > CURRENT_TIMESTAMP")
    int confirmIfStillValid(@Param("id") Long id);

    @Modifying
    @Query("UPDATE Reservation r SET r.status = 'EXPIRED' " +
            "WHERE r.status = 'PENDING' AND r.expiresAt < CURRENT_TIMESTAMP")
    int expireStalePending();

    /**
     * Expires lapsed holds on the given seats. If one is being confirmed right now, this waits for
     * that transaction and then sees its result, so a confirmed booking can never lose its seats.
     */
    @Modifying
    @Query("UPDATE Reservation r SET r.status = 'EXPIRED' " +
            "WHERE r.status = 'PENDING' AND r.expiresAt <= CURRENT_TIMESTAMP " +
            "AND r.id IN (SELECT rs.reservation.id FROM ReservationSeat rs " +
            "WHERE rs.showtime.id = :showtimeId AND rs.seat.id IN :seatIds)")
    int expireLapsedHolds(@Param("showtimeId") Long showtimeId, @Param("seatIds") Set<Long> seatIds);

    @Query("SELECT COALESCE(SUM(r.totalAmount), 0) FROM Reservation r WHERE r.status = 'CONFIRMED'")
    BigDecimal getTotalRevenue();

    @Query("SELECT COALESCE(SUM(r.totalAmount), 0) FROM Reservation r WHERE r.status = 'CONFIRMED' AND r.createdAt BETWEEN :start AND :end")
    BigDecimal getTotalRevenueBetween(@Param("start") OffsetDateTime start, @Param("end") OffsetDateTime end);
}