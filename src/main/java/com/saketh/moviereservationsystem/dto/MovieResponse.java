package com.saketh.moviereservationsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Set;

@Getter
@AllArgsConstructor
public class MovieResponse {
    private Long id;
    private String title;
    private String description;
    private String posterUrl;
    private Integer durationMinutes;
    private Set<GenreResponse> genres;
}