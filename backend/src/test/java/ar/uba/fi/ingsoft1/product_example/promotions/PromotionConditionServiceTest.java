package ar.uba.fi.ingsoft1.product_example.promotions;

import ar.uba.fi.ingsoft1.product_example.promotions.dtos.CartDTO;
import ar.uba.fi.ingsoft1.product_example.promotions.dtos.MenuCartDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ar.uba.fi.ingsoft1.product_example.menu.menu.Menu;
import ar.uba.fi.ingsoft1.product_example.menu.menu.MenuRepository;
import ar.uba.fi.ingsoft1.product_example.promotions.enums.ConditionTypes;
import ar.uba.fi.ingsoft1.product_example.promotions.enums.Operator;
import ar.uba.fi.ingsoft1.product_example.promotions.enums.WeekDay;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.CategoryCountConditionEvaluator;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.InvalidConditionCategoryValueException;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.conditionExceptions.NotAmountException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PromotionConditionServiceTest {

    private PromotionConditionRepository conditionRepository;
    private PromotionConditionService conditionService;
    private MenuRepository menuRepository;

    @BeforeEach
    void setUp() {
        conditionRepository = mock(PromotionConditionRepository.class);
        menuRepository = mock(MenuRepository.class);
        conditionService = new PromotionConditionService(conditionRepository, menuRepository);
    }

    @Test
    void evaluateConditions_emptyList_returnsTrue() {
        Promotion promo = Promotion.builder().id(1L).name("P").description("d").start_date(LocalDate.now()).end_date(LocalDate.now()).active(true).build();
        when(conditionRepository.findByPromotionId(1L)).thenReturn(List.of());

        CartDTO cart = CartDTO.builder().totalAmount(0.0).products(List.of()).build();

        assertTrue(conditionService.evaluateConditionsForPromotion(promo, cart, null));
    }

    @Test
    void evaluateConditions_minimumQuantity_passAndFail() {
        Promotion promo = Promotion.builder().id(2L).name("PQ").description("d").start_date(LocalDate.now()).end_date(LocalDate.now()).active(true).build();

        PromotionCondition cond = PromotionCondition.builder()
            .promotion(promo)
            .condition_type(ConditionTypes.MINIMUM_QUANTITY)
            .operator(Operator.GREATER_OR_EQUAL)
            .amount(3)
            .condition_value("1")
            .build();

        when(conditionRepository.findByPromotionId(2L)).thenReturn(List.of(cond));

        MenuCartDTO line1 = MenuCartDTO.builder().productId(1L).quantity(3).unitPrice(10.0).build();
        MenuCartDTO line2 = MenuCartDTO.builder().productId(2L).quantity(2).unitPrice(5.0).build();
        CartDTO cart = CartDTO.builder().totalAmount(30.0).products(List.of(line1, line2)).build();

        assertTrue(conditionService.evaluateConditionsForPromotion(promo, cart, null));

        MenuCartDTO l3 = MenuCartDTO.builder().productId(1L).quantity(2).unitPrice(10.0).build();
        CartDTO cart2 = CartDTO.builder().totalAmount(20.0).products(List.of(l3)).build();
        assertFalse(conditionService.evaluateConditionsForPromotion(promo, cart2, null));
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
        assertTrue(conditionService.evaluateConditionsForPromotion(promo, cart, null));

        CartDTO cart2 = CartDTO.builder().totalAmount(40.0).products(List.of()).build();
        assertFalse(conditionService.evaluateConditionsForPromotion(promo, cart2, null));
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
        assertTrue(conditionService.evaluateConditionsForPromotion(promo, cart, null));
    }

        @Test
    public void evaluateCategoryCount_returnsTrue_whenCategoryCountMeetsAmount() {
        CategoryCountConditionEvaluator evaluator = new CategoryCountConditionEvaluator(menuRepository);

        PromotionCondition condition = PromotionCondition.builder()
                .condition_value("Ensaladas")
                .operator(Operator.GREATER_OR_EQUAL)
                .amount(2)
                .build();

        MenuCartDTO item1 = MenuCartDTO.builder().productId(1L).quantity(1).unitPrice(100.0).build();
        MenuCartDTO item2 = MenuCartDTO.builder().productId(2L).quantity(1).unitPrice(120.0).build();

        CartDTO cart = CartDTO.builder().totalAmount(220.0).products(List.of(item1, item2)).build();

        when(menuRepository.findById(1L)).thenReturn(Optional.of(Menu.builder().id(1L).category("Ensaladas").build()));
        when(menuRepository.findById(2L)).thenReturn(Optional.of(Menu.builder().id(2L).category("Ensaladas").build()));

        assertTrue(evaluator.evaluate(condition, cart, null));
    }

    @Test
    public void evaluateCategoryCount_returnsFalse_whenNoProductsInCategory() {
        CategoryCountConditionEvaluator evaluator = new CategoryCountConditionEvaluator(menuRepository);

        PromotionCondition condition = PromotionCondition.builder()
                .condition_value("Pastas")
                .operator(Operator.GREATER_OR_EQUAL)
                .amount(1)
                .build();

        MenuCartDTO item1 = MenuCartDTO.builder().productId(3L).quantity(1).unitPrice(90.0).build();

        CartDTO cart = CartDTO.builder().totalAmount(90.0).products(List.of(item1)).build();

        when(menuRepository.findById(3L)).thenReturn(Optional.of(Menu.builder().id(3L).category("Ensaladas").build()));

        assertFalse(evaluator.evaluate(condition, cart, null));
    }

    @Test
    public void verifyColumnsCategoryCount_throwsWhenCategoryValueEmpty() {
        CategoryCountConditionEvaluator evaluator = new CategoryCountConditionEvaluator(menuRepository);

        PromotionCondition condition = PromotionCondition.builder()
                .condition_value("")
                .operator(Operator.GREATER_OR_EQUAL)
                .amount(1)
                .build();

        assertThrows(InvalidConditionCategoryValueException.class, () -> evaluator.verifyColumns(condition));
    }

    @Test
    public void verifyColumnsCategoryCount_throwsWhenAmountNotPositive() {
        CategoryCountConditionEvaluator evaluator = new CategoryCountConditionEvaluator(menuRepository);

        PromotionCondition condition = PromotionCondition.builder()
                .condition_value("Ensaladas")
                .operator(Operator.GREATER_OR_EQUAL)
                .amount(0)
                .build();

        assertThrows(NotAmountException.class, () -> evaluator.verifyColumns(condition));
    }
}
