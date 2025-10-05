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

import java.util.Optional;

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
    @Operation(summary = "Create a new user")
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
    @Operation(summary = "Verify user email")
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
    @Operation(summary = "Resend verification email")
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
}
