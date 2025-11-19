package ar.uba.fi.ingsoft1.product_example.menu.order;

import lombok.Data;
import jakarta.validation.constraints.NotNull;

@Data
public class OrderStatusRequest {
    @NotNull
    private OrderStatus status;
}
