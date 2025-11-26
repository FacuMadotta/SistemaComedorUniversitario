package ar.uba.fi.ingsoft1.product_example.promotions.evaluators;

import ar.uba.fi.ingsoft1.product_example.promotions.PromotionCondition;
import ar.uba.fi.ingsoft1.product_example.promotions.dtos.CartDTO;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.conditionExceptions.NotAmountException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.AfterAll;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

import java.util.TimeZone;

class AfterHourEvaluatorTest {

    private static TimeZone originalTimeZone;

    @BeforeAll
    static void setArgentinaTimeZone() {
        originalTimeZone = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("America/Argentina/Buenos_Aires"));
    }

    @AfterAll
    static void restoreTimeZone() {
        if (originalTimeZone != null) TimeZone.setDefault(originalTimeZone);
    }

    @Test
    void evaluate_returnsTrue_whenCurrentHourEqualsAmount() {
        AfterHourEvaluator evaluator = new AfterHourEvaluator();
        int currentHour = LocalTime.now().getHour();

        PromotionCondition condition = PromotionCondition.builder().amount(currentHour).build();
        CartDTO cart = CartDTO.builder().totalAmount(0.0).products(java.util.List.of()).build();

        assertTrue(evaluator.evaluate(condition, cart, null));
    }

    @Test
    void evaluate_returnsTrue_whenCurrentHourGreaterThanAmount() {
        AfterHourEvaluator evaluator = new AfterHourEvaluator();
        int currentHour = LocalTime.now().getHour();
        int amount = currentHour - 1;
        if (amount < 0) amount = 0;

        PromotionCondition condition = PromotionCondition.builder().amount(amount).build();
        CartDTO cart = CartDTO.builder().totalAmount(0.0).products(java.util.List.of()).build();

        assertTrue(evaluator.evaluate(condition, cart, null));
    }

    @Test
    void evaluate_returnsFalse_whenCurrentHourLessThanAmount() {
        AfterHourEvaluator evaluator = new AfterHourEvaluator();
        int currentHour = LocalTime.now().getHour();
        int amount = currentHour + 1;
        if (amount > 24) amount = 24; // cap to 24 per verifyColumns rules

        PromotionCondition condition = PromotionCondition.builder().amount(amount).build();
        CartDTO cart = CartDTO.builder().totalAmount(0.0).products(java.util.List.of()).build();

        // If amount == 24 then currentHour >= 24 is false
        assertFalse(evaluator.evaluate(condition, cart, null));
    }

    @Test
    void verifyColumns_acceptsValidAmount() {
        AfterHourEvaluator evaluator = new AfterHourEvaluator();
        PromotionCondition condition = PromotionCondition.builder().amount(12).build();
        assertTrue(evaluator.verifyColumns(condition));
    }

    @Test
    void verifyColumns_throwsForNegativeAmount() {
        AfterHourEvaluator evaluator = new AfterHourEvaluator();
        PromotionCondition condition = PromotionCondition.builder().amount(-1).build();
        assertThrows(NotAmountException.class, () -> evaluator.verifyColumns(condition));
    }

    @Test
    void verifyColumns_throwsForAmountGreaterThan24() {
        AfterHourEvaluator evaluator = new AfterHourEvaluator();
        PromotionCondition condition = PromotionCondition.builder().amount(25).build();
        assertThrows(NotAmountException.class, () -> evaluator.verifyColumns(condition));
    }

    @Test
    void verifyColumns_throwsForNullAmount() {
        AfterHourEvaluator evaluator = new AfterHourEvaluator();
        PromotionCondition condition = PromotionCondition.builder().amount(null).build();
        assertThrows(NotAmountException.class, () -> evaluator.verifyColumns(condition));
    }
}
