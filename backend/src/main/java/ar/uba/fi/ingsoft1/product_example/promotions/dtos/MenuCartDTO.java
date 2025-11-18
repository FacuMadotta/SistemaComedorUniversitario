package ar.uba.fi.ingsoft1.product_example.promotions.dtos;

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
public class MenuCartDTO {

    @NotBlank(message = "El ID del producto no puede estar vacío")
    private Long productId;
    @NotBlank(message = "La cantidad del producto no puede estar vacío")
    private Integer quantity;
    @NotBlank(message = "El precio unitario del producto no puede estar vacío")
    private Double unitPrice;
}