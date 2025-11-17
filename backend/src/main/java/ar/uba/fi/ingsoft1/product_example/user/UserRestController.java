package ar.uba.fi.ingsoft1.product_example.user;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import ar.uba.fi.ingsoft1.product_example.user.enums.PasswordResetRequestResult;
import ar.uba.fi.ingsoft1.product_example.user.enums.PasswordResetResult;
import ar.uba.fi.ingsoft1.product_example.user.enums.TokenValidationResult;

import java.util.Optional;
import jakarta.servlet.http.HttpServletRequest;
import ar.uba.fi.ingsoft1.product_example.web.ControllerResponseHelper;
import ar.uba.fi.ingsoft1.product_example.web.ApiResponse;

@RestController
@RequestMapping("/users")
@Tag(name = "1 - Users")
class UserRestController {
    
    private final UserService userService;
    private final EmailService emailService;

    @Autowired
    UserRestController(UserService userService, EmailService emailService) {
        this.userService = userService;
        this.emailService = emailService;
    }

    @PostMapping(produces = "application/json")
    @Operation(summary = "Crear un nuevo usuario", description = "Crear un nuevo usuario con los detalles proporcionados. El usuario se creará como no verificado y se enviará un correo de verificación. Si no se proporciona una imagen, se asignará una predeterminada.")
    @ResponseStatus(HttpStatus.CREATED)
    ResponseEntity<?> signUp(
        @Valid @NonNull @RequestBody UserCreateDTO data,
        HttpServletRequest request
    ) throws MethodArgumentNotValidException {
        try {
            Optional<User> userOpt = userService.createUserUnverified(data);

            if (userOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("{\"message\": \"Usuario ya existe\"}");
            }

            User user = userOpt.get();

        emailService.sendVerificationMail(user.getUsername(), user.getVerification_token());

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Usuario creado. Revisa tu email para confirmar la cuenta."));

        } catch (Exception e) {
            return ApiResponse.errorEntity(HttpStatus.BAD_REQUEST, e.getMessage(), request.getRequestURI());
        }
    }

    @PatchMapping("/verification")
    @Operation(summary = "Verificar email de usuario", description = "Verificar el email de un usuario usando el token enviado a su dirección de correo electrónico")
    ResponseEntity<?> verifyEmail(@RequestParam String token, HttpServletRequest request) {
        Optional<User> userOpt = userService.findByVerificationToken(token);

        if (userOpt.isEmpty()) {
            return ApiResponse.errorEntity(HttpStatus.BAD_REQUEST, "Token inválido", request.getRequestURI());
        }

        User user = userOpt.get();

        if (user.isVerificationTokenExpired()) {
            
            userService.regenerateVerificationToken(user);
            emailService.sendVerificationMail(user.getUsername(), user.getVerification_token());

            return ApiResponse.errorEntity(HttpStatus.BAD_REQUEST, "Token expirado", request.getRequestURI());
        }

        if (user.isEmail_verified()) {
    return ApiResponse.successEntity("Email ya verificado");
        }

        userService.verifyUser(user);

    return ApiResponse.successEntity("Email verificado correctamente. Ya puedes iniciar sesión.");
    }

    @PatchMapping("/resend-verification")
    @Operation(summary = "Reenviar email de verificación", description = "Reenviar el enlace de verificación de email a la dirección de correo electrónico del usuario")
    ResponseEntity<?> resendVerification(@RequestParam String email, HttpServletRequest request) {
        Optional<User> userOpt = userService.findByUsername(email);

        if (userOpt.isEmpty()) {
    return ApiResponse.errorEntity(HttpStatus.BAD_REQUEST, "Usuario no encontrado", request.getRequestURI());
        }

        User user = userOpt.get();

        if (user.isEmail_verified()) {
            return ApiResponse.errorEntity(HttpStatus.BAD_REQUEST, "Email ya verificado", request.getRequestURI());
        }

        userService.regenerateVerificationToken(user);
        emailService.sendVerificationMail(user.getUsername(), user.getVerification_token());

    return ApiResponse.successEntity("Email de verificación reenviado");
    }

