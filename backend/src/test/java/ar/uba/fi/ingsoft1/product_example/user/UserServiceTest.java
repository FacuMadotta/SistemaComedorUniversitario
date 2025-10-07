package ar.uba.fi.ingsoft1.product_example.user;

import ar.uba.fi.ingsoft1.product_example.config.security.JwtService;
import ar.uba.fi.ingsoft1.product_example.user.refresh_token.RefreshTokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class UserServiceTest {

    private UserService userService;

    private static final String USERNAME = "user";
    private static final String PASSWORD = "password";

    @BeforeEach
    void setup() {
        var passwordEncoder = new BCryptPasswordEncoder();
        var passwordHash = passwordEncoder.encode(PASSWORD);

        UserRepository userRepository = mock();
        when(userRepository.findByUsername(anyString()))
                .thenReturn(Optional.empty());
        
        User testUser = new User(USERNAME, passwordHash, "ROLE_USER", "Test", "User", 25, "Test Address", "");
        testUser.setEmailVerified(true); // verificar email para el test
        
        when(userRepository.findByUsername(USERNAME))
                .thenReturn(Optional.of(testUser));

        var key = "0".repeat(64);
        userService = new UserService(
                new JwtService(key, 1L),
                new BCryptPasswordEncoder(),
                userRepository,
                new RefreshTokenService(1L, 20, mock())
        );
    }

    @Test
    void loginUser() {
        var response = userService.loginUser(new UserLoginDTO(USERNAME, PASSWORD));
        assertNotNull(response.orElseThrow());
    }

    @Test
    void loginWithWrongPassword() {
        var response = userService.loginUser(new UserLoginDTO(USERNAME, PASSWORD + "_wrong"));
        assertEquals(Optional.empty(), response);
    }

    @Test
    void loginNonexistentUser() {
        var response = userService.loginUser(new UserLoginDTO(USERNAME + "_wrong", PASSWORD));
        assertEquals(Optional.empty(), response);
    }

    @Test
    void loginWithUnverifiedEmail() {
        // Crear usuario con email NO verificado
        var passwordEncoder = new BCryptPasswordEncoder();
        var passwordHash = passwordEncoder.encode(PASSWORD);
        User unverifiedUser = new User("unverified", passwordHash, "ROLE_USER", "Test", "User", 25, "Test Address", "");
        // email_verified queda false por defecto
        
        UserRepository userRepository = mock();
        when(userRepository.findByUsername("unverified"))
                .thenReturn(Optional.of(unverifiedUser));
        
        var key = "0".repeat(64);
        var userServiceForTest = new UserService(
                new JwtService(key, 1L),
                new BCryptPasswordEncoder(),
                userRepository,
                new RefreshTokenService(1L, 20, mock())
        );
        
        var response = userServiceForTest.loginUser(new UserLoginDTO("unverified", PASSWORD));
        assertEquals(Optional.empty(), response); // Debe fallar porque email no está verificado
    }
}