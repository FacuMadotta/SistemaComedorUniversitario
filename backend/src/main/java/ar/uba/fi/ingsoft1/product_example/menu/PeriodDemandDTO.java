package ar.uba.fi.ingsoft1.product_example.menu;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PeriodDemandDTO {
    private String periodo;
    private Long pedidos;
}