    @PostMapping("/password-reset-request")
    @Operation(summary = "Solicitar restablecimiento de contraseña", description = "Solicitar un enlace para restablecer la contraseña que será enviado a la dirección de correo electrónico del usuario")
    ResponseEntity<?> requestPasswordReset(
        @Valid @NonNull @RequestBody PasswordResetRequestDTO data,
        HttpServletRequest request
    ) {
        try {
            PasswordResetRequestResult result = userService.requestPasswordReset(data.email());
            
            if (result == PasswordResetRequestResult.SUCCESS) {
                Optional<User> userOpt = userService.findByUsername(data.email());
                if (userOpt.isPresent()) {
                    User user = userOpt.get();
                    emailService.sendPasswordResetMail(user.getUsername(), user.getPassword_reset_token());
                }
                return ApiResponse.successEntity("Si el email existe y está verificado, recibirás un enlace para restablecer tu contraseña");
            }
            
            return switch (result) {
                case USER_NOT_FOUND -> ApiResponse.errorEntity(HttpStatus.BAD_REQUEST, "Usuario no encontrado", request.getRequestURI());
                case EMAIL_NOT_VERIFIED -> ApiResponse.errorEntity(HttpStatus.BAD_REQUEST, "Debes verificar tu email antes de poder cambiar tu contraseña. Revisa tu bandeja de entrada y haz clic en el enlace de verificación.", request.getRequestURI());
                default -> ApiResponse.errorEntity(HttpStatus.BAD_REQUEST, "Error inesperado al procesar la solicitud.", request.getRequestURI());
            };
                    
        } catch (Exception e) {
            return ControllerResponseHelper.internalError(request);
        }
    }

    @GetMapping("/password-reset/validate-token")
    @Operation(summary = "Validar token de restablecimiento de contraseña", description = "Validar el token de restablecimiento de contraseña enviado a la dirección de correo electrónico del usuario")
    ResponseEntity<?> validatePasswordResetToken(@RequestParam String token, HttpServletRequest request) {
        try {
            TokenValidationResult result = userService.validatePasswordResetToken(token);
            return ControllerResponseHelper.handleTokenValidationResult(result, "Token válido", request);
        } catch (Exception e) {
            return ControllerResponseHelper.internalError(request);
        }
    }

    @PostMapping("/password-reset")
    @Operation(summary = "Restablecer contraseña", description = "Establecer una nueva contraseña para el usuario utilizando el token de restablecimiento de contraseña")
    ResponseEntity<?> resetPassword(
            @Valid @NonNull @RequestBody PasswordResetDTO data,
            HttpServletRequest request
    ) {
        try {
            PasswordResetResult result = userService.resetPassword(data.token(), data.newPassword());
            
            return switch (result) {
                case SUCCESS -> ApiResponse.successEntity("Contraseña actualizada correctamente");
                case INVALID_TOKEN -> ApiResponse.errorEntity(HttpStatus.BAD_REQUEST, "Este enlace ya no es válido.", request.getRequestURI());
                case EXPIRED_TOKEN -> ApiResponse.errorEntity(HttpStatus.BAD_REQUEST, "Este enlace ha expirado. Solicita un nuevo enlace de recuperación.", request.getRequestURI());
                case EMAIL_NOT_VERIFIED -> ApiResponse.errorEntity(HttpStatus.BAD_REQUEST, "Debes verificar tu email antes de poder cambiar tu contraseña. Revisa tu bandeja de entrada y haz clic en el enlace de verificación.", request.getRequestURI());
                default -> ApiResponse.errorEntity(HttpStatus.BAD_REQUEST, "Error inesperado al procesar la solicitud.", request.getRequestURI());
            };
                    
        } catch (Exception e) {
            return ControllerResponseHelper.internalError(request);
        }
    }
}
