package ar.uba.fi.ingsoft1.product_example.promotions;

import ar.uba.fi.ingsoft1.product_example.promotions.dtos.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PromotionServiceTest {

    private PromotionRepository promotionRepository;
    private PromotionConditionService conditionService;
    private PromotionBenefitService benefitService;
    private PromotionService promotionService;

    @BeforeEach
    void setUp() {
        promotionRepository = mock(PromotionRepository.class);
        conditionService = mock(PromotionConditionService.class);
        benefitService = mock(PromotionBenefitService.class);

        promotionService = new PromotionService(promotionRepository, conditionService, benefitService);
    }

    @Test
    void createPromotion_whenConditionsNull_benefitsPresent_shouldInvokeBenefitService() {
        PromotionBenefitCreateDTO benefit = PromotionBenefitCreateDTO.builder()
                .promotion_id(null)
                .benefit_type("PERCENTAGE")
                .value(0.0)
                .target_product_id(null)
                .build();

        PromotionCreateDTO dto = new PromotionCreateDTO(
                1L,
                "Promo 1",
                "Desc",
                LocalDate.of(2025,10,1),
                LocalDate.of(2025,10,31),
                Boolean.TRUE,
                null,
                benefit
        );

        when(promotionRepository.save(any())).thenAnswer(invocation -> {
            Promotion p = invocation.getArgument(0);
            return Promotion.builder()
                    .id(123L)
                    .name(p.getName())
                    .description(p.getDescription())
                    .start_date(p.getStart_date())
                    .end_date(p.getEnd_date())
                    .active(p.isActive())
                    .build();
        });
    Promotion result = promotionService.createPromotion(dto);
    verify(promotionRepository, times(1)).save(any());
    verifyNoInteractions(conditionService);
    verify(benefitService, times(1)).saveBenefitForPromotion(eq(dto.getBenefits()), any(Promotion.class));
    assertNotNull(result);
    }

    @Test
    void createPromotion_withConditionsAndBenefits_shouldInvokeServices() {
        PromotionConditionCreateDTO cond = PromotionConditionCreateDTO.builder()
                .promotion_id(null)
                .condition_type("MINIMUM_QUANTITY")
                .condition_value("")
                .amount(2)
                .week_day(null)
                .build();
        PromotionBenefitCreateDTO benefit = PromotionBenefitCreateDTO.builder()
                .promotion_id(null)
                .benefit_type("PERCENTAGE")
                .value(10.5)
                .target_product_id(null)
                .build();

        PromotionCreateDTO dto = new PromotionCreateDTO(
                55L,
                "Promo 2",
                "Desc2",
                LocalDate.of(2025,11,1),
                LocalDate.of(2025,11,30),
                Boolean.FALSE,
                List.of(cond),
                benefit
        );

        when(promotionRepository.save(any())).thenAnswer(invocation -> {
            Promotion p = invocation.getArgument(0);
            return Promotion.builder()
                    .id(55L)
                    .name(p.getName())
                    .description(p.getDescription())
                    .start_date(p.getStart_date())
                    .end_date(p.getEnd_date())
                    .active(p.isActive())
                    .build();
        });

        Promotion result = promotionService.createPromotion(dto);

        verify(promotionRepository, times(1)).save(any());

        verify(conditionService, times(1)).saveAllConditionsForPromotion(eq(dto.getConditions()), any(Promotion.class));
        verify(benefitService, times(1)).saveBenefitForPromotion(eq(dto.getBenefits()), any(Promotion.class));

        assertNotNull(result);
        assertEquals(55L, result.getId());
    }

    @Test
    void getActivePromotions_filtersByActiveAndDates() {
    Promotion activeWithin = Promotion.builder()
        .id(1L)
        .name("A")
        .description("d")
        .start_date(LocalDate.now().minusDays(1))
        .end_date(LocalDate.now().plusDays(1))
        .active(true)
        .build();

    Promotion inactive = Promotion.builder()
        .id(2L)
        .name("B")
        .description("d")
        .start_date(LocalDate.now().minusDays(10))
        .end_date(LocalDate.now().minusDays(5))
        .active(true)
        .build();

    Promotion notActiveFlag = Promotion.builder()
        .id(3L)
        .name("C")
        .description("d")
        .start_date(LocalDate.now().minusDays(1))
        .end_date(LocalDate.now().plusDays(5))
        .active(false)
        .build();

        when(promotionRepository.findAll()).thenReturn(List.of(activeWithin, inactive, notActiveFlag));

        List<Promotion> result = promotionService.getActivePromotions();

        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getId());
    }

    @Test
    void applyPromotion_whenMultiplePromotions_returnsLargestDiscountAndPromotion() {
        Promotion promoA = Promotion.builder()
                .id(10L)
                .name("A")
                .description("descA")
                .start_date(LocalDate.now().minusDays(1))
                .end_date(LocalDate.now().plusDays(1))
                .active(true)
                .build();

        Promotion promoB = Promotion.builder()
                .id(20L)
                .name("B")
                .description("descB")
                .start_date(LocalDate.now().minusDays(1))
                .end_date(LocalDate.now().plusDays(1))
                .active(true)
                .build();

        when(promotionRepository.findAll()).thenReturn(List.of(promoA, promoB));

        CartDTO cart = CartDTO.builder().totalAmount(100.0).products(List.of()).build();

        when(conditionService.evaluateConditionsForPromotion(eq(promoA), any(), any())).thenReturn(true);
        when(conditionService.evaluateConditionsForPromotion(eq(promoB), any(), any())).thenReturn(true);

        when(benefitService.calculateDiscountForPromotion(eq(promoA), any())).thenReturn(5.0);
        when(benefitService.calculateDiscountForPromotion(eq(promoB), any())).thenReturn(12.0);

        ApplyPromotionResponseDTO resp = promotionService.applyPromotion(cart, null);

        assertNotNull(resp);
        assertEquals(12.0, resp.getDiscountAmount());
        assertNotNull(resp.getAppliedPromotion());
        assertEquals(20L, resp.getAppliedPromotion().getId());
    }

    @Test
    void updatePromotion_updatesScalars_andDoesNotTouchConditionsOrBenefitsWhenNull() {
    Promotion existing = Promotion.builder()
        .id(200L)
        .name("Old")
        .description("old desc")
        .start_date(LocalDate.of(2025,1,1))
        .end_date(LocalDate.of(2025,12,31))
        .active(false)
        .build();

    when(promotionRepository.findById(200L)).thenReturn(java.util.Optional.of(existing));
    when(promotionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

    PromotionUpdateDTO dto = new PromotionUpdateDTO();
    dto.setName("New name");
    dto.setActive(Boolean.TRUE);

    Promotion updated = promotionService.updatePromotion(200L, dto);

    verify(promotionRepository, times(1)).findById(200L);
    verify(promotionRepository, times(1)).save(any());
    verifyNoInteractions(conditionService);
    verifyNoInteractions(benefitService);

    assertEquals("New name", updated.getName());
    assertTrue(updated.isActive());
    }

    @Test
    void updatePromotion_replacesConditionsWhenProvided() {
    Promotion existing = Promotion.builder()
        .id(201L)
        .name("P")
        .description("d")
        .start_date(LocalDate.of(2025,1,1))
        .end_date(LocalDate.of(2025,12,31))
        .active(true)
        .build();

    when(promotionRepository.findById(201L)).thenReturn(java.util.Optional.of(existing));
    when(promotionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

    PromotionConditionCreateDTO cond = PromotionConditionCreateDTO.builder()
        .promotion_id(null)
        .condition_type("MINIMUM_AMOUNT")
        .condition_value("100")
        .amount(null)
        .week_day(null)
        .build();

    PromotionUpdateDTO dto = new PromotionUpdateDTO();
    dto.setConditions(List.of(cond));

    Promotion updated = promotionService.updatePromotion(201L, dto);

    verify(conditionService, times(1)).replaceConditionsForPromotion(eq(dto.getConditions()), any(Promotion.class));
    verify(benefitService, never()).replaceBenefitForPromotion(any(), any(Promotion.class));
    assertNotNull(updated);
    }

    @Test
    void updatePromotion_clearsConditions_whenEmptyListProvided() {
    Promotion existing = Promotion.builder()
        .id(202L)
        .name("P2")
        .description("d2")
        .start_date(LocalDate.of(2025,1,1))
        .end_date(LocalDate.of(2025,12,31))
        .active(true)
        .build();

    when(promotionRepository.findById(202L)).thenReturn(java.util.Optional.of(existing));
    when(promotionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

    PromotionUpdateDTO dto = new PromotionUpdateDTO();
    dto.setConditions(List.of());

    Promotion updated = promotionService.updatePromotion(202L, dto);

    verify(conditionService, times(1)).replaceConditionsForPromotion(eq(dto.getConditions()), any(Promotion.class));
    assertNotNull(updated);
    }

    @Test
    void updatePromotion_replacesBenefitWhenProvided() {
    Promotion existing = Promotion.builder()
        .id(203L)
        .name("P3")
        .description("d3")
        .start_date(LocalDate.of(2025,1,1))
        .end_date(LocalDate.of(2025,12,31))
        .active(true)
        .build();

    when(promotionRepository.findById(203L)).thenReturn(java.util.Optional.of(existing));
    when(promotionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

    PromotionBenefitCreateDTO benefit = PromotionBenefitCreateDTO.builder()
        .promotion_id(null)
        .benefit_type("FIXED_AMOUNT")
        .value(5.0)
        .target_product_id(null)
        .build();

    PromotionUpdateDTO dto = new PromotionUpdateDTO();
    dto.setBenefits(benefit);

    Promotion updated = promotionService.updatePromotion(203L, dto);

    verify(benefitService, times(1)).replaceBenefitForPromotion(eq(dto.getBenefits()), any(Promotion.class));
    assertNotNull(updated);
    }

    
}
