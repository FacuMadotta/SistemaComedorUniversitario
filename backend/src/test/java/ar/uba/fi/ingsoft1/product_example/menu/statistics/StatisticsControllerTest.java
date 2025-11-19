package ar.uba.fi.ingsoft1.product_example.menu.statistics;

import ar.uba.fi.ingsoft1.product_example.menu.dtos.PeriodDemandDTO;
import ar.uba.fi.ingsoft1.product_example.menu.dtos.ProductConsumptionDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class StatisticsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StatisticsService statisticsService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void consumption_returnsListOfProductConsumption() throws Exception {
        List<ProductConsumptionDTO> mockList = List.of(
                new ProductConsumptionDTO("Pizza", 10L),
                new ProductConsumptionDTO("Milanesa", 5L)
        );

        when(statisticsService.getProductConsumption(any(), any()))
                .thenReturn(mockList);

        mockMvc.perform(get("/stats/consumption"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].producto").value("Pizza"))
                .andExpect(jsonPath("$[0].cantidad_vendida").value(10));
    }

    @Test
    void topProducts_returnsListOfTopProducts() throws Exception {
        List<ProductConsumptionDTO> mockList = List.of(
                new ProductConsumptionDTO("Pizza", 10L),
                new ProductConsumptionDTO("Milanesa", 8L)
        );

        when(statisticsService.getTopProducts(anyInt(), any(), any()))
                .thenReturn(mockList);

        mockMvc.perform(get("/stats/top-products")
                        .param("n", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[1].producto").value("Milanesa"));
    }

    @Test
    void periods_returnsListOfPeriodDemand() throws Exception {
        List<PeriodDemandDTO> mockList = List.of(
                new PeriodDemandDTO("00:00-01:00", 7L),
                new PeriodDemandDTO("01:00-02:00", 3L)
        );

        when(statisticsService.getPeriodsDemand(anyString(), any(), any()))
                .thenReturn(mockList);

        mockMvc.perform(get("/stats/periods")
                        .param("period", "hour"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].periodo").value("00:00-01:00"))
                .andExpect(jsonPath("$[0].pedidos").value(7));
    }
}
