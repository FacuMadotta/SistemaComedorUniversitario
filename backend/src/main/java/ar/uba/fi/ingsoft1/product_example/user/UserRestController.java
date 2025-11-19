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
import ar.uba.fi.ingsoft1.product_example.user.dtos.*;

import java.util.Optional;
import jakarta.servlet.http.HttpServletRequest;
import ar.uba.fi.ingsoft1.product_example.web.ControllerResponseHelper;
import ar.uba.fi.ingsoft1.product_example.web.ApiResponse;
import java.util.Map;
import ar.uba.fi.ingsoft1.product_example.config.security.JwtUserDetails;
import org.springframework.security.core.context.SecurityContextHolder;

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

        if (user.isEmail_verified() && user.getPending_username() == null) {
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
            // Si no se encuentra por username, buscar por pending_username
            userOpt = userService.findByPendingUsername(email);
        }

        if (userOpt.isEmpty()) {
            return ApiResponse.errorEntity(HttpStatus.BAD_REQUEST, "Usuario no encontrado", request.getRequestURI());
        }

        User user = userOpt.get();

        // Caso especial: el email solicitado coincide con el pendiente
        if (user.getPending_username() != null && user.getPending_username().equals(email)) {
            userService.regenerateVerificationToken(user);
            emailService.sendVerificationMail(user.getPending_username(), user.getVerification_token());
            return ApiResponse.successEntity("Email de verificación reenviado");
        }

        if (user.isEmail_verified()) {
            return ApiResponse.errorEntity(HttpStatus.BAD_REQUEST, "Email ya verificado", request.getRequestURI());
        }

        userService.regenerateVerificationToken(user);
        emailService.sendVerificationMail(user.getUsername(), user.getVerification_token());

        return ApiResponse.successEntity("Email de verificación reenviado");
    }

    @PostMapping("/modify/cancel-verification")
    @Operation(summary = "Cancelar cambio de email", description = "Cancela el proceso de cambio de email, eliminando el email pendiente y anulando el token de verificación.")
    public ResponseEntity<?> cancelEmailChange() {
        var auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !(auth.getPrincipal() instanceof JwtUserDetails userDetails)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "No autenticado"));
        }

        userService.cancelEmailChange(userDetails.id());

        return ResponseEntity.ok(Map.of("message", "Cambio de email cancelado correctamente"));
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

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !(authentication.getPrincipal() instanceof JwtUserDetails userDetails)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "No autenticado o token inválido"));
        }
        Long userId = userDetails.id();
        Optional<User> userOpt = userService.findById(userId);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Usuario no encontrado"));
        }
        User user = userOpt.get();
        return ResponseEntity.ok(Map.of(
            "username", user.getUsername(),
            "role", user.getRole(),
            "name", user.getName(),
            "surname", user.getSurname(),
            "age", user.getAge(),
            "direction", user.getDirection(),
            "profile_image", user.getProfile_image() != null ? user.getProfile_image() : "",
            "email_verified", user.isEmail_verified(),
            "pending_username", user.getPending_username() != null ? user.getPending_username() : ""
        ));
    }

    @PatchMapping("/modify")
    public ResponseEntity<?> updateUser(@Valid @RequestBody UserProfileDTO data) {
        var auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !(auth.getPrincipal() instanceof JwtUserDetails userDetails)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "No autenticado o token inválido"));
        }

        Long userId = userDetails.id();

        Optional<User> userOpt = userService.findById(userId);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Usuario no encontrado"));
        }

        User user = userOpt.get();

        if (data.username() != null) {
            String newUsername = data.username();
            if (!newUsername.equals(user.getUsername())) {
                Optional<User> other = userService.findByUsername(newUsername);
                if (other.isPresent() && other.get().getId() != null && !other.get().getId().equals(user.getId())) {
                    return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", "El email ingresado ya existe en el sistema"));
                }
                user.setPending_username(newUsername);
                userService.regenerateVerificationToken(user);
                emailService.sendVerificationMail(newUsername, user.getVerification_token());
            }
        }

        if (data.direction() != null) user.setDirection(data.direction());
        if (data.age() != null) user.setAge(data.age());
        if (data.profile_image() != null) user.setProfile_image(data.profile_image());

        userService.saveUser(user);

        return ResponseEntity.ok(Map.of("message", "Usuario actualizado correctamente"));
    }

    @PatchMapping("/modify/password")
    public ResponseEntity<?> changePassword(@Valid @RequestBody PasswordChangeDTO data, HttpServletRequest request) {
        var auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !(auth.getPrincipal() instanceof JwtUserDetails userDetails)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "No autenticado o token inválido"));
        }

        if (data.newPassword() == null || !data.newPassword().equals(data.newPasswordConfirm())) {
            return ApiResponse.errorEntity(HttpStatus.BAD_REQUEST, "La nueva contraseña y su confirmación no coinciden", request.getRequestURI());
        }

        Long userId = userDetails.id();

        try {
            boolean ok = userService.changePassword(userId, data.currentPassword(), data.newPassword());
            if (!ok) {
                return ApiResponse.errorEntity(HttpStatus.BAD_REQUEST, "Contraseña actual incorrecta", request.getRequestURI());
            }
            return ApiResponse.successEntity("Contraseña actualizada correctamente");
        } catch (IllegalArgumentException e) {
            return ApiResponse.errorEntity(HttpStatus.NOT_FOUND, e.getMessage(), request.getRequestURI());
        } catch (Exception e) {
            return ControllerResponseHelper.internalError(request);
        }
    }

    @PatchMapping("/modify/role")
    public ResponseEntity<?> updateUserRole(@Valid @RequestBody UserRoleDTO data) {
        var auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !(auth.getPrincipal() instanceof JwtUserDetails userDetails)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "No autenticado o token inválido"));
        }

        Optional<User> userOpt = userService.findById(data.userId());
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Usuario no encontrado"));
        }

        User user = userOpt.get();

        if (data.role() != null) user.setRole(data.role());

        userService.saveUser(user);

        return ResponseEntity.ok(Map.of("message", "Rol de usuario actualizado correctamente"));
    }

    @GetMapping("/admin")
    @Operation(summary = "Get all users")
    public ResponseEntity<?> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }
}