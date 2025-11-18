package ar.uba.fi.ingsoft1.product_example.promotions.dtos;

import java.util.List;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CartDTO {

    @NotBlank(message = "El monto total del carrito no puede estar vacío")
    @Min(0)
    private Double totalAmount;
    
    @NotBlank(message = "La lista de productos no puede estar vacía")
    private List<MenuCartDTO> products;
}