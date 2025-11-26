package ar.uba.fi.ingsoft1.product_example.menu.order;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import ar.uba.fi.ingsoft1.product_example.menu.order.enums.PaymentMethod;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class OrderRepositoryTest {

    @Autowired
    private OrderRepository orderRepository;

    @Test
    void saveOrder_persistsCorrectly() {
        Order order = Order.builder()
                .clientId(100L)
                .price(2500L)
                .status(OrderStatus.ORDEN_TOMADA)
                .menuQuantities(Map.of(1L, 3))
                .timeOrdered(ZonedDateTime.now())
                .paymentMethod(PaymentMethod.CARD) 
                .build();

        orderRepository.save(order);

        assertThat(order.getId()).isNotNull();

        Order stored = orderRepository.findById(order.getId()).orElseThrow();
        assertThat(stored.getClientId()).isEqualTo(100L);
        assertThat(stored.getStatus()).isEqualTo(OrderStatus.ORDEN_TOMADA);
    }


    @Test
    void findByClientId_returnsCorrectOrders() {
        Order o1 = Order.builder()
                .clientId(10L)
                .price(1000L)
                .status(OrderStatus.ORDEN_TOMADA)
                .paymentMethod(PaymentMethod.CARD) 
                .build();

        Order o2 = Order.builder()
                .clientId(10L)
                .price(2000L)
                .status(OrderStatus.ORDEN_TOMADA)
                .paymentMethod(PaymentMethod.CARD) 
                .build();

        Order o3 = Order.builder()
                .clientId(20L)
                .price(3000L)
                .status(OrderStatus.ORDEN_TOMADA)
                .paymentMethod(PaymentMethod.CARD) 
                .build();

        orderRepository.saveAll(List.of(o1, o2, o3));

        List<Order> list = orderRepository.findByClientId(10L);

        assertThat(list).hasSize(2);
        assertThat(list).extracting(Order::getPrice).containsExactlyInAnyOrder(1000L, 2000L);
    }

}
