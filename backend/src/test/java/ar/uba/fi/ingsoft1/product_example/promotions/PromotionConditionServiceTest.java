package ar.uba.fi.ingsoft1.product_example.promotions;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ar.uba.fi.ingsoft1.product_example.promotions.enums.ConditionTypes;
import ar.uba.fi.ingsoft1.product_example.promotions.enums.Operator;
import ar.uba.fi.ingsoft1.product_example.promotions.enums.WeekDay;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PromotionConditionServiceTest {

    private PromotionConditionRepository conditionRepository;
    private PromotionConditionService conditionService;

    @BeforeEach
    void setUp() {
        conditionRepository = mock(PromotionConditionRepository.class);
        conditionService = new PromotionConditionService(conditionRepository);
    }

    @Test
    void evaluateConditions_emptyList_returnsTrue() {
        Promotion promo = Promotion.builder().id(1L).name("P").description("d").start_date(LocalDate.now()).end_date(LocalDate.now()).active(true).build();
        when(conditionRepository.findByPromotionId(1L)).thenReturn(List.of());

        CartDTO cart = CartDTO.builder().totalAmount(0.0).products(List.of()).build();

        assertTrue(conditionService.evaluateConditionsForPromotion(promo, cart));
    }

    @Test
    void evaluateConditions_minimumQuantity_passAndFail() {
        Promotion promo = Promotion.builder().id(2L).name("PQ").description("d").start_date(LocalDate.now()).end_date(LocalDate.now()).active(true).build();
        PromotionCondition cond = PromotionCondition.builder()
                .promotion(promo)
                .condition_type(ConditionTypes.MINIMUM_QUANTITY)
                .operator(Operator.GREATER_OR_EQUAL)
                .amount(3)
                .build();

        when(conditionRepository.findByPromotionId(2L)).thenReturn(List.of(cond));

        MenuCartDTO line1 = MenuCartDTO.builder().productId(1L).quantity(2).unitPrice(10.0).build();
        MenuCartDTO line2 = MenuCartDTO.builder().productId(2L).quantity(2).unitPrice(5.0).build();
        CartDTO cart = CartDTO.builder().totalAmount(30.0).products(List.of(line1, line2)).build();

        // total quantity = 4 >= 3 -> true
        assertTrue(conditionService.evaluateConditionsForPromotion(promo, cart));

        // reduce quantities -> total 2 < 3 -> false
        MenuCartDTO l3 = MenuCartDTO.builder().productId(1L).quantity(1).unitPrice(10.0).build();
        CartDTO cart2 = CartDTO.builder().totalAmount(10.0).products(List.of(l3)).build();
        assertFalse(conditionService.evaluateConditionsForPromotion(promo, cart2));
    }

    @Test
    void evaluateConditions_minimumAmount() {
        Promotion promo = Promotion.builder().id(3L).name("PA").description("d").start_date(LocalDate.now()).end_date(LocalDate.now()).active(true).build();
        PromotionCondition cond = PromotionCondition.builder()
                .promotion(promo)
                .condition_type(ConditionTypes.MINIMUM_AMOUNT)
                .operator(Operator.GREATER_OR_EQUAL)
                .amount(50)
                .build();

        when(conditionRepository.findByPromotionId(3L)).thenReturn(List.of(cond));

        CartDTO cart = CartDTO.builder().totalAmount(60.0).products(List.of()).build();
        assertTrue(conditionService.evaluateConditionsForPromotion(promo, cart));

        CartDTO cart2 = CartDTO.builder().totalAmount(40.0).products(List.of()).build();
        assertFalse(conditionService.evaluateConditionsForPromotion(promo, cart2));
    }

    @Test
    void evaluateConditions_specificDay() {
        Promotion promo = Promotion.builder().id(4L).name("PD").description("d").start_date(LocalDate.now()).end_date(LocalDate.now()).active(true).build();
        int todayVal = LocalDate.now().getDayOfWeek().getValue();
        PromotionCondition cond = PromotionCondition.builder()
                .promotion(promo)
                .condition_type(ConditionTypes.SPECIFIC_DAY)
                .operator(Operator.EQUALS)
                .week_day(WeekDay.fromValue(todayVal))
                .build();

        when(conditionRepository.findByPromotionId(4L)).thenReturn(List.of(cond));

        CartDTO cart = CartDTO.builder().totalAmount(0.0).products(List.of()).build();
        assertTrue(conditionService.evaluateConditionsForPromotion(promo, cart));
    }

    @Test
    void evaluateConditions_productCondition() {
        Promotion promo = Promotion.builder().id(5L).name("PP").description("d").start_date(LocalDate.now()).end_date(LocalDate.now()).active(true).build();
        PromotionCondition cond = PromotionCondition.builder()
                .promotion(promo)
                .condition_type(ConditionTypes.PRODUCT)
                .condition_value("42")
                .operator(Operator.GREATER_OR_EQUAL)
                .amount(2)
                .build();

        when(conditionRepository.findByPromotionId(5L)).thenReturn(List.of(cond));

        MenuCartDTO line = MenuCartDTO.builder().productId(42L).quantity(3).unitPrice(10.0).build();
        CartDTO cart = CartDTO.builder().totalAmount(30.0).products(List.of(line)).build();
        assertTrue(conditionService.evaluateConditionsForPromotion(promo, cart));

        MenuCartDTO line2 = MenuCartDTO.builder().productId(42L).quantity(1).unitPrice(10.0).build();
        CartDTO cart2 = CartDTO.builder().totalAmount(10.0).products(List.of(line2)).build();
        assertFalse(conditionService.evaluateConditionsForPromotion(promo, cart2));
    }
}
