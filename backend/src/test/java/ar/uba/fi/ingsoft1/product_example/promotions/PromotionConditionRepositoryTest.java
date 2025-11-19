package ar.uba.fi.ingsoft1.product_example.promotions;

import ar.uba.fi.ingsoft1.product_example.promotions.enums.ConditionTypes;
import ar.uba.fi.ingsoft1.product_example.promotions.enums.Operator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class PromotionConditionRepositoryTest {

    @Autowired
    private PromotionRepository promotionRepository;

    @Autowired
    private PromotionConditionRepository promotionConditionRepository;

    @Test
    void findByPromotionId_returnsConditionsForPromotion() {
        Promotion promo = Promotion.builder()
                .name("Promo Cond")
                .description("Desc")
                .start_date(LocalDate.now())
                .end_date(LocalDate.now().plusDays(5))
                .active(true)
                .build();
        promo = promotionRepository.save(promo);

        PromotionCondition c1 = PromotionCondition.builder()
                .promotion(promo)
                .condition_type(ConditionTypes.MINIMUM_QUANTITY)
                .condition_value("10")
                .operator(Operator.GREATER_OR_EQUAL)
                .amount(1)
                .build();

        promotionConditionRepository.save(c1);

        List<PromotionCondition> found = promotionConditionRepository.findByPromotionId(promo.getId());

        assertThat(found)
                .hasSize(1)
                .first()
                .extracting(PromotionCondition::getCondition_value)
                .isEqualTo("10");
    }
}
