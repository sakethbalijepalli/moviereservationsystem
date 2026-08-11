package com.saketh.moviereservationsystem.service;

import com.saketh.moviereservationsystem.dto.GenreResponse;
import com.saketh.moviereservationsystem.dto.MovieRequest;
import com.saketh.moviereservationsystem.dto.MovieResponse;
import com.saketh.moviereservationsystem.entity.Genre;
import com.saketh.moviereservationsystem.entity.Movie;
import com.saketh.moviereservationsystem.exception.GenreNotFoundException;
import com.saketh.moviereservationsystem.exception.MovieNotFoundException;
import com.saketh.moviereservationsystem.repository.GenreRepository;
import com.saketh.moviereservationsystem.repository.MovieRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class MovieService {

    private final MovieRepository movieRepository;
    private final GenreRepository genreRepository;

    public MovieService(MovieRepository movieRepository, GenreRepository genreRepository) {
        this.movieRepository = movieRepository;
        this.genreRepository = genreRepository;
    }

    public MovieResponse createMovie(MovieRequest request) {
        List<Genre> foundGenres = genreRepository.findAllById(request.getGenreIds());
        if(foundGenres.size() != request.getGenreIds().size()){
            throw new GenreNotFoundException("one or more genre IDs don't exist");
        }

        Movie movie = new Movie();
        movie.setGenres(new HashSet<>(foundGenres));
        movie.setTitle(request.getTitle());
        movie.setDescription(request.getDescription());
        movie.setPosterUrl(request.getPosterUrl());
        movie.setDurationMinutes(request.getDurationMinutes());
        Movie savedMovie = movieRepository.save(movie);

        return toResponse(savedMovie);
    }

    public MovieResponse getMovieById(Long id) {
        Movie movie = movieRepository.findByIdWithGenres(id)
                .orElseThrow(() -> new MovieNotFoundException("Movie not found with the given id " + id));
        return toResponse(movie);
    }

    public List<MovieResponse> getAllMovies() {
        List<Movie> movieList = movieRepository.findAll();
        return movieList.stream()
                .map(this::toResponse)
                .toList();
    }

    public void deleteMovie(Long id) {
        if(!movieRepository.existsById(id)){
            throw new MovieNotFoundException("Movie with id does not exist " + id);
        }
        movieRepository.deleteById(id);
    }

    @Transactional
    public MovieResponse updateMovie(Long id, MovieRequest request) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new MovieNotFoundException("Movie not found for the given id " + id));
        List<Genre> foundGenres = genreRepository.findAllById(request.getGenreIds());

        if(request.getGenreIds().size() != foundGenres.size()){
            throw new GenreNotFoundException("Mismatch in genre size");
        }
        movie.setTitle(request.getTitle());
        movie.setDescription(request.getDescription());
        movie.setPosterUrl(request.getPosterUrl());
        movie.setDurationMinutes(request.getDurationMinutes());
        movie.setGenres(new HashSet<>(foundGenres));

        Movie savedMovie = movieRepository.save(movie);
        return toResponse(savedMovie);
    }

    private MovieResponse toResponse(Movie movie) {
        Set<GenreResponse> genreResponseSet = movie.getGenres().stream()
                     .map(g -> new GenreResponse(g.getId(), g.getName()))
                     .collect(Collectors.toSet());
        return new MovieResponse(movie.getId(),movie.getTitle(),movie.getDescription(), movie.getPosterUrl(), movie.getDurationMinutes(), genreResponseSet);
    }
}