package ar.uba.fi.ingsoft1.product_example.menu.order;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class OrderStatusTest {

    @Test
    void values_containsAllStatusesInOrder() {
        OrderStatus[] values = OrderStatus.values();

        assertThat(values).containsExactly(
                OrderStatus.ORDEN_TOMADA,
                OrderStatus.PREPARANDO,
                OrderStatus.PARA_RETIRAR,
                OrderStatus.ENTREGADO,
                OrderStatus.CANCELADO
        );
    }

    @Test
    void valueOf_returnsCorrectEnum() {
        assertThat(OrderStatus.valueOf("ORDEN_TOMADA")).isEqualTo(OrderStatus.ORDEN_TOMADA);
        assertThat(OrderStatus.valueOf("CANCELADO")).isEqualTo(OrderStatus.CANCELADO);
    }
}
