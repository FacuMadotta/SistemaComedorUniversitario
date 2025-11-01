package ar.uba.fi.ingsoft1.product_example.promotions;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Builder
@Getter
@Setter
public class PromotionBenefitCreateDTO {

    private Long promotion_id;

    @NotBlank(message = "El tipo de beneficio es requerido")
    private String benefit_type;

    @NotNull(message = "El valor del beneficio es requerido")
    private BigDecimal value;

    private Long target_product_id;

    private Integer quantity;

    public String toString() {
        return "PromotionBenefitCreateDTO{promotion_id=" + promotion_id + ", benefit_type='" + benefit_type + "', value=" + value +
               ", target_product_id=" + target_product_id + ", quantity=" + quantity + "}";
    }
}
