package ar.uba.fi.ingsoft1.product_example.promotions.evaluators;

import ar.uba.fi.ingsoft1.product_example.menu.menu.Menu;
import ar.uba.fi.ingsoft1.product_example.menu.menu.MenuRepository;
import ar.uba.fi.ingsoft1.product_example.promotions.PromotionBenefit;
import ar.uba.fi.ingsoft1.product_example.promotions.dtos.CartDTO;
import ar.uba.fi.ingsoft1.product_example.promotions.dtos.MenuCartDTO;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.benefitExceptions.NotTargetProductException;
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
class ProductDiscountEvaluatorTest {

    @Mock
    private MenuRepository menuRepository;

    @Test
    void calculate_returnsZeroWhenTargetNotInCart() {
        ProductDiscountEvaluator evaluator = new ProductDiscountEvaluator(menuRepository);

        Menu target = new Menu();
        target.setId(999L);

        PromotionBenefit benefit = PromotionBenefit.builder()
                .target_product(target)
                .value(10.0)
                .build();

        MenuCartDTO item = MenuCartDTO.builder()
                .productId(1L)
                .quantity(2)
                .unitPrice(100.0)
                .build();

        CartDTO cart = CartDTO.builder()
                .totalAmount(200.0)
                .products(List.of(item))
                .build();

        Double discount = evaluator.calculate(benefit, cart);

        assertThat(discount).isEqualTo(0.0);
    }

    @Test
    void verifyColumns_throwsNotTargetProductException_whenTargetIsNull() {
        ProductDiscountEvaluator evaluator = new ProductDiscountEvaluator(menuRepository);

        PromotionBenefit benefit = PromotionBenefit.builder()
                .value(10.0)
                .build();

        assertThrows(NotTargetProductException.class,
                () -> evaluator.verifyColumns(benefit));
    }

    @Test
    void verifyColumns_returnsTrue_forValidBenefit() {
        ProductDiscountEvaluator evaluator = new ProductDiscountEvaluator(menuRepository);

        Menu target = new Menu();
        target.setId(1L);

        when(menuRepository.findById(1L)).thenReturn(Optional.of(target));

        PromotionBenefit benefit = PromotionBenefit.builder()
                .target_product(target)
                .value(10.0)
                .build();

        assertDoesNotThrow(() -> {
            boolean result = evaluator.verifyColumns(benefit);
            assertThat(result).isTrue();
        });
    }
}
