package ar.uba.fi.ingsoft1.product_example.promotions.evaluators;

import ar.uba.fi.ingsoft1.product_example.menu.menu.MenuRepository;
import ar.uba.fi.ingsoft1.product_example.promotions.PromotionCondition;
import ar.uba.fi.ingsoft1.product_example.promotions.dtos.CartDTO;
import ar.uba.fi.ingsoft1.product_example.promotions.enums.Operator;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.conditionExceptions.NotAmountException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MinimumQuantityConditionEvaluatorTest {

    @Mock
    private MenuRepository menuRepository;
    
    @Test
    void evaluate_doesNotThrow_forValidConditionAndCart() {
        MinimumQuantityConditionEvaluator evaluator = new MinimumQuantityConditionEvaluator(menuRepository);

        PromotionCondition condition = PromotionCondition.builder()
                .condition_value("10")
                .amount(2)
                .operator(Operator.GREATER_OR_EQUAL)
                .build();

        CartDTO cart = CartDTO.builder()
                .totalAmount(0.0)
                .products(List.of())
                .build();

        assertDoesNotThrow(() -> evaluator.evaluate(condition, cart, null));
    }

    @Test
    void verifyColumns_returnsTrue_forValidCondition() {
        when(menuRepository.existsById(10L)).thenReturn(true);

        MinimumQuantityConditionEvaluator evaluator = new MinimumQuantityConditionEvaluator(menuRepository);

        PromotionCondition condition = PromotionCondition.builder()
                .condition_value("10")
                .amount(1)
                .build();

        assertThat(evaluator.verifyColumns(condition)).isTrue();
    }

    @Test
    void verifyColumns_throwsNotAmountException_whenAmountInvalid() {
        when(menuRepository.existsById(10L)).thenReturn(true);

        MinimumQuantityConditionEvaluator evaluator = new MinimumQuantityConditionEvaluator(menuRepository);

        PromotionCondition condition = PromotionCondition.builder()
                .condition_value("10")
                .amount(0)
                .build();

        assertThrows(NotAmountException.class,
                () -> evaluator.verifyColumns(condition));
    }
}
