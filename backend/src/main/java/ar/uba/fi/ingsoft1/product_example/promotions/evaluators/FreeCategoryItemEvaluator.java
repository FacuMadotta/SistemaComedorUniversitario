package ar.uba.fi.ingsoft1.product_example.promotions.evaluators;

import java.util.HashMap;
import java.util.Map;

import ar.uba.fi.ingsoft1.product_example.menu.menu.MenuRepository;
import ar.uba.fi.ingsoft1.product_example.promotions.PromotionBenefit;
import ar.uba.fi.ingsoft1.product_example.promotions.dtos.CartDTO;
import ar.uba.fi.ingsoft1.product_example.promotions.dtos.MenuCartDTO;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.benefitExceptions.NotFreeQuantityException;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.benefitExceptions.NotTargetCategoryException;

public class FreeCategoryItemEvaluator implements BenefitEvaluator {
    
    private final MenuRepository menuRepository;
    
    public FreeCategoryItemEvaluator(MenuRepository menuRepository) {
        this.menuRepository = menuRepository;
    }

    public Double calculate(PromotionBenefit b, CartDTO cart) {
        Double totalDiscount = 0.0;
        Map<Integer, Integer> categoryProducts = new HashMap<>();
        if (b.getTarget_category() == null || b.getValue() == null || b.getTarget_category().isEmpty()) return 0.0;
        String targetCategory = b.getTarget_category().toLowerCase();
        for (MenuCartDTO prod : cart.getProducts()){
            Long id = prod.getProductId();
            String category = menuRepository.findById(id).get().getCategory().toLowerCase();
            if (category.equals(targetCategory)){
                categoryProducts.put(prod.getUnitPrice().intValue(), prod.getQuantity());
            }
        }
        Integer freeItems = b.getValue().intValue();
        for (Integer price : categoryProducts.keySet().stream().sorted().toList()) {
            Integer availableQty = categoryProducts.get(price);
            while (availableQty > 0 && freeItems > 0) {
                totalDiscount += price;
                availableQty--;
                freeItems--;
            }
            if (freeItems == 0) break;
        }
        return totalDiscount;
    }

    public boolean verifyColumns(PromotionBenefit b) {
        if (b.getTarget_category() == null || b.getTarget_category().isEmpty()) {
            throw new NotTargetCategoryException("Debe proporcionarse una categoría objetivo para el beneficio de ítem gratuito");
        }
        if (b.getValue() == null || b.getValue() <= 0) {
            throw new NotFreeQuantityException("La cantidad gratuita para el beneficio debe ser proporcionada y positiva");
        }

        return true;
    }
}
