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

import ar.uba.fi.ingsoft1.product_example.user.dtos.*;
import ar.uba.fi.ingsoft1.product_example.user.UserRepository;
import ar.uba.fi.ingsoft1.product_example.user.User;
import ar.uba.fi.ingsoft1.product_example.user.UserService;

class UserServiceTest {

    private UserService userService;
    private UserRepository userRepository = mock(UserRepository.class);
    private static final String USERNAME = "user";
    private static final String PASSWORD = "password";

    @BeforeEach
    void setup() {
        var passwordEncoder = new BCryptPasswordEncoder();
        var passwordHash = passwordEncoder.encode(PASSWORD);

        when(userRepository.findByUsername(anyString()))
                .thenReturn(Optional.empty());
        
        User testUser = new User(USERNAME, passwordHash, "ROLE_USER", "Test", "User", 25, "Test Address", "");
        testUser.setEmail_verified(true);
        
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
    void whenLoginWithValidCredentialsAndVerifiedEmailShouldReturnToken() {
        var response = userService.loginUser(new UserLoginDTO(USERNAME, PASSWORD));
        assertNotNull(response.orElseThrow());
    }

    @Test
    void whenLoginWithWrongPasswordShouldFail() {
        var response = userService.loginUser(new UserLoginDTO(USERNAME, PASSWORD + "_wrong"));
        assertEquals(Optional.empty(), response);
    }

    @Test
    void whenLoginWithNonExistentUserShouldFail() {
        var response = userService.loginUser(new UserLoginDTO(USERNAME + "_wrong", PASSWORD));
        assertEquals(Optional.empty(), response);
    }

    @Test
    void whenLoginWithUnverifiedEmailShouldFail() {
        Optional<User> test_user = userRepository.findByUsername(USERNAME);
        test_user.ifPresent(u -> u.setEmail_verified(false));
        var response = userService.loginUser(new UserLoginDTO(USERNAME, PASSWORD));
        assertEquals(Optional.empty(), response);
    }
}