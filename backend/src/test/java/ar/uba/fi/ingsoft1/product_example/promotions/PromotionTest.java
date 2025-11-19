package ar.uba.fi.ingsoft1.product_example.promotions;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class PromotionTest {

    @Test
    void testBuilderAndFields() {
        LocalDate start = LocalDate.of(2025, 1, 1);
        LocalDate end = LocalDate.of(2025, 12, 31);

        Promotion promo = Promotion.builder()
                .name("Promo Verano")
                .description("Descuento especial")
                .start_date(start)
                .end_date(end)
                .active(true)
                .build();

        assertEquals("Promo Verano", promo.getName());
        assertEquals("Descuento especial", promo.getDescription());
        assertEquals(start, promo.getStart_date());
        assertEquals(end, promo.getEnd_date());
        assertTrue(promo.isActive());
        assertNull(promo.getId()); 
    }
}
