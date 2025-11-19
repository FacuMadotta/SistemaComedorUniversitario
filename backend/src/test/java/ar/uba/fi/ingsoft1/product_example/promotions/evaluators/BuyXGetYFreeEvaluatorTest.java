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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BuyXGetYFreeEvaluatorTest {

    @Mock
    private MenuRepository menuRepository;

    @Test
    void calculate_aplicaDescuentoPorCantidadGratisHastaElMaximo() {
        BuyXGetYFreeEvaluator evaluator = new BuyXGetYFreeEvaluator(menuRepository);

        Menu target = new Menu();
        target.setId(1L);

        PromotionBenefit benefit = PromotionBenefit.builder()
                .target_product(target)
                .value(2.0) 
                .build();

        MenuCartDTO item = MenuCartDTO.builder()
                .productId(1L)
                .quantity(3)       
                .unitPrice(100.0)  
                .build();

        CartDTO cart = CartDTO.builder()
                .totalAmount(300.0)
                .products(List.of(item))
                .build();

        // when
        Double discount = evaluator.calculate(benefit, cart);

        // then: min(3, 2) * 100 = 200
        assertThat(discount).isEqualTo(200.0);
    }

    @Test
    void verifyColumns_okSiProductoExisteYCantidadGratisEsPositiva() {
        BuyXGetYFreeEvaluator evaluator = new BuyXGetYFreeEvaluator(menuRepository);

        Menu target = new Menu();
        target.setId(1L);

        when(menuRepository.findById(1L)).thenReturn(Optional.of(target));

        PromotionBenefit benefit = PromotionBenefit.builder()
                .target_product(target)
                .value(1.0)
                .build();

        boolean result = evaluator.verifyColumns(benefit);

        assertThat(result).isTrue();
    }

    @Test
    void verifyColumns_tiraExcepcionSiNoHayProductoObjetivo() {
        BuyXGetYFreeEvaluator evaluator = new BuyXGetYFreeEvaluator(menuRepository);

        PromotionBenefit benefit = PromotionBenefit.builder()
                .value(1.0)
                .build();

        assertThrows(NotTargetProductException.class,
                () -> evaluator.verifyColumns(benefit));
    }
}
