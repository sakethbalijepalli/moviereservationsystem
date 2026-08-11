package com.saketh.moviereservationsystem.exception;

public class ReservationCancellationException extends RuntimeException {
    public ReservationCancellationException(String message) {
        super(message);
    }
}
