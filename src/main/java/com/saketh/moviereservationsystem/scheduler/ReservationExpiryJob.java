package com.saketh.moviereservationsystem.scheduler;

import com.saketh.moviereservationsystem.repository.ReservationRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class ReservationExpiryJob {

    private final ReservationRepository reservationRepository;

    public ReservationExpiryJob(ReservationRepository reservationRepository) {
        this.reservationRepository = reservationRepository;
    }

    @Scheduled(fixedRate = 300000)
    @Transactional
    public void expireStaleReservations() {
        int rows = reservationRepository.expireStalePending();
        System.out.println(rows + " Rows modified after running the cron Job");
    }
}