package ar.uba.fi.ingsoft1.product_example.promotions.evaluators;

import ar.uba.fi.ingsoft1.product_example.menu.MenuRepository;
import ar.uba.fi.ingsoft1.product_example.promotions.BenefitEvaluator;
import ar.uba.fi.ingsoft1.product_example.promotions.PromotionBenefit;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.benefitExceptions.NotFreeQuantityException;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.benefitExceptions.NotTargetProductException;
import ar.uba.fi.ingsoft1.product_example.promotions.CartDTO;
import ar.uba.fi.ingsoft1.product_example.promotions.MenuCartDTO;

public class BuyXGetYFreeEvaluator implements BenefitEvaluator {

    private final MenuRepository menuRepository;
    public BuyXGetYFreeEvaluator(MenuRepository menuRepository) {
        this.menuRepository = menuRepository;
    }

    @Override
    public Double calculate(PromotionBenefit b, CartDTO cart) {
        Double totalDiscount = 0.0;
        if (b.getTarget_product() == null) return 0.0;
        Long targetId = b.getTarget_product().getId();
        for (MenuCartDTO prod : cart.getProducts()){
            if (prod.getProductId().equals(targetId)){
                totalDiscount = prod.getUnitPrice() * Math.min(prod.getQuantity(), b.getValue());
                break;
            }
        }
        return totalDiscount;
    }

    @Override
    public boolean verifyColumns(PromotionBenefit b) {
        if (b.getTarget_product() == null) {
            throw new NotTargetProductException("Target product must be provided for benefit");
        }
        if (menuRepository.findById(b.getTarget_product().getId()).isEmpty()) {
            throw new NotTargetProductException("Target product does not exist in the menu");
        }
        if (b.getValue() == null || b.getValue() <= 0) {
            throw new NotFreeQuantityException("Free quantity must be provided and positive for benefit");
        }
        return true;
    }
}
