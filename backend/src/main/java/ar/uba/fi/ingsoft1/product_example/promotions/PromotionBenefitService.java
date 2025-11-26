package ar.uba.fi.ingsoft1.product_example.promotions;

import ar.uba.fi.ingsoft1.product_example.menu.menu.Menu;
import ar.uba.fi.ingsoft1.product_example.menu.menu.MenuRepository;
import ar.uba.fi.ingsoft1.product_example.promotions.dtos.CartDTO;
import ar.uba.fi.ingsoft1.product_example.promotions.dtos.PromotionBenefitCreateDTO;
import ar.uba.fi.ingsoft1.product_example.promotions.enums.BenefitType;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.BenefitEvaluator;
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

        PromotionBenefit benefit = createBenefitEntity(benefits, promotion);

        BenefitEvaluator evaluator = BenefitEvaluatorFactory.getEvaluator(benefit.getBenefit_type(), productRepository);
        evaluator.verifyColumns(benefit);

        promotionBenefitRepository.save(benefit);
    }

    public void replaceBenefitForPromotion(PromotionBenefitCreateDTO benefits, Promotion promotion) {

        PromotionBenefit existing = promotionBenefitRepository.findByPromotionId(promotion.getId());

        PromotionBenefit new_benefit = createBenefitEntity(benefits, promotion);

        BenefitEvaluator evaluator = BenefitEvaluatorFactory.getEvaluator(new_benefit.getBenefit_type(), productRepository);
        evaluator.verifyColumns(new_benefit);

        existing.setBenefit_type(new_benefit.getBenefit_type());
        existing.setValue(new_benefit.getValue());
        existing.setTarget_product(new_benefit.getTarget_product());
        existing.setTarget_category(new_benefit.getTarget_category());
        promotionBenefitRepository.save(existing);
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

    public java.util.List<Long> getProductIdsFromBenefit(Promotion promotion) {
        java.util.List<Long> ids = new java.util.ArrayList<>();
        PromotionBenefit b = promotionBenefitRepository.findByPromotionId(promotion.getId());
        if (b != null && b.getTarget_product() != null) {
            ids.add(b.getTarget_product().getId());
        }
        return ids;
    }

    private PromotionBenefit createBenefitEntity(PromotionBenefitCreateDTO benefitDTO, Promotion promotion) {
        BenefitType benefitType = BenefitType.fromValue(benefitDTO.getBenefit_type());
        Menu targetProduct = null;
        if (benefitDTO.getTarget_product_id() != null) {
            targetProduct = productRepository.findById(benefitDTO.getTarget_product_id())
                        .orElseThrow(() -> new MenuNotFoundException(benefitDTO.getTarget_product_id()));
        }

        return PromotionBenefit.builder()
                .promotion(promotion)
                .benefit_type(benefitType)
                .value(benefitDTO.getValue())
                .target_product(targetProduct)
                .target_category(benefitDTO.getTarget_category())
                .build();
    }

    public PromotionBenefit getBenefitByPromotionId(Long promotionId) {
        return promotionBenefitRepository.findByPromotionId(promotionId);
    }

}
