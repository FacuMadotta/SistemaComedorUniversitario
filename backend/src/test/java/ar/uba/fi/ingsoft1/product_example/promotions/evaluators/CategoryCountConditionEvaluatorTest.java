package ar.uba.fi.ingsoft1.product_example.promotions.evaluators;

import ar.uba.fi.ingsoft1.product_example.menu.menu.Menu;
import ar.uba.fi.ingsoft1.product_example.menu.menu.MenuRepository;
import ar.uba.fi.ingsoft1.product_example.promotions.PromotionCondition;
import ar.uba.fi.ingsoft1.product_example.promotions.dtos.CartDTO;
import ar.uba.fi.ingsoft1.product_example.promotions.dtos.MenuCartDTO;
import ar.uba.fi.ingsoft1.product_example.promotions.enums.Operator;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.conditionExceptions.NotAmountException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryCountConditionEvaluatorTest {

    @Mock
    private MenuRepository menuRepository;

    @Test
    void evaluate_doesNotThrow_forValidConditionAndCart() {
        CategoryCountConditionEvaluator evaluator = new CategoryCountConditionEvaluator(menuRepository);

        PromotionCondition condition = PromotionCondition.builder()
                .condition_value("Pasta")
                .amount(2)
                .operator(Operator.GREATER_OR_EQUAL)
                .build();

        Menu menu = new Menu();
        menu.setId(1L);
        menu.setCategory("Pasta");

        when(menuRepository.findById(1L)).thenReturn(Optional.of(menu));

        MenuCartDTO cartItem = MenuCartDTO.builder()
                .productId(1L)
                .quantity(2)
                .unitPrice(100.0)
                .build();

        CartDTO cart = CartDTO.builder()
                .totalAmount(200.0)
                .products(List.of(cartItem))
                .build();

        assertDoesNotThrow(() -> evaluator.evaluate(condition, cart, null));
    }

    @Test
    void verifyColumns_returnsTrue_forValidCondition() {
        CategoryCountConditionEvaluator evaluator = new CategoryCountConditionEvaluator(menuRepository);

        PromotionCondition condition = PromotionCondition.builder()
                .condition_value("Pasta")
                .amount(1)
                .build();

        assertThat(evaluator.verifyColumns(condition)).isTrue();
    }

    @Test
    void verifyColumns_throwsNotAmountException_whenAmountInvalid() {
        CategoryCountConditionEvaluator evaluator = new CategoryCountConditionEvaluator(menuRepository);

        PromotionCondition condition = PromotionCondition.builder()
                .condition_value("Pasta")
                .amount(0)
                .build();

        assertThrows(NotAmountException.class,
                () -> evaluator.verifyColumns(condition));
    }
}
