package ar.uba.fi.ingsoft1.product_example.promotions.evaluators;

import ar.uba.fi.ingsoft1.product_example.menu.menu.Menu;
import ar.uba.fi.ingsoft1.product_example.menu.menu.MenuRepository;
import ar.uba.fi.ingsoft1.product_example.promotions.PromotionBenefit;
import ar.uba.fi.ingsoft1.product_example.promotions.dtos.CartDTO;
import ar.uba.fi.ingsoft1.product_example.promotions.dtos.MenuCartDTO;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.benefitExceptions.NotFreeQuantityException;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.benefitExceptions.NotTargetCategoryException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FreeCategoryItemEvaluatorTest {

    @Mock
    private MenuRepository menuRepository;

    @Test
    void calculate_returnsDiscount_forSingleFreeItem() {
        FreeCategoryItemEvaluator evaluator = new FreeCategoryItemEvaluator(menuRepository);

        MenuCartDTO item1 = MenuCartDTO.builder().productId(1L).quantity(1).unitPrice(100.0).build();
        MenuCartDTO item2 = MenuCartDTO.builder().productId(2L).quantity(1).unitPrice(120.0).build();

        CartDTO cart = CartDTO.builder().totalAmount(220.0).products(List.of(item1, item2)).build();

        when(menuRepository.findById(1L)).thenReturn(Optional.of(Menu.builder().id(1L).category("Pasta").build()));
        when(menuRepository.findById(2L)).thenReturn(Optional.of(Menu.builder().id(2L).category("Pasta").build()));

        PromotionBenefit benefit = PromotionBenefit.builder().target_category("Pasta").value(1.0).build();

        Double discount = evaluator.calculate(benefit, cart);
        assertEquals(100.0, discount);
    }

    @Test
    void calculate_returnsDiscount_forMultipleFreeItems_prefersCheapest() {
        FreeCategoryItemEvaluator evaluator = new FreeCategoryItemEvaluator(menuRepository);

        MenuCartDTO item1 = MenuCartDTO.builder().productId(1L).quantity(2).unitPrice(90.0).build();
        MenuCartDTO item2 = MenuCartDTO.builder().productId(2L).quantity(1).unitPrice(120.0).build();

        CartDTO cart = CartDTO.builder().totalAmount(300.0).products(List.of(item1, item2)).build();

        when(menuRepository.findById(1L)).thenReturn(Optional.of(Menu.builder().id(1L).category("Ensaladas").build()));
        when(menuRepository.findById(2L)).thenReturn(Optional.of(Menu.builder().id(2L).category("Ensaladas").build()));

        PromotionBenefit benefit = PromotionBenefit.builder().target_category("Ensaladas").value(2.0).build();

        Double discount = evaluator.calculate(benefit, cart);
        assertEquals(180.0, discount);
    }

    @Test
    void calculate_returnsZero_whenTargetCategoryMissing() {
        FreeCategoryItemEvaluator evaluator = new FreeCategoryItemEvaluator(menuRepository);

        MenuCartDTO item1 = MenuCartDTO.builder().productId(1L).quantity(1).unitPrice(100.0).build();
        CartDTO cart = CartDTO.builder().totalAmount(100.0).products(List.of(item1)).build();

        PromotionBenefit benefit = PromotionBenefit.builder().target_category(null).value(1.0).build();

        Double discount = evaluator.calculate(benefit, cart);
        assertEquals(0.0, discount);
    }

    @Test
    void verifyColumns_throws_whenTargetCategoryEmpty() {
        FreeCategoryItemEvaluator evaluator = new FreeCategoryItemEvaluator(menuRepository);
        PromotionBenefit benefit = PromotionBenefit.builder().target_category("").value(1.0).build();

        assertThrows(NotTargetCategoryException.class, () -> evaluator.verifyColumns(benefit));
    }

    @Test
    void verifyColumns_throws_whenValueInvalid() {
        FreeCategoryItemEvaluator evaluator = new FreeCategoryItemEvaluator(menuRepository);
        PromotionBenefit benefit = PromotionBenefit.builder().target_category("Pasta").value(0.0).build();

        assertThrows(NotFreeQuantityException.class, () -> evaluator.verifyColumns(benefit));
    }
}
