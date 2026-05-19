package com.saparovamir.courseplatform.exception;

import com.saparovamir.courseplatform.dto.SaparovAmirErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class SaparovAmirGlobalExceptionHandler {

    @ExceptionHandler(SaparovAmirResourceNotFoundException.class)
    public ResponseEntity<SaparovAmirErrorResponse> handleNotFound(SaparovAmirResourceNotFoundException ex,
                                                                  HttpServletRequest request) {
        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(SaparovAmirAlreadyExistsException.class)
    public ResponseEntity<SaparovAmirErrorResponse> handleConflict(SaparovAmirAlreadyExistsException ex,
                                                                  HttpServletRequest request) {
        return buildResponse(HttpStatus.CONFLICT, ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(SaparovAmirAccessDeniedException.class)
    public ResponseEntity<SaparovAmirErrorResponse> handleAccessDenied(SaparovAmirAccessDeniedException ex,
                                                                       HttpServletRequest request) {
        return buildResponse(HttpStatus.FORBIDDEN, ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(SaparovAmirFileStorageException.class)
    public ResponseEntity<SaparovAmirErrorResponse> handleFileStorage(SaparovAmirFileStorageException ex,
                                                                      HttpServletRequest request) {
        log.error("File storage error: {}", ex.getMessage(), ex);
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(SaparovAmirBadCredentialsException.class)
    public ResponseEntity<SaparovAmirErrorResponse> handleBadCredentials(SaparovAmirBadCredentialsException ex,
                                                                         HttpServletRequest request) {
        return buildResponse(HttpStatus.UNAUTHORIZED, ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<SaparovAmirErrorResponse> handleValidation(MethodArgumentNotValidException ex,
                                                                    HttpServletRequest request) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return buildResponse(HttpStatus.BAD_REQUEST, message, request.getRequestURI());
    }

    @ExceptionHandler(SaparovAmirValidationException.class)
    public ResponseEntity<SaparovAmirErrorResponse> handleCustomValidation(SaparovAmirValidationException ex,
                                                                          HttpServletRequest request) {
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<SaparovAmirErrorResponse> handleGeneric(Exception ex, HttpServletRequest request) {
        log.error("Unexpected error: {}", ex.getMessage(), ex);
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error", request.getRequestURI());
    }

    private ResponseEntity<SaparovAmirErrorResponse> buildResponse(HttpStatus status, String message, String path) {
        SaparovAmirErrorResponse response = SaparovAmirErrorResponse.builder()
                .timestamp(Instant.now())
                .status(status.value())
                .error(status.getReasonPhrase())
                .message(message)
                .path(path)
                .build();
        return ResponseEntity.status(status).body(response);
    }
}

