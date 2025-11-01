package ar.uba.fi.ingsoft1.product_example.promotions;

import ar.uba.fi.ingsoft1.product_example.menu.Menu;
import ar.uba.fi.ingsoft1.product_example.menu.MenuRepository;
import ar.uba.fi.ingsoft1.product_example.promotions.enums.BenefitType;

import org.springframework.stereotype.Service;

import ar.uba.fi.ingsoft1.product_example.common.exception.*;

@Service
public class PromotionBenefitService {

    private final PromotionBenefitRepository promotionBenefitRepository;
    private final MenuRepository productRepository;

    public PromotionBenefitService(PromotionBenefitRepository promotionBenefitRepository, MenuRepository productRepository) {
        this.promotionBenefitRepository = promotionBenefitRepository;
        this.productRepository = productRepository;
    }
    
    public void saveBenefitForPromotion(PromotionBenefitCreateDTO benefits, Promotion promotion) {

        BenefitType benefitType = BenefitType.fromValue(benefits.getBenefit_type());
        Menu targetProduct = null;
        if (benefits.getTarget_product_id() != null) {
            targetProduct = productRepository.findById(benefits.getTarget_product_id())
                        .orElseThrow(() -> new MenuNotFoundException(benefits.getTarget_product_id()));
        }

        PromotionBenefit benefit = PromotionBenefit.builder().
            promotion(promotion).
            benefit_type(benefitType).
            value(benefits.getValue()).
            target_product(targetProduct).
            quantity(benefits.getQuantity()).
            build();

        promotionBenefitRepository.save(benefit);
    }

    public Double calculateDiscountForPromotion(Promotion promotion, CartDTO cart) {
        Double totalDiscount = 0.0;

        PromotionBenefit b = promotionBenefitRepository.findByPromotionId(promotion.getId());
        if (b == null) return totalDiscount;

        Double cartTotal = cart.getTotalAmount();

        switch (b.getBenefit_type()) {
            case PERCENTAGE_DISCOUNT -> {
                totalDiscount = handlePercentageDiscount(b, cart);
            }
            case FIXED_AMOUNT_DISCOUNT -> {
                totalDiscount = handleFixedAmountDiscount(b, cart);
            }
            case BUY_X_GET_Y_FREE -> {
                totalDiscount = handleBuyXGetYFree(b, cart);
            }
            case GET_MORE_PAY_LESS -> {
                totalDiscount = handleGetMorePayLess(b, cart);
            }
        }
        if (totalDiscount > cartTotal) totalDiscount = cartTotal;
        return totalDiscount;
    }


    private Double handleGetMorePayLess(PromotionBenefit b, CartDTO cart) {
        Double totalDiscount = 0.0;
        Long targetId = b.getTarget_product().getId();
        int unitsToDiscount = b.getQuantity() - b.getValue().intValue();
        for (MenuCartDTO prod : cart.getProducts()){
            if (prod.getProductId().equals(targetId)){
                //Cantidad de veces que se aplica el descuento (3x2 con 6 unidades, sera 2)
                int unitsToDiscountStacked = (prod.getQuantity() / b.getQuantity()) * unitsToDiscount; 
                totalDiscount += prod.getUnitPrice() * unitsToDiscountStacked;
            }
        }
        return totalDiscount;
    }

    private Double handleBuyXGetYFree(PromotionBenefit b, CartDTO cart) {
        Double totalDiscount = 0.0;
        Long targetId = b.getTarget_product().getId();
        for (MenuCartDTO prod : cart.getProducts()){
            if (prod.getProductId().equals(targetId)){
                totalDiscount = prod.getUnitPrice() * Math.min(prod.getQuantity(), b.getValue());
                break;
            }
        }
        return totalDiscount;
    }

    private Double handleFixedAmountDiscount(PromotionBenefit b, CartDTO cart) {
        return b.getValue();
    }

    private Double handlePercentageDiscount(PromotionBenefit b, CartDTO cart) {
        Double cartTotal = cart.getTotalAmount();
        Double percent = b.getValue();
        Double discount = cartTotal * percent / 100;
        return discount;
    }
}
