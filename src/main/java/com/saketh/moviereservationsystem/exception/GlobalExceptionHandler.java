package com.saketh.moviereservationsystem.exception;

import com.saketh.moviereservationsystem.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleEmailAlreadyExists(EmailAlreadyExistsException ex) {
        ErrorResponse errorResponse = new ErrorResponse(409, ex.getMessage(), OffsetDateTime.now(),null);
        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
    }

    // 2. Handle InvalidCredentialsException -> 401 UNAUTHORIZED
    //    Same pattern as above, different exception type and status code.
    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleInvalidCredentials(InvalidCredentialsException ex) {
        // TODO: implement
        ErrorResponse errorResponse = new ErrorResponse(HttpStatus.UNAUTHORIZED.value(),ex.getMessage(),OffsetDateTime.now(),null);
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
    }

    // 3. Handle InvalidTokenException -> 401 UNAUTHORIZED
    //    We'll write this exception class below, for the refresh flow.
    @ExceptionHandler(InvalidTokenException.class)
    public ResponseEntity<ErrorResponse> handleInvalidToken(InvalidTokenException ex) {
        // TODO: implement
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErrorResponse(HttpStatus.UNAUTHORIZED.value(), ex.getMessage(),OffsetDateTime.now(),null));
    }

    // 4. Handle MethodArgumentNotValidException -> 400 BAD_REQUEST
    //    This is the one @Valid throws when SignupRequest/LoginRequest fail
    //    their @NotBlank/@Email/@Pattern checks.
    //
    //    Hint: build a Map<String, String> by looping over
    //    ex.getBindingResult().getFieldErrors() — each FieldError has
    //    .getField() (which field failed) and .getDefaultMessage() (the
    //    message you wrote in the annotation, e.g. "Password must be at
    //    least 8 characters long"). Put each pair into the map.
    //
    //    Then build an ErrorResponse with status=400, message="Validation failed",
    //    fieldErrors=that map.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationErrors(MethodArgumentNotValidException ex) {
        // TODO: implement
        Map<String,String> errMap = new HashMap<>();
        for(FieldError e : ex.getBindingResult().getFieldErrors()){
            errMap.put(e.getField(),e.getDefaultMessage());
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse(HttpStatus.BAD_REQUEST.value(), "Validation failed",OffsetDateTime.now(),errMap));
    }
}