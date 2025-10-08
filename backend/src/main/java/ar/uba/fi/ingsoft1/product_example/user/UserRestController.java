package ar.uba.fi.ingsoft1.product_example.user;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/users")
@Tag(name = "1 - Users")
class UserRestController {
    // Constantes para mensajes
    private static final String INVALID_TOKEN_MSG = "Este enlace ya no es válido.";
    private static final String EXPIRED_TOKEN_MSG = "Este enlace ha expirado. Solicita un nuevo enlace de recuperación.";
    private static final String EMAIL_NOT_VERIFIED_MSG = "Debes verificar tu email antes de poder cambiar tu contraseña. Revisa tu bandeja de entrada y haz clic en el enlace de verificación.";
    private static final String UNEXPECTED_ERROR_MSG = "Error inesperado al procesar la solicitud.";
    private static final String INTERNAL_SERVER_ERROR_MSG = "Error interno del servidor";
    
    private final UserService userService;
    private final EmailService emailService;

    @Autowired
    UserRestController(UserService userService, EmailService emailService) {
        this.userService = userService;
        this.emailService = emailService;
    }
    
    // Métodos helper para respuestas
    private ResponseEntity<?> createSuccessResponse(String message) {
        return ResponseEntity.ok().body("{\"message\":\"" + message + "\"}");
    }
    
    private ResponseEntity<?> createErrorResponse(String message) {
        return ResponseEntity.badRequest().body("{\"message\":\"" + message + "\"}");
    }
    
    private ResponseEntity<?> createInternalErrorResponse() {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("{\"message\": \"" + INTERNAL_SERVER_ERROR_MSG + "\"}");
    }
    
    // Método helper para manejar tokens de password reset
    private ResponseEntity<?> handleTokenValidationResult(UserService.TokenValidationResult result, String successMessage) {
        return switch (result) {
            case VALID -> createSuccessResponse(successMessage);
            case INVALID_TOKEN -> createErrorResponse(INVALID_TOKEN_MSG);
            case EXPIRED_TOKEN -> createErrorResponse(EXPIRED_TOKEN_MSG);
            case EMAIL_NOT_VERIFIED -> createErrorResponse(EMAIL_NOT_VERIFIED_MSG);
            default -> createErrorResponse(UNEXPECTED_ERROR_MSG);
        };
    }

    @PostMapping(produces = "application/json")
    @Operation(summary = "Create a new user", description = "Create a new user with the provided details. The user will be created as unverified and a verification email will be sent. If an image is not provided it is assigned a default one.")
    @ResponseStatus(HttpStatus.CREATED)
    ResponseEntity<?> signUp(
            @Valid @NonNull @RequestBody UserCreateDTO data
    ) throws MethodArgumentNotValidException {
        try {
            // Crea usuario no verificado
            Optional<User> userOpt = userService.createUserUnverified(data);

            if (userOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("{\"message\": \"Usuario ya existe\"}");
            }

            User user = userOpt.get();

            emailService.sendVerificationMail(user.getUsername(), user.getVerificationToken());

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body("{\"message\": \"Usuario creado. Revisa tu email para confirmar la cuenta.\"}");

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("{\"message\": \"Error: " + e.getMessage() + "\"}");
        }
    }

    @PatchMapping("/verification")
    @Operation(summary = "Verify user email", description = "Verify the email of a user using the token sent to their email address")
    ResponseEntity<?> verifyEmail(@RequestParam String token) {
        Optional<User> userOpt = userService.findByVerificationToken(token);

        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body("{\"message\": \"Token inválido\"}");
        }

        User user = userOpt.get();

        if (user.isVerificationTokenExpired()) {
            
            userService.regenerateVerificationToken(user);
            emailService.sendVerificationMail(user.getUsername(), user.getVerificationToken());

            return ResponseEntity.badRequest()
                    .body("{\"message\": \"Token expirado\"}");
        }

