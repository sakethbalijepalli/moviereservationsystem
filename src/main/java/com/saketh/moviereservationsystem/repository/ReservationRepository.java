package com.saketh.moviereservationsystem.repository;

import com.saketh.moviereservationsystem.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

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

    @Query("SELECT COALESCE(SUM(r.totalAmount), 0) FROM Reservation r WHERE r.status = 'CONFIRMED'")
    BigDecimal getTotalRevenue();

    @Query("SELECT COALESCE(SUM(r.totalAmount), 0) FROM Reservation r WHERE r.status = 'CONFIRMED' AND r.createdAt BETWEEN :start AND :end")
    BigDecimal getTotalRevenueBetween(@Param("start") OffsetDateTime start, @Param("end") OffsetDateTime end);
}