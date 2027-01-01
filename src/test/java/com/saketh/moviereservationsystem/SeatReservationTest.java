package com.saketh.moviereservationsystem;

import com.saketh.moviereservationsystem.dto.ReservationRequest;
import com.saketh.moviereservationsystem.dto.SeatSelection;
import com.saketh.moviereservationsystem.entity.User;
import com.saketh.moviereservationsystem.exception.ReservationExpiredException;
import com.saketh.moviereservationsystem.exception.SeatNotAvailableException;
import com.saketh.moviereservationsystem.repository.UserRepository;
import com.saketh.moviereservationsystem.service.ReservationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.*;

/** Runs against a real PostgreSQL, because row locks and constraints are what is being tested. */
@SpringBootTest(properties = {
        "spring.datasource.url=${TEST_DATABASE_URL:jdbc:postgresql://localhost:5432/movie_reservation_test}",
        "spring.jpa.show-sql=false",
        "demo.seed.enabled=false"
})
class SeatReservationTest {

    @Autowired ReservationService service;
    @Autowired UserRepository users;
    @Autowired JdbcTemplate jdbc;

    User user;
    long showtimeId;

    @BeforeEach
    void oneShowtimeWithOneSeat() {
        String tag = String.valueOf(System.nanoTime());
        Long userId = jdbc.queryForObject(
                "INSERT INTO users (email, password_hash, role) VALUES (?, 'x', 'REGULAR') RETURNING id",
                Long.class, tag + "@example.com");
        user = users.findById(userId).orElseThrow();
        Long movieId = jdbc.queryForObject("INSERT INTO movies (title, duration_minutes) VALUES ('Test', 120) RETURNING id", Long.class);
        Long screenId = jdbc.queryForObject("INSERT INTO screens (name, total_seats) VALUES (?, 1) RETURNING id", Long.class, tag);
        jdbc.update("INSERT INTO seats (screen_id, row_label, seat_number) VALUES (?, 'F', 7)", screenId);
        showtimeId = jdbc.queryForObject(
                "INSERT INTO showtimes (movie_id, screen_id, start_time, end_time, price) " +
                        "VALUES (?, ?, now() + interval '1 day', now() + interval '1 day 2 hours', 200) RETURNING id",
                Long.class, movieId, screenId);
    }

    @Test
    void fortyBuyersOneTicket() throws Exception {
        CountDownLatch go = new CountDownLatch(1);
        List<Future<Boolean>> results = new ArrayList<>();
        ExecutorService pool = Executors.newFixedThreadPool(40);
        try {
            for (int i = 0; i < 40; i++) {
                results.add(pool.submit(() -> {
                    go.await();
                    try {
                        reserve();
                        return true;
                    } catch (SeatNotAvailableException e) {
                        return false;
                    }
                }));
            }
            go.countDown();
            int sold = 0;
            for (Future<Boolean> result : results) if (result.get()) sold++;
            assertEquals(1, sold);
        } finally {
            pool.shutdownNow();
        }
        assertEquals(1, seatRows());
    }

    @Test
    void aLiveHoldBlocksTheSeat() {
        reserve();
        assertThrows(SeatNotAvailableException.class, this::reserve);
    }

    @Test
    void aLapsedHoldFreesTheSeatWithoutWaitingForTheSweep() {
        long first = reserve();
        lapse(first);

        long second = reserve();

        assertNotEquals(first, second);
        assertEquals("EXPIRED", status(first));
        assertEquals(1, seatRows());
        assertThrows(ReservationExpiredException.class, () -> service.confirmReservation(first, user));
    }

    @Test
    void aHoldExpiredByTheSweepFreesTheSeat() {
        long first = reserve();
        jdbc.update("UPDATE reservations SET status = 'EXPIRED' WHERE id = ?", first);
        assertNotEquals(first, reserve());
    }

    @Test
    void aCancelledBookingFreesTheSeat() {
        long first = reserve();
        service.confirmReservation(first, user);
        service.cancelReservation(first, user);
        assertNotEquals(first, reserve());
    }

    @Test
    void aConfirmedBookingNeverLosesItsSeat() {
        long first = reserve();
        service.confirmReservation(first, user);
        assertThrows(SeatNotAvailableException.class, this::reserve);
        assertEquals("CONFIRMED", status(first));
        assertEquals(1, seatRows());
    }

    private long reserve() {
        SeatSelection seat = new SeatSelection();
        seat.setRowLabel("F");
        seat.setSeatNumber(7);
        ReservationRequest request = new ReservationRequest();
        request.setShowtimeId(showtimeId);
        request.setSeats(List.of(seat));
        return service.createReservation(request, user).getId();
    }

    private void lapse(long id) {
        jdbc.update("UPDATE reservations SET expires_at = now() - interval '1 second' WHERE id = ?", id);
    }

    private String status(long id) {
        return jdbc.queryForObject("SELECT status FROM reservations WHERE id = ?", String.class, id);
    }

    private int seatRows() {
        return jdbc.queryForObject("SELECT count(*) FROM reservation_seats WHERE showtime_id = ?", Integer.class, showtimeId);
    }
}
