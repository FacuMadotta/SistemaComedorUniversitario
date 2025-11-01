package ar.uba.fi.ingsoft1.product_example.promotions;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

interface PromotionConditionRepository extends JpaRepository<PromotionCondition, Long> {

    List<PromotionCondition> findByPromotionId(Long promotionId);
}
