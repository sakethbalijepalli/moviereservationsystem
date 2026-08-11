package com.saketh.moviereservationsystem.exception;

public class InvalidShowtimeException extends RuntimeException {
    public InvalidShowtimeException(String message) {
        super(message);
    }
}
