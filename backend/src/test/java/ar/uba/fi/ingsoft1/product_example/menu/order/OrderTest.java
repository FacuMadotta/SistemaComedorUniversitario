package ar.uba.fi.ingsoft1.product_example.menu.order;


import org.junit.jupiter.api.Test;


import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.*;


public class OrderTest {
    @Test
    void prePersist_setsTimeOrdered() {
        Order order = new Order();
        order.prePersist();

        assertNotNull(order.getTimeOrdered());
        assertEquals(
                ZoneId.of("America/Argentina/Buenos_Aires"),
                order.getTimeOrdered().getZone()
        );
    }

    @Test
    void builder_initializesMenuQuantities() {
        Order order = Order.builder()
                .clientId(1L)
                .price(100L)
                .build();

        assertNull(order.getMenuQuantities());
    }
}
