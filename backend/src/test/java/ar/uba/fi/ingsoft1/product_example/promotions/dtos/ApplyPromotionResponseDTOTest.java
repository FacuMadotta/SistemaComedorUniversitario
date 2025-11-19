package ar.uba.fi.ingsoft1.product_example.promotions.dtos;

import ar.uba.fi.ingsoft1.product_example.promotions.Promotion;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ApplyPromotionResponseDTOTest {

    @Test
    void builder_setsFieldsCorrectly() {
        Promotion promo = Promotion.builder()
                .id(1L)
                .name("Promo Estudiante")
                .build();

        ApplyPromotionResponseDTO dto = ApplyPromotionResponseDTO.builder()
                .discountAmount(50.0)
                .appliedPromotion(promo)
                .build();

        assertThat(dto.getDiscountAmount()).isEqualTo(50.0);
        assertThat(dto.getAppliedPromotion()).isSameAs(promo);
    }

    @Test
    void settersAndGetters_workCorrectly() {
        ApplyPromotionResponseDTO dto = new ApplyPromotionResponseDTO(null, null);

        Promotion promo = Promotion.builder().id(2L).build();
        dto.setDiscountAmount(30.0);
        dto.setAppliedPromotion(promo);

        assertThat(dto.getDiscountAmount()).isEqualTo(30.0);
        assertThat(dto.getAppliedPromotion()).isSameAs(promo);
    }
}
