package ar.uba.fi.ingsoft1.product_example.promotions;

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
