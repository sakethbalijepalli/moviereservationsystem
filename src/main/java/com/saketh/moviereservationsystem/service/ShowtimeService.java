package com.saketh.moviereservationsystem.service;

import com.saketh.moviereservationsystem.dto.ShowtimeRequest;
import com.saketh.moviereservationsystem.dto.ShowtimeResponse;
import com.saketh.moviereservationsystem.entity.Movie;
import com.saketh.moviereservationsystem.entity.Screen;
import com.saketh.moviereservationsystem.entity.Showtime;
import com.saketh.moviereservationsystem.exception.*;
import com.saketh.moviereservationsystem.repository.MovieRepository;
import com.saketh.moviereservationsystem.repository.ScreenRepository;
import com.saketh.moviereservationsystem.repository.ShowtimeRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ShowtimeService {

    private final ShowtimeRepository showtimeRepository;
    private final MovieRepository movieRepository;
    private final ScreenRepository screenRepository;

    public ShowtimeService(ShowtimeRepository showtimeRepository, MovieRepository movieRepository, ScreenRepository screenRepository) {
        this.showtimeRepository = showtimeRepository;
        this.movieRepository = movieRepository;
        this.screenRepository = screenRepository;
    }

    public ShowtimeResponse createShowtime(ShowtimeRequest request) {
        if (!request.getEndTime().isAfter(request.getStartTime())) {
            throw new InvalidShowtimeException("End time must be after start time");
        }

        Movie movie = movieRepository.findById(request.getMovieId())
                .orElseThrow(() -> new MovieNotFoundException("Movie not found for the id " + request.getMovieId()));

        Screen screen = screenRepository.findById(request.getScreenId())
                .orElseThrow(() -> new ScreenNotFoundException("Screen not found for the id " + request.getScreenId()));

        List<Showtime> overlapping = showtimeRepository.findOverlappingShowtimes(
                request.getScreenId(), request.getStartTime(), request.getEndTime());
        if (!overlapping.isEmpty()) {
            throw new ShowtimeOverlapException("This screen already has a showtime overlapping that time range");
        }

        Showtime showtime = new Showtime();
        showtime.setMovie(movie);
        showtime.setScreen(screen);
        showtime.setStartTime(request.getStartTime());
        showtime.setEndTime(request.getEndTime());
        Showtime savedShowtime = showtimeRepository.save(showtime);

        return toResponse(savedShowtime);
    }

    public ShowtimeResponse getShowtimeById(Long id) {
        Showtime showtime = showtimeRepository.findById(id)
                .orElseThrow(() -> new ShowtimeNotFoundException("Showtime not found for id " + id));
        return toResponse(showtime);
    }

    public List<ShowtimeResponse> getAllShowtimes() {
        return showtimeRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public void deleteShowtime(Long id) {
        if (!showtimeRepository.existsById(id)) {
            throw new ShowtimeNotFoundException("Showtime not found for id " + id);
        }
        showtimeRepository.deleteById(id);
    }

    private ShowtimeResponse toResponse(Showtime showtime) {
        return new ShowtimeResponse(
                showtime.getId(),
                showtime.getMovie().getId(),
                showtime.getMovie().getTitle(),
                showtime.getScreen().getId(),
                showtime.getScreen().getName(),
                showtime.getStartTime(),
                showtime.getEndTime()
        );
    }
}