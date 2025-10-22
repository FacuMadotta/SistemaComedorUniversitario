package ar.uba.fi.ingsoft1.product_example.config;

import ar.uba.fi.ingsoft1.product_example.common.exception.EmailNotVerifiedException;
import ar.uba.fi.ingsoft1.product_example.common.exception.IncorrectCredentialsException;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;

@ControllerAdvice
public class GlobalUserExceptionHandler {
    
    @ExceptionHandler({EmailNotVerifiedException.class, IncorrectCredentialsException.class})
    public ResponseEntity<Map<String, Object>> handleAuthenticationExceptions(
            RuntimeException ex, WebRequest request) {
        String message;
        if (ex instanceof ResponseStatusException) {
            message = ((ResponseStatusException) ex).getReason();
        } else {
            message = ex.getMessage();
        }
        return GlobalExceptionHandler.makeResponseEntity(HttpStatus.UNAUTHORIZED, message, request);
    }
  
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<Map<String, Object>> handleBadCredentialsException(
            BadCredentialsException ex, WebRequest request) {
        // BadCredentialsException does not carry a ResponseStatusException reason; return the exception message
        return GlobalExceptionHandler.makeResponseEntity(HttpStatus.UNAUTHORIZED, ex.getMessage(), request);
    }
}
