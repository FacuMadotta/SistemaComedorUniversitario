package ar.uba.fi.ingsoft1.product_example.config;

import ar.uba.fi.ingsoft1.product_example.common.exception.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;


import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalMenuExceptionHandler {

    @ExceptionHandler(MenuNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleMenuNotFoundException(
            MenuNotFoundException ex, WebRequest request) {
        return makeResponseEntity(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(IngredientNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleIngredientNotFoundException(
            IngredientNotFoundException ex, WebRequest request) {
        return makeResponseEntity(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler({IngredientAlreadyAssociatedException.class, 
        IngredientUsedInMenuException.class, 
        IngredientAlreadyExistsException.class,
        NotRelationshipException.class})
    public ResponseEntity<Map<String, Object>> handleConflictsException(
            RuntimeException ex, WebRequest request) {
        return makeResponseEntity(HttpStatus.CONFLICT, ex.getMessage(), request);
    }


    private Map<String, Object> createErrorResponse(HttpStatus status, String message, String path) {
        Map<String, Object> errorResponse = new LinkedHashMap<>();
        errorResponse.put("timestamp", OffsetDateTime.now().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME));
        errorResponse.put("status", status.value());
        errorResponse.put("error", status.getReasonPhrase());
        errorResponse.put("message", message);
        errorResponse.put("path", path.replace("uri=", ""));
        return errorResponse;
    }

    private ResponseEntity<Map<String, Object>> makeResponseEntity(HttpStatus status, String message, WebRequest request) {
        return ResponseEntity.status(status)
                .body(createErrorResponse(status, message, request.getDescription(false)));
    }
}