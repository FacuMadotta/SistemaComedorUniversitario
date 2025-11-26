package ar.uba.fi.ingsoft1.product_example.promotions;

import ar.uba.fi.ingsoft1.product_example.promotions.dtos.ApplyPromotionResponseDTO;
import ar.uba.fi.ingsoft1.product_example.promotions.dtos.CartDTO;
import ar.uba.fi.ingsoft1.product_example.promotions.dtos.PromotionCreateDTO;
import ar.uba.fi.ingsoft1.product_example.promotions.dtos.PromotionUpdateDTO;
import ar.uba.fi.ingsoft1.product_example.promotions.exceptions.PromotionAlreadyExists;
import org.springframework.stereotype.Service;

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

	public PromotionCreateDTO getPromotionById(Long id) {
		Promotion promocion = promotionRepository.findById(id)
				.orElseThrow(() -> new PromotionNotFoundException(id));

		List<PromotionCondition> conditions = conditionService.getConditionsByPromotionId(id);
		PromotionBenefit benefit = benefitService.getBenefitByPromotionId(id);

		return PromotionCreateDTO.fromEntity(promocion, conditions, benefit);
	}

    @Transactional(rollbackOn = Exception.class)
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

	@Transactional(rollbackOn = Exception.class)
	public Promotion updatePromotion(Long id, PromotionUpdateDTO dto) {
		Promotion promotion = promotionRepository.findById(id)
		.orElseThrow(() -> new PromotionNotFoundException(id));

		if (dto.getName() != null) {
			if (!dto.getName().equals(promotion.getName())) {
				if (promotionRepository.findByName(dto.getName()).isEmpty()) {
					promotion.setName(dto.getName());
				} else {
					throw new PromotionAlreadyExists(dto.getName());
				}
			}
		}
		if (dto.getDescription() != null) promotion.setDescription(dto.getDescription());
		if (dto.getStart_date() != null) promotion.setStart_date(dto.getStart_date());
		if (dto.getEnd_date() != null) promotion.setEnd_date(dto.getEnd_date());
		if (dto.getActive() != null) promotion.setActive(dto.getActive());

		promotion = promotionRepository.save(promotion);

		if (dto.getConditions() != null) {
			conditionService.replaceConditionsForPromotion(dto.getConditions(), promotion);
		}

		if (dto.getBenefits() != null) {
			benefitService.replaceBenefitForPromotion(dto.getBenefits(), promotion);
		}

		return promotion;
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

	public ApplyPromotionResponseDTO applyPromotion(CartDTO cartDTO, String userEmail) {

		List<Promotion> activePromotions = getActivePromotions();
		Double maxDiscount = 0.0;
		Promotion bestPromotion = null;

		for (Promotion promo : activePromotions) {
			boolean allConditionsMet = conditionService.evaluateConditionsForPromotion(promo, cartDTO, userEmail);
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

	public java.util.List<Long> getProductIdsInActivePromotions() {
		java.util.Set<Long> ids = new java.util.HashSet<>();
		java.util.List<Promotion> active = getActivePromotions();
		for (Promotion p : active) {
			java.util.List<Long> benefitIds = benefitService.getProductIdsFromBenefit(p);
			ids.addAll(benefitIds);
		
			java.util.List<Long> condIds = conditionService.getProductIdsReferencedByConditions(p);
			ids.addAll(condIds);
		}
		return new java.util.ArrayList<>(ids);
	}
}
