package com.saketh.moviereservationsystem.service;

import com.saketh.moviereservationsystem.dto.GenreRequest;
import com.saketh.moviereservationsystem.dto.GenreResponse;
import com.saketh.moviereservationsystem.entity.Genre;
import com.saketh.moviereservationsystem.exception.GenreAlreadyExistsException;
import com.saketh.moviereservationsystem.repository.GenreRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GenreService {

    private final GenreRepository genreRepository;

    public GenreService(GenreRepository genreRepository) {
        this.genreRepository = genreRepository;
    }
    public GenreResponse createGenre(GenreRequest request) {
        boolean existingGenre = genreRepository.findByNameIgnoreCase(request.getName()).isPresent();
        if(existingGenre){
            throw new GenreAlreadyExistsException("Genre already exists");
        }
        Genre genre = new Genre();
        genre.setName(request.getName());
        Genre savedGenre = genreRepository.save(genre);
        return new GenreResponse(savedGenre.getId(), savedGenre.getName());

    }
    public List<GenreResponse> getAllGenres() {
        List<Genre> genreList = genreRepository.findAll();

        return genreList.stream()
                .map(g -> new GenreResponse(g.getId(),g.getName()))
                .toList();
    }
}