package ar.uba.fi.ingsoft1.product_example.promotions.dtos;

import ar.uba.fi.ingsoft1.product_example.menu.menu.Menu;
import ar.uba.fi.ingsoft1.product_example.promotions.Promotion;
import ar.uba.fi.ingsoft1.product_example.promotions.PromotionBenefit;
import ar.uba.fi.ingsoft1.product_example.promotions.enums.BenefitType;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PromotionBenefitCreateDTOTest {

    @Test
    void builder_setsFieldsCorrectly() {
        PromotionBenefitCreateDTO dto = PromotionBenefitCreateDTO.builder()
                .promotion_id(1L)
                .benefit_type("PERCENTAGE")
                .value(20.0)
                .target_product_id(10L)
                .build();

        assertThat(dto.getPromotion_id()).isEqualTo(1L);
        assertThat(dto.getBenefit_type()).isEqualTo("PERCENTAGE");
        assertThat(dto.getValue()).isEqualTo(20.0);
        assertThat(dto.getTarget_product_id()).isEqualTo(10L);
    }

    @Test
    void fromEntity_mapsFieldsCorrectly_withTargetProduct() {
        Promotion promo = Promotion.builder()
                .id(5L)
                .name("Promo Test")
                .build();

        Menu menu = new Menu();
        menu.setId(99L);

        BenefitType type = BenefitType.values()[0];

        PromotionBenefit benefit = PromotionBenefit.builder()
                .id(123L)
                .promotion(promo)
                .benefit_type(type)
                .value(15.0)
                .target_product(menu)
                .build();

        PromotionBenefitCreateDTO dto = PromotionBenefitCreateDTO.fromEntity(benefit);

        assertThat(dto.getPromotion_id()).isEqualTo(5L);
        assertThat(dto.getBenefit_type()).isEqualTo(type.name());
        assertThat(dto.getValue()).isEqualTo(15.0);
        assertThat(dto.getTarget_product_id()).isEqualTo(99L);
    }

    @Test
    void fromEntity_setsNullTargetProductId_whenTargetProductIsNull() {
        Promotion promo = Promotion.builder().id(7L).build();
        BenefitType type = BenefitType.values()[0];

        PromotionBenefit benefit = PromotionBenefit.builder()
                .promotion(promo)
                .benefit_type(type)
                .value(10.0)
                .target_product(null)
                .build();

        PromotionBenefitCreateDTO dto = PromotionBenefitCreateDTO.fromEntity(benefit);

        assertThat(dto.getPromotion_id()).isEqualTo(7L);
        assertThat(dto.getTarget_product_id()).isNull();
    }
}
