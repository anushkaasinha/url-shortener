package com.urlshortener.exception;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.*;
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String,Object>> handleNotFound(ResourceNotFoundException ex) { return build(HttpStatus.NOT_FOUND, ex.getMessage()); }
    @ExceptionHandler(ResourceAlreadyExistsException.class)
    public ResponseEntity<Map<String,Object>> handleConflict(ResourceAlreadyExistsException ex) { return build(HttpStatus.CONFLICT, ex.getMessage()); }
    @ExceptionHandler(UrlExpiredException.class)
    public ResponseEntity<Map<String,Object>> handleExpired(UrlExpiredException ex) { return build(HttpStatus.GONE, ex.getMessage()); }
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String,Object>> handleGeneral(Exception ex) { return build(HttpStatus.INTERNAL_SERVER_ERROR, "An error occurred"); }
    private ResponseEntity<Map<String,Object>> build(HttpStatus status, String message) {
        Map<String,Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", status.value());
        body.put("message", message);
        return ResponseEntity.status(status).body(body);
    }
}
