package ar.uba.fi.ingsoft1.product_example.menu;

import com.fasterxml.jackson.databind.ObjectMapper;

import ar.uba.fi.ingsoft1.product_example.config.security.JwtService;
import ar.uba.fi.ingsoft1.product_example.config.security.SecurityConfig;

import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;

import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class MenuControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MenuService menuService;

    @Autowired
    private ObjectMapper objectMapper;


    @Test
    void getAllMenus_returnsList() throws Exception {
        List<Menu> mockMenus = List.of(
                new Menu(1L, "Milanesa", "Con papas", 1500L, true),
                new Menu(2L, "Ensalada", "Vegetariana", 1000L, true)
        );

        when(menuService.getAllMenus()).thenReturn(mockMenus);

        mockMvc.perform(get("/menu"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Milanesa"));
    }

    @Test
    void createMenu_returnsSavedMenu() throws Exception {
        Menu newMenu = new Menu(null, "Pizza", "Mozzarella", 1800L, true);
        Menu savedMenu = new Menu(3L, "Pizza", "Mozzarella", 1800L, true);

        when(menuService.createMenu(newMenu)).thenReturn(savedMenu);

        mockMvc.perform(post("/menu")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newMenu)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.name").value("Pizza"));
    }
}
