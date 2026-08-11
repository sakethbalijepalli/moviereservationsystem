package com.saketh.moviereservationsystem.controller;

import com.saketh.moviereservationsystem.dto.GenreRequest;
import com.saketh.moviereservationsystem.dto.GenreResponse;
import com.saketh.moviereservationsystem.service.GenreService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/genres")
public class GenreController {

    private final GenreService genreService;

    public GenreController(GenreService genreService) {
        this.genreService = genreService;
    }

    @PostMapping
    public ResponseEntity<GenreResponse> createGenre(@Valid @RequestBody GenreRequest request) {
        GenreResponse genreResponse = genreService.createGenre(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(genreResponse);
    }

    @GetMapping
    public ResponseEntity<List<GenreResponse>> getAllGenres() {
        return ResponseEntity.ok(genreService.getAllGenres());
    }
}