package com.saketh.moviereservationsystem.repository;

import com.saketh.moviereservationsystem.entity.Seat;
import org.springframework.data.jpa.repository.JpaRepository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface SeatRepository extends JpaRepository<Seat, Long> {
    List<Seat> findByScreenId(Long screenId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Seat s WHERE s.id IN :seatIds")
    List<Seat> findAllByIdForUpdate(@Param("seatIds") Set<Long> seatIds);

    Optional<Seat> findByScreenIdAndRowLabelAndSeatNumber(Long screenId, String rowLabel, Integer seatNumber);
}