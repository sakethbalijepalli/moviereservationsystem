package com.saketh.moviereservationsystem.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
public class MovieRequest {

    @NotBlank
    private String title;

    private String description;

    private String posterUrl;

    @NotNull
    @Positive
    private Integer durationMinutes;

    @NotEmpty
    private Set<Long> genreIds;
}