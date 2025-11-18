package ar.uba.fi.ingsoft1.product_example.promotions.evaluators;

import ar.uba.fi.ingsoft1.product_example.menu.menu.MenuRepository;
import ar.uba.fi.ingsoft1.product_example.promotions.BenefitEvaluator;
import ar.uba.fi.ingsoft1.product_example.promotions.PromotionBenefit;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.benefitExceptions.NotProductPercentageException;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.benefitExceptions.NotTargetProductException;
import ar.uba.fi.ingsoft1.product_example.promotions.dtos.CartDTO;
import ar.uba.fi.ingsoft1.product_example.promotions.dtos.MenuCartDTO;

public class ProductDiscountEvaluator implements BenefitEvaluator {

    private final MenuRepository menuRepository;

    public ProductDiscountEvaluator(MenuRepository menuRepository) {
        this.menuRepository = menuRepository;
    }

    @Override
    public Double calculate(PromotionBenefit b, CartDTO cart) {
        Double totalDiscount = 0.0;
        if (b.getTarget_product() == null || b.getValue() == null) return 0.0;
        Long targetId = b.getTarget_product().getId();
        for (MenuCartDTO prod : cart.getProducts()){
            if (prod.getProductId().equals(targetId)){
                totalDiscount = prod.getUnitPrice() * b.getValue() / 100;
                break;
            }
        }
        return totalDiscount;
    }

    @Override
    public boolean verifyColumns(PromotionBenefit b) {
        if (b.getTarget_product() == null) {
            throw new NotTargetProductException("El producto objetivo para el beneficio debe ser proporcionado");
        }
        if (menuRepository.findById(b.getTarget_product().getId()).isEmpty()) {
            throw new NotTargetProductException("El producto objetivo no existe en el menú");
        }
        if (b.getValue() == null || b.getValue() <= 0) {
            throw new NotProductPercentageException("El valor para el beneficio de descuento de producto debe ser proporcionado y positivo");
        }
        return true;
    }
}
