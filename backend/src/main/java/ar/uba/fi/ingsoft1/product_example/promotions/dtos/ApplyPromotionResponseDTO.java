package ar.uba.fi.ingsoft1.product_example.promotions.dtos;

import ar.uba.fi.ingsoft1.product_example.promotions.Promotion;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Builder
@AllArgsConstructor
@Getter
@Setter
public class ApplyPromotionResponseDTO {
    private Double discountAmount;
    private Promotion appliedPromotion;
}
