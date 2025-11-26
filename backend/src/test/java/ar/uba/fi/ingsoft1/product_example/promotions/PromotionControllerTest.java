package ar.uba.fi.ingsoft1.product_example.promotions;

import ar.uba.fi.ingsoft1.product_example.promotions.dtos.PromotionBenefitCreateDTO;
import ar.uba.fi.ingsoft1.product_example.promotions.dtos.PromotionCreateDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PromotionControllerTest {

    private PromotionService promotionService;
    private PromotionController promotionController;

    @BeforeEach
    void setUp() {
        promotionService = mock(PromotionService.class);
        promotionController = new PromotionController(promotionService);
    }

    @Test
    void getAllPromotions_delegatesToService() {
        when(promotionService.getAllPromotions()).thenReturn(List.of());
        List<Promotion> res = promotionController.getAllPromotions();
        verify(promotionService, times(1)).getAllPromotions();
        assertNotNull(res);
    }

    @Test
    void getPromotionById_delegatesToService() {
        PromotionCreateDTO dto = new PromotionCreateDTO(10L, "X", "d", LocalDate.now(), LocalDate.now(), Boolean.TRUE, null, null);
        when(promotionService.getPromotionById(10L)).thenReturn(dto);
        PromotionCreateDTO res = promotionController.getPromotionById(10L);
        verify(promotionService, times(1)).getPromotionById(10L);
        assertEquals(10L, res.getId());
    }

    @Test
    void createPromotion_delegatesToService() {
        PromotionBenefitCreateDTO benefit = new PromotionBenefitCreateDTO(null, "porcentaje", 0.0, null, null);
        PromotionCreateDTO dto = new PromotionCreateDTO(99L, "n","d",LocalDate.now(),LocalDate.now(),Boolean.TRUE,null,benefit);
        Promotion created = Promotion.builder().id(99L).name("n").description("d").start_date(LocalDate.now()).end_date(LocalDate.now()).active(true).build();
        when(promotionService.createPromotion(dto)).thenReturn(created);

        var resp = promotionController.createPromotion(dto);

        verify(promotionService, times(1)).createPromotion(dto);
        assertNotNull(resp);
        assertEquals(201, resp.getStatusCodeValue());
        assertEquals(99L, resp.getBody().getId());
    }

    @Test
    void deletePromotion_delegatesToService() {
        promotionController.deletePromotion(5L);
        verify(promotionService, times(1)).deletePromotion(5L);
    }

    @Test
    void getActivePromotions_delegatesToService() {
        when(promotionService.getActivePromotions()).thenReturn(List.of());
        promotionController.getActivePromotions();
        verify(promotionService, times(1)).getActivePromotions();
    }
}
