package ar.uba.fi.ingsoft1.product_example.promotions;

import ar.uba.fi.ingsoft1.product_example.menu.Menu;
import ar.uba.fi.ingsoft1.product_example.menu.MenuRepository;
import ar.uba.fi.ingsoft1.product_example.promotions.enums.BenefitType;
import ar.uba.fi.ingsoft1.product_example.promotions.BenefitEvaluator;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.BenefitEvaluatorFactory;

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
            build();

        BenefitEvaluator evaluator = BenefitEvaluatorFactory.getEvaluator(benefitType, productRepository);
        evaluator.verifyColumns(benefit);

        promotionBenefitRepository.save(benefit);
    }

    public void replaceBenefitForPromotion(PromotionBenefitCreateDTO benefits, Promotion promotion) {
        PromotionBenefit existing = promotionBenefitRepository.findByPromotionId(promotion.getId());
        if (existing != null) {
            promotionBenefitRepository.delete(existing);
        }

        if (benefits != null) {
            saveBenefitForPromotion(benefits, promotion);
        }
    }

    public Double calculateDiscountForPromotion(Promotion promotion, CartDTO cart) {
        Double totalDiscount = 0.0;

        PromotionBenefit b = promotionBenefitRepository.findByPromotionId(promotion.getId());
        if (b == null) return totalDiscount;

        Double cartTotal = cart.getTotalAmount();

        BenefitEvaluator evaluator = BenefitEvaluatorFactory.getEvaluator(b.getBenefit_type(), productRepository);
        totalDiscount = evaluator.calculate(b, cart);
        if (totalDiscount > cartTotal) totalDiscount = cartTotal;
        return totalDiscount;
    }

}
