package ar.uba.fi.ingsoft1.product_example.menu.order;

import org.junit.jupiter.api.Test;

import ar.uba.fi.ingsoft1.product_example.menu.order.enums.PaymentMethod;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class OrderRequestTest {

    @Test
    void settersAndGetters_workCorrectly() {
        OrderRequest req = new OrderRequest();

        Long clientId = 5L;
        Map<Long, Integer> menuQuantities = Map.of(1L, 2, 3L, 1);

        req.setClientId(clientId);
        req.setMenuQuantities(menuQuantities);

        assertThat(req.getClientId()).isEqualTo(clientId);
        assertThat(req.getMenuQuantities()).isEqualTo(menuQuantities);
        assertThat(req.getMenuQuantities()).hasSize(2);
        assertThat(req.getMenuQuantities().get(1L)).isEqualTo(2);
    }
}
