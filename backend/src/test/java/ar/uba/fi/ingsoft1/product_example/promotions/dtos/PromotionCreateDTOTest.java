package ar.uba.fi.ingsoft1.product_example.promotions.dtos;

import ar.uba.fi.ingsoft1.product_example.promotions.Promotion;
import ar.uba.fi.ingsoft1.product_example.promotions.PromotionBenefit;
import ar.uba.fi.ingsoft1.product_example.promotions.PromotionCondition;
import ar.uba.fi.ingsoft1.product_example.promotions.enums.BenefitType;
import ar.uba.fi.ingsoft1.product_example.promotions.enums.ConditionTypes;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PromotionCreateDTOTest {

    @Test
    void builder_setsFieldsCorrectly() {
        LocalDate start = LocalDate.of(2025, 1, 1);
        LocalDate end = LocalDate.of(2025, 1, 31);

        PromotionCreateDTO dto = PromotionCreateDTO.builder()
                .id(1L)
                .name("Promo Verano")
                .description("Descuento de verano")
                .start_date(start)
                .end_date(end)
                .active(true)
                .conditions(List.of())
                .benefits(PromotionBenefitCreateDTO.builder().value(10.0).build())
                .build();

        assertThat(dto.getId()).isEqualTo(1L);
        assertThat(dto.getName()).isEqualTo("Promo Verano");
        assertThat(dto.getDescription()).isEqualTo("Descuento de verano");
        assertThat(dto.getStart_date()).isEqualTo(start);
        assertThat(dto.getEnd_date()).isEqualTo(end);
        assertThat(dto.isActive()).isTrue();
        assertThat(dto.getConditions()).isEmpty();
        assertThat(dto.getBenefits().getValue()).isEqualTo(10.0);
    }

    @Test
    void fromEntity_mapsPromotionConditionsAndBenefitCorrectly() {
        LocalDate start = LocalDate.of(2025, 1, 1);
        LocalDate end = LocalDate.of(2025, 1, 31);

        Promotion promotion = Promotion.builder()
                .id(2L)
                .name("Promo Test")
                .description("Desc")
                .start_date(start)
                .end_date(end)
                .active(true)
                .build();

        ConditionTypes condType = ConditionTypes.values()[0];
        PromotionCondition c1 = PromotionCondition.builder()
                .id(100L)
                .promotion(promotion)
                .condition_type(condType)
                .condition_value("500")
                .amount(2)
                .week_day(null)
                .build();

        BenefitType benefitType = BenefitType.values()[0];
        PromotionBenefit benefit = PromotionBenefit.builder()
                .id(200L)
                .promotion(promotion)
                .benefit_type(benefitType)
                .value(15.0)
                .target_product(null)
                .build();

        List<PromotionCondition> conditions = List.of(c1);

        PromotionCreateDTO dto = PromotionCreateDTO.fromEntity(promotion, conditions, benefit);

        assertThat(dto.getId()).isEqualTo(2L);
        assertThat(dto.getName()).isEqualTo("Promo Test");
        assertThat(dto.getDescription()).isEqualTo("Desc");
        assertThat(dto.getStart_date()).isEqualTo(start);
        assertThat(dto.getEnd_date()).isEqualTo(end);
        assertThat(dto.isActive()).isTrue();

        assertThat(dto.getConditions())
                .hasSize(1)
                .first()
                .extracting(PromotionConditionCreateDTO::getCondition_type)
                .isEqualTo(condType.name());

        assertThat(dto.getBenefits().getValue()).isEqualTo(15.0);
        assertThat(dto.getBenefits().getBenefit_type()).isEqualTo(benefitType.name());
    }
}
