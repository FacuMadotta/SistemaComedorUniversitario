package ar.uba.fi.ingsoft1.product_example.config;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex, WebRequest request) {
        String message = "Los datos proporcionados no son válidos.";
        
        // Detectar errores específicos de formato
        Throwable cause = ex.getCause();
        if (cause instanceof InvalidFormatException invalidFormatException) {
            String fieldName = getFieldName(invalidFormatException);
            Class<?> targetType = invalidFormatException.getTargetType();

            message = "El campo '" + fieldName + "' debe ser un valor del tipo " + targetType.getSimpleName() + " válido.";
        }
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(createErrorResponse(HttpStatus.BAD_REQUEST, message, request.getDescription(false)));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationExceptions(
            MethodArgumentNotValidException ex, WebRequest request) {
        StringBuilder message = new StringBuilder("Errores de validación: ");
        
        ex.getBindingResult().getFieldErrors().forEach(error -> {
            message.append(error.getField())
                   .append(": ")
                   .append(error.getDefaultMessage())
                   .append(". ");
        });
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(createErrorResponse(HttpStatus.BAD_REQUEST, message.toString(), request.getDescription(false)));
    }


    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Map<String, Object>> handleAuthenticationException(
            AuthenticationException ex, WebRequest request) {
        String message;
        
        if (ex instanceof BadCredentialsException) {
            message = "Credenciales incorrectas.";
        } else {
            message = "Error de autenticación. " + ex.getMessage();
        }
        
        return makeResponseEntity(HttpStatus.UNAUTHORIZED, message, request);
    }
    
    protected static Map<String, Object> createErrorResponse(HttpStatus status, String message, String path) {
        Map<String, Object> errorResponse = new LinkedHashMap<>();
        errorResponse.put("timestamp", OffsetDateTime.now().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME));
        errorResponse.put("status", status.value());
        errorResponse.put("error", status.getReasonPhrase());
        errorResponse.put("message", message);
        errorResponse.put("path", path.replace("uri=", ""));
        return errorResponse;
    }

    protected static ResponseEntity<Map<String, Object>> makeResponseEntity(HttpStatus status, String message, WebRequest request) {
        return ResponseEntity.status(status)
                .body(createErrorResponse(status, message, request.getDescription(false)));
    }
    
    private String getFieldName(InvalidFormatException ex) {
        if (ex.getPath() != null && !ex.getPath().isEmpty()) {
            JsonMappingException.Reference reference = ex.getPath().get(ex.getPath().size() - 1);
            return reference.getFieldName() != null ? reference.getFieldName() : "campo desconocido";
        }
        return "campo desconocido";
    }
}