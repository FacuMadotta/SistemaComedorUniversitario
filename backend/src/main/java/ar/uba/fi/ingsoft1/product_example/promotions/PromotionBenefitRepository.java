package ar.uba.fi.ingsoft1.product_example.promotions;

import org.springframework.data.jpa.repository.JpaRepository;

interface PromotionBenefitRepository extends JpaRepository<PromotionBenefit, Long> {

	PromotionBenefit findByPromotionId(Long promotionId);

}
