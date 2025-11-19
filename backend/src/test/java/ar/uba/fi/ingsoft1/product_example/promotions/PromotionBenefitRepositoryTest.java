package ar.uba.fi.ingsoft1.product_example.promotions;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PromotionBenefitRepositoryTest {

    @Mock
    private PromotionBenefitRepository promotionBenefitRepository;

    @Test
    void findByPromotionId_returnsBenefitFromRepository() {
        Promotion promo = Promotion.builder().id(1L).build();
        PromotionBenefit benefit = PromotionBenefit.builder()
                .id(10L)
                .promotion(promo)
                .value(15.0)
                .build();

        when(promotionBenefitRepository.findByPromotionId(1L)).thenReturn(benefit);

        PromotionBenefit result = promotionBenefitRepository.findByPromotionId(1L);

        assertThat(result).isEqualTo(benefit);
        assertThat(result.getPromotion().getId()).isEqualTo(1L);
        assertThat(result.getValue()).isEqualTo(15.0);
    }
}
