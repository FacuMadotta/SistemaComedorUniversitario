package ar.uba.fi.ingsoft1.product_example.promotions;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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

    @NotBlank(message = "El operador es requerido")
    String operator;

    Integer amount;

    Integer week_day;

    public String toString() {
        return "PromotionConditionCreateDTO{promotion_id=" + promotion_id + ", condition_type='" + condition_type + "', condition_value='" + condition_value +
               "', operator='" + operator + "', amount=" + amount + ", week_day=" + week_day + "}";
    }
}
