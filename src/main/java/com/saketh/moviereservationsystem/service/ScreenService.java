package com.saketh.moviereservationsystem.service;

import com.saketh.moviereservationsystem.dto.ScreenRequest;
import com.saketh.moviereservationsystem.dto.ScreenResponse;
import com.saketh.moviereservationsystem.dto.SeatResponse;
import com.saketh.moviereservationsystem.entity.Screen;
import com.saketh.moviereservationsystem.entity.Seat;
import com.saketh.moviereservationsystem.exception.ScreenNotFoundException;
import com.saketh.moviereservationsystem.repository.ScreenRepository;
import com.saketh.moviereservationsystem.repository.SeatRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class ScreenService {

    private final ScreenRepository screenRepository;
    private final SeatRepository seatRepository;

    public ScreenService(ScreenRepository screenRepository, SeatRepository seatRepository) {
        this.screenRepository = screenRepository;
        this.seatRepository = seatRepository;
    }

    @Transactional
    public ScreenResponse createScreen(ScreenRequest request) {
        List<String> rowLabelList = request.getRowLabels();
        int seatsPerRow = request.getSeatsPerRow();

        Screen screen = new Screen();
        screen.setName(request.getName());
        screen.setTotalSeats(rowLabelList.size() * seatsPerRow);
        Screen savedScreen = screenRepository.save(screen);

        List<Seat> seatList = new ArrayList<>();
        for (String rowLabel : rowLabelList) {
            for (int seatNumber = 1; seatNumber <= seatsPerRow; seatNumber++) {
                Seat seat = new Seat();
                seat.setScreen(savedScreen);
                seat.setRowLabel(rowLabel);
                seat.setSeatNumber(seatNumber);
                seatList.add(seat);
            }
        }
        List<Seat> savedSeats = seatRepository.saveAll(seatList);

        return new ScreenResponse(
                savedScreen.getId(),
                savedScreen.getName(),
                savedScreen.getTotalSeats(),
                toSeatResponseList(savedSeats)
        );
    }

    public ScreenResponse getScreenById(Long id) {
        Screen screen = screenRepository.findById(id)
                .orElseThrow(() -> new ScreenNotFoundException("Screen not found for id " + id));
        List<Seat> seats = seatRepository.findByScreenId(id);
        return new ScreenResponse(screen.getId(), screen.getName(), screen.getTotalSeats(), toSeatResponseList(seats));
    }

    public List<ScreenResponse> getAllScreens() {
        List<Screen> screens = screenRepository.findAll();
        return screens.stream()
                .map(screen -> {
                    List<Seat> seats = seatRepository.findByScreenId(screen.getId());
                    return new ScreenResponse(screen.getId(), screen.getName(), screen.getTotalSeats(), toSeatResponseList(seats));
                })
                .toList();
    }

    private List<SeatResponse> toSeatResponseList(List<Seat> seatList) {
        return seatList.stream()
                .map(s -> new SeatResponse(s.getId(), s.getRowLabel(), s.getSeatNumber()))
                .toList();
    }
}