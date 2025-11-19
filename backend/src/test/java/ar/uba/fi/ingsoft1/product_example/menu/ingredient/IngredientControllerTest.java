package ar.uba.fi.ingsoft1.product_example.menu.ingredient;

import ar.uba.fi.ingsoft1.product_example.menu.stock.Stock;
import ar.uba.fi.ingsoft1.product_example.menu.stock.StockService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import ar.uba.fi.ingsoft1.product_example.menu.ingredients.Ingredient;
import ar.uba.fi.ingsoft1.product_example.menu.ingredients.IngredientService;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class IngredientControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private IngredientService ingredientService;

    @MockBean
    private StockService stockService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getAllIngredients_returnsList() throws Exception {
        Ingredient i1 = Ingredient.builder().id(1L).name("Tomate").quantity(100L).build();
        Ingredient i2 = Ingredient.builder().id(2L).name("Lechuga").quantity(50L).build();

        when(ingredientService.getAllIngredients()).thenReturn(List.of(i1, i2));

        mockMvc.perform(get("/ingredients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Tomate"));
    }

    @Test
    void getIngredientById_returnsIngredient() throws Exception {
        Ingredient i1 = Ingredient.builder().id(1L).name("Tomate").quantity(100L).build();
        when(ingredientService.getIngredientById(1L)).thenReturn(i1);

        mockMvc.perform(get("/ingredients/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Tomate"));
    }

    @Test
    void getIngredientUsage_returnsListOfStock() throws Exception {
        Stock s1 = new Stock(); // no hace falta setear campos, solo que exista un elemento
        when(stockService.getStockByIngredientId(1L)).thenReturn(List.of(s1));

        mockMvc.perform(get("/ingredients/{id}/usage", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void createIngredient_returnsCreatedIngredient() throws Exception {
        Ingredient newIng = Ingredient.builder().name("Tomate").quantity(100L).build();
        Ingredient savedIng = Ingredient.builder().id(1L).name("Tomate").quantity(100L).build();

        when(ingredientService.createIngredient(newIng)).thenReturn(savedIng);

        mockMvc.perform(post("/ingredients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newIng)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Tomate"));
    }

    @Test
    void updateIngredient_returnsUpdatedIngredient() throws Exception {
        Ingredient updated = Ingredient.builder().id(1L).name("Tomate cherry").quantity(80L).build();

        when(ingredientService.updateIngredient(1L, updated)).thenReturn(updated);

        mockMvc.perform(put("/ingredients/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Tomate cherry"));
    }

    @Test
    void deleteIngredient_returnsNoContent() throws Exception {
        mockMvc.perform(delete("/ingredients/{id}", 1L))
                .andExpect(status().isNoContent());

        verify(ingredientService, times(1)).deleteIngredient(1L);
    }
}