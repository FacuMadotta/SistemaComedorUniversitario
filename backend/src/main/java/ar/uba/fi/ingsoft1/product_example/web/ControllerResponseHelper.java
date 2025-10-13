package ar.uba.fi.ingsoft1.product_example.web;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import ar.uba.fi.ingsoft1.product_example.user.enums.TokenValidationResult;

public final class ControllerResponseHelper {
    private ControllerResponseHelper() {}

    public static ResponseEntity<?> internalError(HttpServletRequest request) {
        return ApiResponse.errorEntity(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servidor", request == null ? "" : request.getRequestURI());
    }

    public static ResponseEntity<?> handleTokenValidationResult(TokenValidationResult result, String successMessage, HttpServletRequest request) {
        String url = request == null ? "" : request.getRequestURI();
        return switch (result) {
            case VALID -> ApiResponse.successEntity(successMessage);
            case INVALID_TOKEN -> ApiResponse.errorEntity(HttpStatus.BAD_REQUEST, "Este enlace ya no es válido.", url);
            case EXPIRED_TOKEN -> ApiResponse.errorEntity(HttpStatus.BAD_REQUEST, "Este enlace ha expirado. Solicita un nuevo enlace de recuperación.", url);
            case EMAIL_NOT_VERIFIED -> ApiResponse.errorEntity(HttpStatus.BAD_REQUEST, "Debes verificar tu email antes de poder cambiar tu contraseña. Revisa tu bandeja de entrada y haz clic en el enlace de verificación.", url);
            default -> ApiResponse.errorEntity(HttpStatus.BAD_REQUEST, "Error inesperado al procesar la solicitud.", url);
        };
    }
}
