package ar.uba.fi.ingsoft1.product_example.promotions;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import ar.uba.fi.ingsoft1.product_example.common.exception.PromotionNotFoundException;
import jakarta.transaction.Transactional;

@Service
public class PromotionService {
	private final PromotionRepository promotionRepository;
    private final PromotionConditionService conditionService;
    private final PromotionBenefitService benefitService;

	public PromotionService(PromotionRepository promotionRepository, PromotionConditionService conditionService, PromotionBenefitService benefitService) {
        this.conditionService = conditionService;
        this.benefitService = benefitService;
		this.promotionRepository = promotionRepository;
	}

	public List<Promotion> getAllPromotions() {
		return promotionRepository.findAll();
	}

    public List<Promotion> getActivePromotions() {
        return promotionRepository.findAll().stream()
            .filter(Promotion::isActive)
            .filter(this::isCurrentlyActive)
            .toList();
    }

	public Promotion getPromotionById(Long id) {
		return promotionRepository.findById(id)
				.orElseThrow(() -> new PromotionNotFoundException(id));
	}

    @Transactional
	public Promotion createPromotion(PromotionCreateDTO dto) {
		Promotion p = Promotion.builder()
				.name(dto.getName())
				.description(dto.getDescription())
				.start_date(dto.getStart_date())
				.end_date(dto.getEnd_date())
				.active(dto.isActive())
				.build();

        p = promotionRepository.save(p);

		if (dto.getConditions() != null) {
			conditionService.saveAllConditionsForPromotion(dto.getConditions(), p);
		}
        benefitService.saveBenefitForPromotion(dto.getBenefits(), p);

		return p;
	}

	public void deletePromotion(Long id) {
		if (!promotionRepository.existsById(id)) {
			throw new PromotionNotFoundException(id);
		}

		promotionRepository.deleteById(id);
	}

    private boolean isCurrentlyActive(Promotion promotion) {
        LocalDate today = LocalDate.now();
        return ( !today.isBefore( promotion.getStart_date() ) ) && ( !today.isAfter( promotion.getEnd_date() ) );
    }

	public ApplyPromotionResponseDTO applyPromotion(CartDTO cartDTO) {

		List<Promotion> activePromotions = getActivePromotions();
		Double maxDiscount = 0.0;
		Promotion bestPromotion = null;

		for (Promotion promo : activePromotions) {
			boolean allConditionsMet = conditionService.evaluateConditionsForPromotion(promo, cartDTO);
			if (allConditionsMet) {
				Double discount = benefitService.calculateDiscountForPromotion(promo, cartDTO);
				if (discount > maxDiscount) {
					maxDiscount = discount;
					bestPromotion = promo;
				}
			}
		}
		return ApplyPromotionResponseDTO.builder()
				.discountAmount(maxDiscount)
				.appliedPromotion(bestPromotion)
				.build();
	}
}
