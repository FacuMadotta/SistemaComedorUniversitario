package ar.uba.fi.ingsoft1.product_example.config;

import ar.uba.fi.ingsoft1.product_example.common.exception.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import java.util.Map;

@ControllerAdvice
public class GlobalMenuExceptionHandler {

    @ExceptionHandler(MenuNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleMenuNotFoundException(
            MenuNotFoundException ex, WebRequest request) {
        return GlobalExceptionHandler.makeResponseEntity(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(IngredientNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleIngredientNotFoundException(
            IngredientNotFoundException ex, WebRequest request) {
        return GlobalExceptionHandler.makeResponseEntity(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler({IngredientAlreadyAssociatedException.class, 
        IngredientUsedInMenuException.class, 
        IngredientAlreadyExistsException.class,
        NotRelationshipException.class})
    public ResponseEntity<Map<String, Object>> handleConflictsException(
            RuntimeException ex, WebRequest request) {
        return GlobalExceptionHandler.makeResponseEntity(HttpStatus.CONFLICT, ex.getMessage(), request);
    }
  
}