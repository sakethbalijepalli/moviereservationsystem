package com.saketh.moviereservationsystem.service;

import com.saketh.moviereservationsystem.dto.CapacityResponse;
import com.saketh.moviereservationsystem.dto.RevenueResponse;
import com.saketh.moviereservationsystem.entity.Showtime;
import com.saketh.moviereservationsystem.exception.InvalidReportRequestException;
import com.saketh.moviereservationsystem.exception.ShowtimeNotFoundException;
import com.saketh.moviereservationsystem.repository.ReservationRepository;
import com.saketh.moviereservationsystem.repository.ReservationSeatRepository;
import com.saketh.moviereservationsystem.repository.ShowtimeRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;

@Service
public class ReportService {

    private final ReservationRepository reservationRepository;
    private final ReservationSeatRepository reservationSeatRepository;
    private final ShowtimeRepository showtimeRepository;

    public ReportService(ReservationRepository reservationRepository, ReservationSeatRepository reservationSeatRepository, ShowtimeRepository showtimeRepository) {
        this.reservationRepository = reservationRepository;
        this.reservationSeatRepository = reservationSeatRepository;
        this.showtimeRepository = showtimeRepository;
    }

    public RevenueResponse getRevenue(LocalDate startDate, LocalDate endDate) {

        if(startDate == null && endDate == null){
           BigDecimal total =  reservationRepository.getTotalRevenue();
            return new RevenueResponse(total,null,null);
        }
        if(startDate != null && endDate != null){
            OffsetDateTime start = startDate.atStartOfDay(ZoneId.systemDefault()).toOffsetDateTime();
            OffsetDateTime end = endDate.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toOffsetDateTime();
            BigDecimal total = reservationRepository.getTotalRevenueBetween(start,end);
            return new RevenueResponse(total,startDate,endDate);
        }
        throw new InvalidReportRequestException("startDate and endDate must be provided together, or neither");
    }

    public CapacityResponse getShowtimeCapacity(Long showtimeId) {
        Showtime showtime = showtimeRepository.findById(showtimeId)
                .orElseThrow(() -> new ShowtimeNotFoundException("Showtime not found for the given id " + showtimeId));
        int totalSeats = showtime.getScreen().getTotalSeats();
        int bookedSeats = reservationSeatRepository.findBookedSeatIdsForShowtime(showtimeId).size();
        double percentage = (bookedSeats * 100.00) / totalSeats;
        return new CapacityResponse(showtimeId,showtime.getMovie().getTitle(),bookedSeats,totalSeats,percentage);
    }
}