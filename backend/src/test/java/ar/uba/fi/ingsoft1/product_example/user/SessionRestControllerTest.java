package ar.uba.fi.ingsoft1.product_example.user;

import ar.uba.fi.ingsoft1.product_example.common.exception.EmailNotVerifiedException;
import ar.uba.fi.ingsoft1.product_example.common.exception.IncorrectCredentialsException;
import ar.uba.fi.ingsoft1.product_example.user.dtos.RefreshDTO;
import ar.uba.fi.ingsoft1.product_example.user.dtos.TokenDTO;
import ar.uba.fi.ingsoft1.product_example.user.dtos.UserLoginDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class SessionRestControllerTest {

    private UserService userService;
    private SessionRestController controller;

    @BeforeEach
    void setUp() {
        userService = mock(UserService.class);
        controller = new SessionRestController(userService);
    }

    @Test
    void login_returnsTokenWhenServiceReturnsIt() throws Exception {
        UserLoginDTO loginDTO = mock(UserLoginDTO.class);
        TokenDTO tokenDTO = mock(TokenDTO.class);

        when(userService.loginUser(loginDTO)).thenReturn(Optional.of(tokenDTO));

        TokenDTO result = controller.login(loginDTO);

        assertThat(result).isSameAs(tokenDTO);
        verify(userService).loginUser(loginDTO);
        verify(userService, never()).findByUsername(anyString());
    }

    @Test
    void login_throwsEmailNotVerifiedWhenUserExistsAndNotVerified() throws Exception {
        UserLoginDTO loginDTO = mock(UserLoginDTO.class);
        when(loginDTO.username()).thenReturn("user@mail.com");

        when(userService.loginUser(loginDTO)).thenReturn(Optional.empty());

        User user = User.builder()
                .username("user@mail.com")
                .password("pwd")
                .role("ROLE_USER")
                .build();

        when(userService.findByUsername("user@mail.com")).thenReturn(Optional.of(user));

        assertThrows(EmailNotVerifiedException.class, () -> controller.login(loginDTO));
    }

    @Test
    void login_throwsIncorrectCredentialsWhenUserNotFound() throws Exception {
        UserLoginDTO loginDTO = mock(UserLoginDTO.class);
        when(loginDTO.username()).thenReturn("unknown@mail.com");

        when(userService.loginUser(loginDTO)).thenReturn(Optional.empty());
        when(userService.findByUsername("unknown@mail.com")).thenReturn(Optional.empty());

        assertThrows(IncorrectCredentialsException.class, () -> controller.login(loginDTO));
    }

    @Test
    void refresh_returnsTokenWhenPresent() throws Exception {
        RefreshDTO refreshDTO = mock(RefreshDTO.class);
        TokenDTO tokenDTO = mock(TokenDTO.class);

        when(userService.refresh(refreshDTO)).thenReturn(Optional.of(tokenDTO));

        TokenDTO result = controller.refresh(refreshDTO);

        assertThat(result).isSameAs(tokenDTO);
    }

    @Test
    void refresh_throwsUnauthorizedWhenTokenInvalid() throws Exception {
        RefreshDTO refreshDTO = mock(RefreshDTO.class);

        when(userService.refresh(refreshDTO)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> controller.refresh(refreshDTO));
    }
}
