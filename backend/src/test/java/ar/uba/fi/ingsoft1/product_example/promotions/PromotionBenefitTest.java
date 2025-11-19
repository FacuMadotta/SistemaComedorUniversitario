package ar.uba.fi.ingsoft1.product_example.promotions;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import ar.uba.fi.ingsoft1.product_example.menu.menu.Menu;
import ar.uba.fi.ingsoft1.product_example.promotions.enums.BenefitType;

class PromotionBenefitTest {

    @Test
    void testBuilderAndFields() {

        Promotion promo = Promotion.builder()
                .name("2x1")
                .description("Promo 2x1")
                .start_date(java.time.LocalDate.now())
                .end_date(java.time.LocalDate.now().plusDays(10))
                .active(true)
                .build();

        Menu menu = new Menu();
        menu.setId(5L);
        menu.setName("Hamburguesa");

        PromotionBenefit benefit = PromotionBenefit.builder()
                .promotion(promo)
                .benefit_type(BenefitType.PERCENTAGE_DISCOUNT)
                .value(50.0)
                .target_product(menu)
                .build();

        assertEquals(promo, benefit.getPromotion());
        assertEquals(BenefitType.PERCENTAGE_DISCOUNT, benefit.getBenefit_type());
        assertEquals(50.0, benefit.getValue());
        assertEquals(menu, benefit.getTarget_product());
    }
}
