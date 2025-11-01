package ar.uba.fi.ingsoft1.product_example.promotions;

import lombok.AllArgsConstructor;
import lombok.Builder;

@Builder
@AllArgsConstructor
public class ApplyPromotionResponseDTO {
    private Double discountAmount;
    private Promotion appliedPromotion;
}
