package ar.uba.fi.ingsoft1.product_example.promotions;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ar.uba.fi.ingsoft1.product_example.menu.Menu;
import ar.uba.fi.ingsoft1.product_example.menu.MenuRepository;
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
        PromotionBenefit b = PromotionBenefit.builder().id(10L).promotion(promo).benefit_type(BenefitType.PERCENTAGE_DISCOUNT).value(10.0).quantity(0).build();
        when(benefitRepository.findByPromotionId(1L)).thenReturn(b);

        CartDTO cart = CartDTO.builder().totalAmount(200.0).products(List.of()).build();

        Double discount = benefitService.calculateDiscountForPromotion(promo, cart);
        assertEquals(20.0, discount);
    }

    @Test
    void fixedAmountDiscount_isCappedToCartTotal() {
        Promotion promo = Promotion.builder().id(2L).name("P2").description("d").start_date(java.time.LocalDate.now()).end_date(java.time.LocalDate.now()).active(true).build();
        PromotionBenefit b = PromotionBenefit.builder().id(11L).promotion(promo).benefit_type(BenefitType.FIXED_AMOUNT_DISCOUNT).value(500.0).quantity(0).build();
        when(benefitRepository.findByPromotionId(2L)).thenReturn(b);

        CartDTO cart = CartDTO.builder().totalAmount(100.0).products(List.of()).build();

        Double discount = benefitService.calculateDiscountForPromotion(promo, cart);
        assertEquals(100.0, discount);
    }

    @Test
    void buyXGetYFree_appliesUnitPricePerMatchingProductLine() {
        Promotion promo = Promotion.builder().id(3L).name("P3").description("d").start_date(java.time.LocalDate.now()).end_date(java.time.LocalDate.now()).active(true).build();
        Menu menu = Menu.builder().id(42L).name("Prod").price(100L).disponibility(true).build();
        PromotionBenefit b = PromotionBenefit.builder().id(12L).promotion(promo).benefit_type(BenefitType.BUY_X_GET_Y_FREE).target_product(menu).quantity(0).value(1.0).build();
        when(benefitRepository.findByPromotionId(3L)).thenReturn(b);

        MenuCartDTO line = MenuCartDTO.builder().productId(42L).quantity(3).unitPrice(50.0).build();
        CartDTO cart = CartDTO.builder().totalAmount(150.0).products(List.of(line)).build();

        Double discount = benefitService.calculateDiscountForPromotion(promo, cart);
        // current implementation adds unitPrice once per matching product line
        assertEquals(50.0, discount);
    }

    @Test
    void getMorePayLess_computesDiscountFromQuantityDifference() {
        Promotion promo = Promotion.builder().id(4L).name("P4").description("d").start_date(java.time.LocalDate.now()).end_date(java.time.LocalDate.now()).active(true).build();
        Menu menu = Menu.builder().id(99L).name("M").price(100L).disponibility(true).build();
        // quantity=5, value=3 means unitsToDiscount = 5 - 3 = 2 per line
        PromotionBenefit b = PromotionBenefit.builder().id(13L).promotion(promo).benefit_type(BenefitType.GET_MORE_PAY_LESS).target_product(menu).quantity(5).value(3.0).build();
        when(benefitRepository.findByPromotionId(4L)).thenReturn(b);

        MenuCartDTO line = MenuCartDTO.builder().productId(99L).quantity(7).unitPrice(100.0).build();
        CartDTO cart = CartDTO.builder().totalAmount(700.0).products(List.of(line)).build();

        Double discount = benefitService.calculateDiscountForPromotion(promo, cart);
        // unitsToDiscount = 5 - 3 = 2 -> discount = unitPrice * 2
        assertEquals(200.0, discount);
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
        PromotionBenefit b = PromotionBenefit.builder().id(14L).promotion(promo).benefit_type(BenefitType.FIXED_AMOUNT_DISCOUNT).value(400.0).quantity(0).build();
        when(benefitRepository.findByPromotionId(6L)).thenReturn(b);

        CartDTO cart = CartDTO.builder().totalAmount(350.0).products(List.of()).build();

        Double discount = benefitService.calculateDiscountForPromotion(promo, cart);
        assertEquals(350.0, discount);
    }

    @Test
    void CalculateDiscount_GetMorePayLess_StacksDiscounts_WhenDuplicatedAmount() {
        Promotion promo = Promotion.builder().id(7L).name("P7").description("d").start_date(java.time.LocalDate.now()).end_date(java.time.LocalDate.now()).active(true).build();
        Menu menu = Menu.builder().id(100L).name("Prod100").price(50L).disponibility(true).build();
        // quantity=4, value=2 means unitsToDiscount = 4 - 2 = 2 per line
        PromotionBenefit b = PromotionBenefit.builder().id(15L).promotion(promo).benefit_type(BenefitType.GET_MORE_PAY_LESS).target_product(menu).quantity(4).value(2.0).build();
        when(benefitRepository.findByPromotionId(7L)).thenReturn(b);

        MenuCartDTO line = MenuCartDTO.builder().productId(100L).quantity(9).unitPrice(50.0).build();
        CartDTO cart = CartDTO.builder().totalAmount(450.0).products(List.of(line)).build();

        Double discount = benefitService.calculateDiscountForPromotion(promo, cart);
        // unitsToDiscount = 4 - 2 = 2, stacked twice in 9 units -> discount = unitPrice * 4
        assertEquals(200.0, discount);
    }
}
