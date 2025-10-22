package ar.uba.fi.ingsoft1.product_example.menu;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import org.springframework.security.core.context.SecurityContextHolder;
import ar.uba.fi.ingsoft1.product_example.config.security.JwtUserDetails;

@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Order createOrder(@RequestBody OrderRequest request) {
        return orderService.createOrder(request.getClientId(), request.getMenuQuantities());
    }

    @GetMapping("/{id}")
    public Order getOrder(@PathVariable Long id) {
        return orderService.getOrder(id);
    }

    @GetMapping("/clients/{clientId}")
    public List<Order> getOrdersByClient(@PathVariable Long clientId) {
        return orderService.getOrdersByClient(clientId);
    }

    @PutMapping("/{id}/status")
    public Order updateStatus(@PathVariable Long id, @RequestBody OrderStatusRequest status) {
        return orderService.updateStatus(id, status.getStatus());
    }

    @GetMapping
    public List<Order> getAllOrders() {
        return orderService.getAllOrders();
    }

    @DeleteMapping("/{id}")
    public void deleteOrder(@PathVariable Long id) {
        // Verify that the authenticated user is the owner of the order
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof JwtUserDetails jwtUser)) {
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        Order order = orderService.getOrder(id);
        if (!order.getClientId().equals(jwtUser.id())) {
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        orderService.deleteOrder(id);
    }
}
