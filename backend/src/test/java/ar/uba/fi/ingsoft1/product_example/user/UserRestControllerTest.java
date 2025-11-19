package ar.uba.fi.ingsoft1.product_example.user;

import ar.uba.fi.ingsoft1.product_example.user.dtos.UserCreateDTO;
import ar.uba.fi.ingsoft1.product_example.user.dtos.UserDataDTO;
import ar.uba.fi.ingsoft1.product_example.web.ApiResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class UserRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserService userService;

    @MockBean
    private EmailService emailService;

    @Test
    void signUp_createsUser_andSendsVerificationEmail() throws Exception {
        UserCreateDTO dto = new UserCreateDTO(
                "newuser@example.com",
                "password123",
                "Nombre",
                "Apellido",
                23,
                "CABA",
                "ROLE_USER",
                null,
                null
        );

        User created = new User();
        created.setUsername("newuser@example.com");
        created.setVerification_token("token-123");

        when(userService.createUserUnverified(any(UserCreateDTO.class)))
                .thenReturn(Optional.of(created));

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(content().string(containsString("Usuario creado")));

        verify(userService, times(1)).createUserUnverified(any(UserCreateDTO.class));
        verify(emailService, times(1))
                .sendVerificationMail("newuser@example.com", "token-123");
    }

    @Test
    void signUp_returnsConflict_whenUserAlreadyExists() throws Exception {
        UserCreateDTO dto = new UserCreateDTO(
                "existing@example.com",
                "password123",
                "Nombre",
                "Apellido",
                23,
                "CABA",
                "ROLE_USER",
                null,
                null
        );

        when(userService.createUserUnverified(any(UserCreateDTO.class)))
                .thenReturn(Optional.empty());

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isConflict())
                .andExpect(content().string(containsString("Usuario ya existe")));

        verify(userService, times(1)).createUserUnverified(any(UserCreateDTO.class));
        verify(emailService, never()).sendVerificationMail(anyString(), anyString());
    }
    
    @Test
    void getAllUsers_returnsListOfUsers() throws Exception {
        List<UserDataDTO> users = List.of(
                new UserDataDTO(1L, "user1@example.com", "User1", "Last1", "ROLE_USER"),
                new UserDataDTO(2L, "user2@example.com", "User2", "Last2", "ROLE_ADMIN")
        );

        when(userService.getAllUsers()).thenReturn(users);

        mockMvc.perform(get("/users/admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].username").value("user1@example.com"))
                .andExpect(jsonPath("$[1].role").value("ROLE_ADMIN"));

        verify(userService, times(1)).getAllUsers();
    }
}
