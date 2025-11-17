package ar.uba.fi.ingsoft1.product_example.config;

import ar.uba.fi.ingsoft1.product_example.common.exception.IngredientAlreadyAssociatedException;
import ar.uba.fi.ingsoft1.product_example.common.exception.IngredientAlreadyExistsException;
import ar.uba.fi.ingsoft1.product_example.common.exception.IngredientNotFoundException;
import ar.uba.fi.ingsoft1.product_example.common.exception.IngredientUsedInMenuException;
import ar.uba.fi.ingsoft1.product_example.common.exception.InsufficientIngredientQuantityException;
import ar.uba.fi.ingsoft1.product_example.common.exception.MenuNotFoundException;
import ar.uba.fi.ingsoft1.product_example.common.exception.MenuWithSameNameException;
import ar.uba.fi.ingsoft1.product_example.common.exception.NotRelationshipException;
import ar.uba.fi.ingsoft1.product_example.common.exception.OutOfStockException;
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

    @ExceptionHandler(MenuWithSameNameException.class)
    public ResponseEntity<Map<String, Object>> handleMenuWithSameNameException(
            MenuWithSameNameException ex, WebRequest request) {
        return GlobalExceptionHandler.makeResponseEntity(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(IngredientNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleIngredientNotFoundException(
            IngredientNotFoundException ex, WebRequest request) {
        return GlobalExceptionHandler.makeResponseEntity(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(IngredientAlreadyExistsException.class)
    public ResponseEntity<Map<String, Object>> handleIngredientAlreadyExistsException(
            IngredientAlreadyExistsException ex, WebRequest request) {
        return GlobalExceptionHandler.makeResponseEntity(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(IngredientUsedInMenuException.class)
    public ResponseEntity<Map<String, Object>> handleIngredientUsedInMenuException(
            IngredientUsedInMenuException ex, WebRequest request) {
        return GlobalExceptionHandler.makeResponseEntity(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(IngredientAlreadyAssociatedException.class)
    public ResponseEntity<Map<String, Object>> handleIngredientAlreadyAssociatedException(
            IngredientAlreadyAssociatedException ex, WebRequest request) {
        return GlobalExceptionHandler.makeResponseEntity(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(NotRelationshipException.class)
    public ResponseEntity<Map<String, Object>> handleNotRelationshipException(
            NotRelationshipException ex, WebRequest request) {
        return GlobalExceptionHandler.makeResponseEntity(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(OutOfStockException.class)
    public ResponseEntity<Map<String, Object>> handleOutOfStockException(
            OutOfStockException ex, WebRequest request) {
        return GlobalExceptionHandler.makeResponseEntity(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(InsufficientIngredientQuantityException.class)
    public ResponseEntity<Map<String, Object>> handleInsufficientIngredientQuantityException(
            InsufficientIngredientQuantityException ex, WebRequest request) {
        return GlobalExceptionHandler.makeResponseEntity(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }
  
}