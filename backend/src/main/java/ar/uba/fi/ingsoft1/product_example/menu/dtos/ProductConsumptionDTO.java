package ar.uba.fi.ingsoft1.product_example.menu.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductConsumptionDTO {
    private String producto;
    private Long cantidad_vendida;
}
