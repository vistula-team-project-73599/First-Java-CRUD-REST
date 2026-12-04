package com.example.crud_with_vaadin;

import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Turns common client mistakes into a clear 400 Bad Request JSON response
 * instead of a long default error page.
 */
@RestControllerAdvice
public class ApiErrorHandler {

    // Body failed validation, e.g. {"firstName": "", "lastName": "Smith"}
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(err -> fieldErrors.put(err.getField(), err.getDefaultMessage()));
        return error("Validation failed", fieldErrors);
    }

    // Body is not valid JSON, or is missing
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> handleUnreadable(HttpMessageNotReadableException ex) {
        return error("Request body is missing or is not valid JSON", null);
    }

    // Wrong type in the URL, e.g. /api/customers/abc
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return error("Invalid value for '" + ex.getName() + "': " + ex.getValue(), null);
    }

    private Map<String, Object> error(String message, Map<String, String> details) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", 400);
        body.put("error", "Bad Request");
        body.put("message", message);
        if (details != null) {
            body.put("fieldErrors", details);
        }
        return body;
    }
}
