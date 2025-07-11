
package com.practice.product_api;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice 
public class GlobalExceptionHandler {

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> handleResponseStatusException(ResponseStatusException ex)
    {
        Map<String, String>body = Map.of(
            "message",ex.getReason() == null?
            "Request fail": ex.getReason()
        );

        return ResponseEntity.status(ex.getStatusCode()).body(body);
    }

    
@ExceptionHandler(MethodArgumentNotValidException.class)
public ResponseEntity<Map<String,Object>> handleValidationException(MethodArgumentNotValidException ex)
{
    Map<String,String>errors=ex.getBindingResult().getFieldErrors().stream().collect(Collectors.toMap(

        error -> error.getField(),
        error -> error.getDefaultMessage(),
        (first,second)->first
    ));

    Map<String, Object>body = Map.of(
        "message", "validation failed",
        "errors", errors
    );

    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
}

@ExceptionHandler(MethodArgumentTypeMismatchException.class)
public ResponseEntity<Map<String,String>>  handleTypeMismatch(MethodArgumentTypeMismatchException ex)
{
    Map<String,String> errors = new HashMap<>();
    errors.put("message: ", "Invalid parameter: "+ex.getName());
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errors);
}
@ExceptionHandler(ConstraintViolationException.class)
public ResponseEntity<Map<String, String>> handleConstraintViolation(
        ConstraintViolationException ex) {

    Map<String, String> errors = new HashMap<>();
    errors.put("message", ex.getMessage());

    return ResponseEntity
        .status(HttpStatus.BAD_REQUEST)
        .body(errors);
}
}
        