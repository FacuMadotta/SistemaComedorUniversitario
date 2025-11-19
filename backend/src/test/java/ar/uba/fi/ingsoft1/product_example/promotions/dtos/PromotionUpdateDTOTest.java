package ar.uba.fi.ingsoft1.product_example.promotions.dtos;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PromotionUpdateDTOTest {

    @Test
    void builder_setsFieldsCorrectly() {
        LocalDate start = LocalDate.of(2025, 2, 1);
        LocalDate end = LocalDate.of(2025, 2, 28);

        PromotionBenefitCreateDTO benefitDTO = PromotionBenefitCreateDTO.builder()
                .value(5.0)
                .build();

        PromotionConditionCreateDTO condDTO = PromotionConditionCreateDTO.builder()
                .condition_type("MINIMUM_AMOUNT")
                .condition_value("1000")
                .amount(1)
                .build();

        PromotionUpdateDTO dto = PromotionUpdateDTO.builder()
                .name("Nueva Promo")
                .description("Nueva desc")
                .start_date(start)
                .end_date(end)
                .active(Boolean.FALSE)
                .conditions(List.of(condDTO))
                .benefits(benefitDTO)
                .build();

        assertThat(dto.getName()).isEqualTo("Nueva Promo");
        assertThat(dto.getDescription()).isEqualTo("Nueva desc");
        assertThat(dto.getStart_date()).isEqualTo(start);
        assertThat(dto.getEnd_date()).isEqualTo(end);
        assertThat(dto.getActive()).isFalse();
        assertThat(dto.getConditions()).hasSize(1);
        assertThat(dto.getBenefits().getValue()).isEqualTo(5.0);
    }

    @Test
    void noArgsConstructor_andSetters_work() {
        PromotionUpdateDTO dto = new PromotionUpdateDTO();

        dto.setName("Promo X");
        dto.setDescription("Desc X");

        assertThat(dto.getName()).isEqualTo("Promo X");
        assertThat(dto.getDescription()).isEqualTo("Desc X");
    }
}
