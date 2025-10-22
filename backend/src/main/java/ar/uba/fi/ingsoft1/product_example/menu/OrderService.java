package ar.uba.fi.ingsoft1.product_example.menu;

import ar.uba.fi.ingsoft1.product_example.common.exception.ClientNotFound;
import ar.uba.fi.ingsoft1.product_example.common.exception.OrderNotFound;
import ar.uba.fi.ingsoft1.product_example.common.exception.MenuNotFoundException;
import ar.uba.fi.ingsoft1.product_example.common.exception.OutOfStockException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import ar.uba.fi.ingsoft1.product_example.menu.Stock;
import java.util.List;
import java.util.Map;
import java.time.LocalTime;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final MenuRepository menuRepository;
    private final IngredientRepository ingredientRepository;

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
        // Si el cliente no tiene pedidos, devuelve una lista vacía en lugar de lanzar una excepción.
        return orderRepository.findByClientId(clientId);
    }

    public Order updateStatus(Long id, OrderStatus newStatus) {
        Order order = getOrder(id);
        if (newStatus == OrderStatus.PREPARANDO && order.getStatus() != OrderStatus.PREPARANDO) {
            boolean outOfStock = false;
            for (Map.Entry<Long, Integer> entry : order.getMenuQuantities().entrySet()) {
                Long menuId = entry.getKey();
                Integer quantityOrdered = entry.getValue();

                Menu menu = menuRepository.findById(menuId)
                        .orElseThrow(() -> new MenuNotFoundException(entry.getKey()));

                for (Stock stockItem : menu.getStockItems()) {
                    Ingredient ingredient = stockItem.getIngredient();
                    long totalToSubtract = stockItem.getQuantity() * quantityOrdered;

                    if (ingredient.getQuantity() < totalToSubtract) {
                        outOfStock = true;
                        break;
                    }
                }
                if (outOfStock) break;
            }
            if (outOfStock) {
                order.setStatus(OrderStatus.CANCELADO);
                return orderRepository.save(order);
            }
            for (Map.Entry<Long, Integer> entry : order.getMenuQuantities().entrySet()) {
                Long menuId = entry.getKey();
                Integer quantityOrdered = entry.getValue();

                Menu menu = menuRepository.findById(menuId).get();

                for (Stock stockItem : menu.getStockItems()) {
                    Ingredient ingredient = stockItem.getIngredient();
                    long totalToSubtract = stockItem.getQuantity() * quantityOrdered;

                    ingredient.setQuantity(ingredient.getQuantity() - totalToSubtract);
                    ingredientRepository.save(ingredient);
                }
            }
        }
        if (newStatus == OrderStatus.ENTREGADO) {
            order.setTimeDelivered(LocalTime.now());
        }
        order.setStatus(newStatus);
        return orderRepository.save(order);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public void deleteOrder(Long id) {
        Order order = getOrder(id);
        if (order.getStatus() == OrderStatus.PREPARANDO || order.getStatus() == OrderStatus.PARA_RETIRAR) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No se puede borrar un pedido en preparación o listo para retirar");
        }
        orderRepository.deleteById(id);
    }
}
