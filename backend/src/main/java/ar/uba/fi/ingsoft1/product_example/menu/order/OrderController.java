package ar.uba.fi.ingsoft1.product_example.menu.order;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import ar.uba.fi.ingsoft1.product_example.config.security.JwtUserDetails;
import org.springframework.security.core.Authentication;

import java.util.List;

@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Order createOrder(@RequestBody OrderRequest request, Authentication authentication) {
        String email = null;
        if (authentication != null && authentication.getPrincipal() instanceof JwtUserDetails user) {
            email = user.username();
        }
        return orderService.createOrder(request.getClientId(), request.getMenuQuantities(), request.getPaymentMethod(), email);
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
        orderService.deleteOrder(id);
    }
}
