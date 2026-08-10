package com.saketh.moviereservationsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.OffsetDateTime;
import java.util.Map;

@Getter
@AllArgsConstructor
public class ErrorResponse {
    private int status;
    private String message;
    private OffsetDateTime timestamp;
    private Map<String, String> fieldErrors;
}