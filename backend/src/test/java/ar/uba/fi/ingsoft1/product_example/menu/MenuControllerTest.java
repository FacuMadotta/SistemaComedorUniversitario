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
        List<MenuListDTO> mockMenus = List.of(
                MenuListDTO.fromEntity(Menu.builder().id(1L).name("Milanesa").description("Con papas").price(1500L).disponibility(true).build()),
                MenuListDTO.fromEntity(Menu.builder().id(2L).name("Ensalada").description("Vegetariana").price(1000L).disponibility(true).build())
        );

        when(menuService.getAllMenusDTO()).thenReturn(mockMenus);

        mockMvc.perform(get("/menu"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Milanesa"));
    }

    @Test
    void createMenu_returnsSavedMenu() throws Exception {
        Menu newMenu = Menu.builder().name("Pizza").description("Mozzarella").price(1800L).disponibility(true).build();
        Menu savedMenu = Menu.builder().id(3L).name("Pizza").description("Mozzarella").price(1800L).disponibility(true).build();

        when(menuService.createMenu(newMenu)).thenReturn(savedMenu);

        mockMvc.perform(post("/menu")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newMenu)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.name").value("Pizza"));
    }
}
