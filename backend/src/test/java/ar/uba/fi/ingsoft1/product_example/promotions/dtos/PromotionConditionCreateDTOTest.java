package ar.uba.fi.ingsoft1.product_example.promotions.dtos;

import ar.uba.fi.ingsoft1.product_example.promotions.Promotion;
import ar.uba.fi.ingsoft1.product_example.promotions.PromotionCondition;
import ar.uba.fi.ingsoft1.product_example.promotions.enums.ConditionTypes;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PromotionConditionCreateDTOTest {

    @Test
    void builder_setsFieldsCorrectly() {
        PromotionConditionCreateDTO dto = PromotionConditionCreateDTO.builder()
                .promotion_id(1L)
                .condition_type("MINIMUM_AMOUNT")
                .condition_value("1000")
                .amount(2)
                .week_day(3)
                .build();

        assertThat(dto.getPromotion_id()).isEqualTo(1L);
        assertThat(dto.getCondition_type()).isEqualTo("MINIMUM_AMOUNT");
        assertThat(dto.getCondition_value()).isEqualTo("1000");
        assertThat(dto.getAmount()).isEqualTo(2);
        assertThat(dto.getWeek_day()).isEqualTo(3);
    }

    @Test
    void fromEntity_mapsFieldsCorrectly_whenWeekDayIsNull() {
        Promotion promo = Promotion.builder().id(10L).build();
        ConditionTypes type = ConditionTypes.values()[0];

        PromotionCondition condition = PromotionCondition.builder()
                .id(5L)
                .promotion(promo)
                .condition_type(type)
                .condition_value("500")
                .amount(3)
                .week_day(null)
                .build();

        PromotionConditionCreateDTO dto = PromotionConditionCreateDTO.fromEntity(condition);

        assertThat(dto.getPromotion_id()).isEqualTo(10L);
        assertThat(dto.getCondition_type()).isEqualTo(type.name());
        assertThat(dto.getCondition_value()).isEqualTo("500");
        assertThat(dto.getAmount()).isEqualTo(3);
        assertThat(dto.getWeek_day()).isNull();
    }
}
