package ar.uba.fi.ingsoft1.product_example.menu.stock;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class StockControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StockService stockService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getAllStock_returnsList() throws Exception {
        Stock s1 = Stock.builder().id(1L).quantity(5L).build();
        Stock s2 = Stock.builder().id(2L).quantity(8L).build();

        when(stockService.getAllStock()).thenReturn(List.of(s1, s2));

        mockMvc.perform(get("/stock"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1L));
    }

    @Test
    void getMenuIngredients_returnsStockForMenu() throws Exception {
        Long menuId = 10L;
        Stock s1 = Stock.builder().id(1L).quantity(3L).build();

        when(stockService.getStockByMenuId(menuId)).thenReturn(List.of(s1));

        mockMvc.perform(get("/stock/menu/{menuId}", menuId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1L));
    }

    @Test
    void getIngredientUsage_returnsStockForIngredient() throws Exception {
        Long ingredientId = 5L;
        Stock s1 = Stock.builder().id(1L).quantity(3L).build();

        when(stockService.getStockByIngredientId(ingredientId)).thenReturn(List.of(s1));

        mockMvc.perform(get("/stock/ingredient/{ingredientId}", ingredientId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1L));
    }

    @Test
    void getLowStock_usesThresholdAndReturnsList() throws Exception {
        Long threshold = 7L;
        Stock s1 = Stock.builder().id(1L).quantity(5L).build();

        when(stockService.getLowStockItems(threshold)).thenReturn(List.of(s1));

        mockMvc.perform(get("/stock/low").param("threshold", threshold.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].quantity").value(5L));
    }

    @Test
    void addIngredientToMenu_createsStockAndReturnsIt() throws Exception {
        Long menuId = 3L;
        Long ingredientId = 4L;
        Long quantityNeeded = 10L;

        Stock saved = Stock.builder()
                .id(1L)
                .quantity(quantityNeeded)
                .build();

        when(stockService.addIngredientToMenu(menuId, ingredientId, quantityNeeded))
                .thenReturn(saved);

        String body = """
                {
                  "ingredientId": %d,
                  "quantityNeeded": %d
                }
                """.formatted(ingredientId, quantityNeeded);

        mockMvc.perform(post("/stock/menu/{menuId}/add-ingredient", menuId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.quantity").value(quantityNeeded));
    }

    @Test
    void removeIngredientFromMenu_callsServiceAndReturnsNoContent() throws Exception {
        Long menuId = 3L;
        Long ingredientId = 4L;

        mockMvc.perform(delete("/stock/menu/{menuId}/ingredient/{ingredientId}", menuId, ingredientId))
                .andExpect(status().isNoContent());

        verify(stockService, times(1)).removeIngredientFromMenu(menuId, ingredientId);
    }

    @Test
    void updateIngredientQuantity_updatesAndReturnsStock() throws Exception {
        Long menuId = 3L;
        Long ingredientId = 4L;
        Long newQuantity = 20L;

        Stock updated = Stock.builder()
                .id(1L)
                .quantity(newQuantity)
                .build();

        when(stockService.updateRequiredQuantity(menuId, ingredientId, newQuantity))
                .thenReturn(updated);

        String body = """
                {
                  "quantityNeeded": %d
                }
                """.formatted(newQuantity);

        mockMvc.perform(put("/stock/menu/{menuId}/ingredient/{ingredientId}", menuId, ingredientId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.quantity").value(newQuantity));
    }

    @Test
    void canPrepareMenu_returnsBoolean() throws Exception {
        Long menuId = 3L;
        Integer portions = 2;

        when(stockService.canPrepareMenu(menuId, portions)).thenReturn(true);

        mockMvc.perform(get("/stock/menu/{menuId}/can-prepare", menuId)
                        .param("portions", portions.toString()))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }
}
