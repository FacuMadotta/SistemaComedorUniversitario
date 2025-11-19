package ar.uba.fi.ingsoft1.product_example.menu.order;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import java.util.Map;

@Data
public class OrderRequest {
    @NotNull
    private Long clientId;

    @NotNull
    private Map<Long, Integer> menuQuantities;
}
