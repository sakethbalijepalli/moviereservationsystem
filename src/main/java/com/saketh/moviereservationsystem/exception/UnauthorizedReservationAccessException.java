package com.saketh.moviereservationsystem.exception;

public class UnauthorizedReservationAccessException extends RuntimeException {
    public UnauthorizedReservationAccessException(String message) {
        super(message);
    }
}
