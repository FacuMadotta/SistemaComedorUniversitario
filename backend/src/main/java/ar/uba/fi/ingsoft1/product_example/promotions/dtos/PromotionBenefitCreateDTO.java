package ar.uba.fi.ingsoft1.product_example.promotions.dtos;

import ar.uba.fi.ingsoft1.product_example.promotions.PromotionBenefit;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PromotionBenefitCreateDTO {

    private Long promotion_id;

    @NotBlank(message = "El tipo de beneficio es requerido")
    private String benefit_type;

    @NotNull(message = "El valor del beneficio es requerido")
    private Double value;

    private Long target_product_id;

    private String target_category;
    
    public static PromotionBenefitCreateDTO fromEntity(PromotionBenefit benefit) {
        return PromotionBenefitCreateDTO.builder()
                .promotion_id(benefit.getPromotion().getId())
                .benefit_type(benefit.getBenefit_type().name())
                .value(benefit.getValue())
                .target_product_id(benefit.getTarget_product() != null ? benefit.getTarget_product().getId() : null)
                .target_category(benefit.getTarget_category())
                .build();
    }
}
