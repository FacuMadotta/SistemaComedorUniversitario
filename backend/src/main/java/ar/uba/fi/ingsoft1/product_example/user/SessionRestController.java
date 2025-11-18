package ar.uba.fi.ingsoft1.product_example.user;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import ar.uba.fi.ingsoft1.product_example.common.exception.EmailNotVerifiedException;
import ar.uba.fi.ingsoft1.product_example.common.exception.IncorrectCredentialsException;
import ar.uba.fi.ingsoft1.product_example.user.dtos.*;

import java.util.Optional;

@RestController
@RequestMapping("/sessions")
@Tag(name = "2 - Sessions")
class SessionRestController {

    private final UserService userService;

    @Autowired
    SessionRestController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping(produces = "application/json")
    @Operation(summary = "Iniciar sesión de usuario")
    @ResponseStatus(HttpStatus.CREATED)
    @ApiResponse(responseCode = "401", description = "Nombre de usuario o contraseña inválidos", content = @Content)
    public TokenDTO login(
            @Valid @NonNull @RequestBody UserLoginDTO data
    ) throws MethodArgumentNotValidException {
        Optional<TokenDTO> result = userService.loginUser(data);
        
        if (result.isPresent()) {
            return result.get();
        }
        
        Optional<User> userOpt = userService.findByUsername(data.username());
        
        if (userOpt.isEmpty()) {
            throw new IncorrectCredentialsException();
        }
        
        User user = userOpt.get();

        if (!user.isEmail_verified()) {
            throw new EmailNotVerifiedException();
        }

        throw new IncorrectCredentialsException();
    }

    @PutMapping(produces = "application/json")
    @Operation(summary = "Refrescar token de sesión")
    @ResponseStatus(HttpStatus.OK)
    @ApiResponse(responseCode = "401", description = "Token de actualización inválido", content = @Content)
    public TokenDTO refresh(
            @Valid @NonNull @RequestBody RefreshDTO data
    ) throws MethodArgumentNotValidException {
        return userService
                .refresh(data)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }
}
