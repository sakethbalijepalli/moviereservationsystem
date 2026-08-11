package com.saketh.moviereservationsystem.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ScreenRequest {

    @NotBlank
    private String name;

    @NotEmpty
    private List<String> rowLabels; // e.g. ["A", "B", "C"]

    @NotNull
    @Positive
    private Integer seatsPerRow; // uniform across every row, for simplicity
}