        if (user.isEmailVerified()) {
            return ResponseEntity.ok()
                    .body("{\"message\": \"Email ya verificado\"}");
        }

        userService.verifyUser(user);

        return ResponseEntity.ok()
                .body("{\"message\": \"Email verificado correctamente. Ya puedes iniciar sesión.\"}");
    }

    @PatchMapping("/resend-verification")
    @Operation(summary = "Resend verification email", description = "Resend the email verification link to the user's email address")
    ResponseEntity<?> resendVerification(@RequestParam String email) {
        Optional<User> userOpt = userService.findByUsername(email);

        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body("{\"message\": \"Usuario no encontrado\"}");
        }

        User user = userOpt.get();

        if (user.isEmailVerified()) {
            return ResponseEntity.badRequest()
                    .body("{\"message\": \"Email ya verificado\"}");
        }

        // Generar nuevo token y enviar email
        userService.regenerateVerificationToken(user);
        emailService.sendVerificationMail(user.getUsername(), user.getVerificationToken());

        return ResponseEntity.ok()
                .body("{\"message\": \"Email de verificación reenviado\"}");
    }

    @PostMapping("/password-reset-request")
    @Operation(summary = "Request password reset", description = "Request a password reset link to be sent to the user's email address")
    ResponseEntity<?> requestPasswordReset(
            @Valid @NonNull @RequestBody PasswordResetRequestDTO data
    ) {
        try {
            UserService.PasswordResetRequestResult result = userService.requestPasswordReset(data.email());
            
            if (result == UserService.PasswordResetRequestResult.SUCCESS) {
                // Solo enviar email si el resultado es SUCCESS (usuario existe y email verificado)
                Optional<User> userOpt = userService.findByUsername(data.email());
                if (userOpt.isPresent()) {
                    User user = userOpt.get();
                    emailService.sendPasswordResetMail(user.getUsername(), user.getPasswordResetToken());
                }
                return createSuccessResponse("Si el email existe y está verificado, recibirás un enlace para restablecer tu contraseña");
            }
            
            return switch (result) {
                case USER_NOT_FOUND -> createErrorResponse("Usuario no encontrado");
                case EMAIL_NOT_VERIFIED -> createErrorResponse(EMAIL_NOT_VERIFIED_MSG);
                default -> createErrorResponse(UNEXPECTED_ERROR_MSG);
            };
                    
        } catch (Exception e) {
            return createInternalErrorResponse();
        }
    }

    @GetMapping("/password-reset/validate-token")
    @Operation(summary = "Validate password reset token", description = "Validate the password reset token sent to the user's email address")
    ResponseEntity<?> validatePasswordResetToken(@RequestParam String token) {
        try {
            UserService.TokenValidationResult result = userService.validatePasswordResetToken(token);
            return handleTokenValidationResult(result, "Token válido");
        } catch (Exception e) {
            return createInternalErrorResponse();
        }
    }

    @PostMapping("/password-reset")
    @Operation(summary = "Reset password with token", description = "Set a new password for the user using the password reset token")
    ResponseEntity<?> resetPassword(
            @Valid @NonNull @RequestBody PasswordResetDTO data
    ) {
        try {
            UserService.PasswordResetResult result = userService.resetPassword(data.token(), data.newPassword());
            
            return switch (result) {
                case SUCCESS -> createSuccessResponse("Contraseña actualizada correctamente");
                case INVALID_TOKEN -> createErrorResponse(INVALID_TOKEN_MSG);
                case EXPIRED_TOKEN -> createErrorResponse(EXPIRED_TOKEN_MSG);
                case EMAIL_NOT_VERIFIED -> createErrorResponse(EMAIL_NOT_VERIFIED_MSG);
                default -> createErrorResponse(UNEXPECTED_ERROR_MSG);
            };
                    
        } catch (Exception e) {
            return createInternalErrorResponse();
        }
    }
}
