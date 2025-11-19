package ar.uba.fi.ingsoft1.product_example.promotions.dtos;

import ar.uba.fi.ingsoft1.product_example.promotions.PromotionCondition;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Builder
@Getter
@Setter
public class PromotionConditionCreateDTO {

    Long promotion_id;

    @NotBlank(message = "El tipo de condición es requerido")
    String condition_type;

    String condition_value;
    Integer amount;

    Integer week_day;

    public static PromotionConditionCreateDTO fromEntity(PromotionCondition condition) {
        return PromotionConditionCreateDTO.builder()
                .promotion_id(condition.getPromotion().getId())
                .condition_type(condition.getCondition_type().name())
                .condition_value(condition.getCondition_value())
                .amount(condition.getAmount())
                .week_day(condition.getWeek_day() != null ? condition.getWeek_day().getDayNumber() : null)
                .build();
    }

}
