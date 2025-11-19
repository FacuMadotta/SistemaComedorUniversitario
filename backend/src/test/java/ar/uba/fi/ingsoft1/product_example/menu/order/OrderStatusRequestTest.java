package ar.uba.fi.ingsoft1.product_example.menu.order;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class OrderStatusRequestTest {

    @Test
    void settersAndGetters_workCorrectly() {
        OrderStatusRequest req = new OrderStatusRequest();

        req.setStatus(OrderStatus.PREPARANDO);

        assertThat(req.getStatus()).isEqualTo(OrderStatus.PREPARANDO);
    }
}
