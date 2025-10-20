package ar.uba.fi.ingsoft1.product_example.menu;

import ar.uba.fi.ingsoft1.product_example.common.exception.ClientNotFound;
import ar.uba.fi.ingsoft1.product_example.common.exception.OrderNotFound;
import ar.uba.fi.ingsoft1.product_example.common.exception.MenuNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final MenuRepository menuRepository;

    public Order createOrder(Long clientId, Map<Long, Integer> menuQuantities) {

        long totalPrice = 0;
        for (Map.Entry<Long, Integer> entry : menuQuantities.entrySet()) {
            Menu menu = menuRepository.findById(entry.getKey())
                    .orElseThrow(() -> new MenuNotFoundException(entry.getKey()));
            totalPrice += menu.getPrice() * entry.getValue();
        }

        Order order = Order.builder()
                .clientId(clientId)
                .menuQuantities(menuQuantities)
                .price(totalPrice)
                .status(OrderStatus.ORDEN_TOMADA)
                .build();

        return orderRepository.save(order);
    }

    public Order getOrder(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFound(id));
    }

    public List<Order> getOrdersByClient(Long clientId) {
        List<Order> orders = orderRepository.findByClientId(clientId);
        if (orders.isEmpty()) {
            throw new ClientNotFound(clientId);
        }
        return orders;
    }

    public Order updateStatus(Long id, OrderStatus newStatus) {
        Order order = getOrder(id);
        order.setStatus(newStatus);
        return orderRepository.save(order);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }
}
