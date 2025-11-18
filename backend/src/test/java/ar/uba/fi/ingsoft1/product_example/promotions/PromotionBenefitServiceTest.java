package ar.uba.fi.ingsoft1.product_example.promotions;

import ar.uba.fi.ingsoft1.product_example.promotions.dtos.CartDTO;
import ar.uba.fi.ingsoft1.product_example.promotions.dtos.MenuCartDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ar.uba.fi.ingsoft1.product_example.menu.menu.Menu;
import ar.uba.fi.ingsoft1.product_example.menu.menu.MenuRepository;
import ar.uba.fi.ingsoft1.product_example.promotions.enums.BenefitType;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PromotionBenefitServiceTest {

    private PromotionBenefitRepository benefitRepository;
    private MenuRepository menuRepository;
    private PromotionBenefitService benefitService;

    @BeforeEach
    void setUp() {
        benefitRepository = mock(PromotionBenefitRepository.class);
        menuRepository = mock(MenuRepository.class);
        benefitService = new PromotionBenefitService(benefitRepository, menuRepository);
    }

    @Test
    void percentageDiscount_isAppliedCorrectly() {
        Promotion promo = Promotion.builder().id(1L).name("P").description("d").start_date(java.time.LocalDate.now()).end_date(java.time.LocalDate.now()).active(true).build();
        PromotionBenefit b = PromotionBenefit.builder().id(10L).promotion(promo).benefit_type(BenefitType.PERCENTAGE_DISCOUNT).value(10.0).build();
        when(benefitRepository.findByPromotionId(1L)).thenReturn(b);

        CartDTO cart = CartDTO.builder().totalAmount(200.0).products(List.of()).build();

        Double discount = benefitService.calculateDiscountForPromotion(promo, cart);
        assertEquals(20.0, discount);
    }

    @Test
    void fixedAmountDiscount_isCappedToCartTotal() {
        Promotion promo = Promotion.builder().id(2L).name("P2").description("d").start_date(java.time.LocalDate.now()).end_date(java.time.LocalDate.now()).active(true).build();
        PromotionBenefit b = PromotionBenefit.builder().id(11L).promotion(promo).benefit_type(BenefitType.FIXED_AMOUNT_DISCOUNT).value(500.0).build();
        when(benefitRepository.findByPromotionId(2L)).thenReturn(b);

        CartDTO cart = CartDTO.builder().totalAmount(100.0).products(List.of()).build();

        Double discount = benefitService.calculateDiscountForPromotion(promo, cart);
        assertEquals(100.0, discount);
    }

    @Test
    void buyXGetYFree_appliesUnitPricePerMatchingProductLine() {
        Promotion promo = Promotion.builder().id(3L).name("P3").description("d").start_date(java.time.LocalDate.now()).end_date(java.time.LocalDate.now()).active(true).build();
        Menu menu = Menu.builder().id(42L).name("Prod").price(100L).disponibility(true).build();
        PromotionBenefit b = PromotionBenefit.builder().id(12L).promotion(promo).benefit_type(BenefitType.BUY_X_GET_Y_FREE).target_product(menu).value(1.0).build();
        when(benefitRepository.findByPromotionId(3L)).thenReturn(b);

        MenuCartDTO line = MenuCartDTO.builder().productId(42L).quantity(3).unitPrice(50.0).build();
        CartDTO cart = CartDTO.builder().totalAmount(150.0).products(List.of(line)).build();

        Double discount = benefitService.calculateDiscountForPromotion(promo, cart);
        assertEquals(50.0, discount);
    }

    @Test
    void CalculateDiscount_noBenefitFound_returnsZero() {
        Promotion promo = Promotion.builder().id(5L).name("P5").description("d").start_date(java.time.LocalDate.now()).end_date(java.time.LocalDate.now()).active(true).build();
        when(benefitRepository.findByPromotionId(5L)).thenReturn(null);

        CartDTO cart = CartDTO.builder().totalAmount(300.0).products(List.of()).build();

        Double discount = benefitService.calculateDiscountForPromotion(promo, cart);
        assertEquals(0.0, discount);
    }

    @Test
    void CalculateDiscount_DoesNotExceedCartTotal() {
        Promotion promo = Promotion.builder().id(6L).name("P6").description("d").start_date(java.time.LocalDate.now()).end_date(java.time.LocalDate.now()).active(true).build();
        PromotionBenefit b = PromotionBenefit.builder().id(14L).promotion(promo).benefit_type(BenefitType.FIXED_AMOUNT_DISCOUNT).value(400.0).build();
        when(benefitRepository.findByPromotionId(6L)).thenReturn(b);

        CartDTO cart = CartDTO.builder().totalAmount(350.0).products(List.of()).build();

        Double discount = benefitService.calculateDiscountForPromotion(promo, cart);
        assertEquals(350.0, discount);
    }

}
