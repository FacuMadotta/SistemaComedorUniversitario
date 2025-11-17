package ar.uba.fi.ingsoft1.product_example.promotions;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class PromotionRepositoryTest {

    @Autowired
    private PromotionRepository promotionRepository;

    @Test
    void saveAndFindPromotion() {
        Promotion p = Promotion.builder()
                .name("Repo Promo")
                .description("desc")
                .start_date(LocalDate.of(2025,10,1))
                .end_date(LocalDate.of(2025,10,31))
                .active(true)
                .build();

        Promotion saved = promotionRepository.save(p);
        assertNotNull(saved.getId());

        List<Promotion> all = promotionRepository.findAll();
        assertTrue(all.stream().anyMatch(x -> x.getId().equals(saved.getId())));
    }
}
