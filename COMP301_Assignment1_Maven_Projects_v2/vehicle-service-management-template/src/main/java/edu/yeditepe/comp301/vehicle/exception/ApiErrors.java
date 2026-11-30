
package edu.yeditepe.comp301.vehicle.exception;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.dao.DataIntegrityViolationException;

import jakarta.validation.ConstraintViolationException;

import java.util.Map;
import java.util.NoSuchElementException;

@RestControllerAdvice
public class ApiErrors {

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> handleStatus(
            ResponseStatusException e) {

        String message = e.getReason() == null
                ? "Request failed"
                : e.getReason();

        return ResponseEntity
                .status(e.getStatusCode())
                .body(Map.of("error", message));
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Map<String, String>> missing(
            NoSuchElementException e) {

        return ResponseEntity.status(404)
                .body(Map.of("error", "Resource not found"));
    }

    @ExceptionHandler({
            MethodArgumentNotValidException.class,
            ConstraintViolationException.class,
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class,
            IllegalArgumentException.class,
            ArithmeticException.class
    })
    public ResponseEntity<Map<String, String>> invalid(
            Exception e) {

        return ResponseEntity.badRequest()
                .body(Map.of("error", "Invalid request data"));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> conflict(
            DataIntegrityViolationException e) {

        return ResponseEntity.status(409)
                .body(Map.of(
                        "error",
                        "Database constraint violation"));
    }
}
