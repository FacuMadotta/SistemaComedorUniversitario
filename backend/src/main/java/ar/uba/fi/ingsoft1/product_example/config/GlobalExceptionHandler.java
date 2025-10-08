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
import org.springframework.web.server.ResponseStatusException;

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
            
            if (targetType.equals(Integer.class) || targetType.equals(int.class)) {
                message = "El campo '" + fieldName + "' debe ser un número entero válido.";
            } else if (targetType.equals(Double.class) || targetType.equals(double.class)) {
                message = "El campo '" + fieldName + "' debe ser un número decimal válido.";
            } else if (targetType.equals(Boolean.class) || targetType.equals(boolean.class)) {
                message = "El campo '" + fieldName + "' debe ser true o false.";
            }
        }
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(createErrorResponse(HttpStatus.BAD_REQUEST, message, request.getDescription(false)));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationExceptions(
            MethodArgumentNotValidException ex, WebRequest request) {
        // Uso string builder para la funcion lambda posterior
        StringBuilder message = new StringBuilder("Errores de validación: ");
        
        // Para cada error de campo, agrego el mensaje correspondiente
        ex.getBindingResult().getFieldErrors().forEach(error -> {
            message.append(error.getField())
                   .append(": ")
                   .append(error.getDefaultMessage())
                   .append(". ");
        });
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(createErrorResponse(HttpStatus.BAD_REQUEST, message.toString(), request.getDescription(false)));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> handleResponseStatusException(
            ResponseStatusException ex, WebRequest request) {
        String message;
        
        // Detectar errores específicos de autenticación
        if (ex.getStatusCode() == HttpStatus.UNAUTHORIZED) {
            // Analizar el mensaje para determinar el tipo de error
            String reason = ex.getReason();
            if (reason != null && reason.toLowerCase().contains("email")) {
                message = "Debes verificar tu email antes de poder iniciar sesión. Revisa tu bandeja de entrada.";
            } else {
                message = "Credenciales incorrectas. Verifica tu email y contraseña.";
            }
        } else {
            message = ex.getReason() != null ? ex.getReason() : "Error en la solicitud";
        }
        
        return ResponseEntity.status(ex.getStatusCode())
                .body(createErrorResponse(HttpStatus.valueOf(ex.getStatusCode().value()), message, request.getDescription(false)));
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
        
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(createErrorResponse(HttpStatus.UNAUTHORIZED, message, request.getDescription(false)));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalStateException(
            IllegalStateException ex, WebRequest request) {
        String message;
        
        // Detectar errores específicos por el mensaje
        String exMessage = ex.getMessage().toLowerCase();
        if (exMessage.contains("email")) {
            message = "Debes verificar tu email antes de poder iniciar sesión. Revisa tu bandeja de entrada y haz clic en el enlace de verificación.";
        } else if (exMessage.contains("credenciales")) {
            message = "Credenciales incorrectas. Verifica tu email y contraseña.";
        } else {
            message = "Error en el estado de la aplicación: " + ex.getMessage();
        }
        
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(createErrorResponse(HttpStatus.UNAUTHORIZED, message, request.getDescription(false)));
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
    
    private String getFieldName(InvalidFormatException ex) {
        if (ex.getPath() != null && !ex.getPath().isEmpty()) {
            JsonMappingException.Reference reference = ex.getPath().get(ex.getPath().size() - 1);
            return reference.getFieldName() != null ? reference.getFieldName() : "campo desconocido";
        }
        return "campo desconocido";
    }
}