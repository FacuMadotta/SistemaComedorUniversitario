package ar.uba.fi.ingsoft1.product_example.menu.dtos;

import ar.uba.fi.ingsoft1.product_example.menu.stock.Stock;
import ar.uba.fi.ingsoft1.product_example.menu.ingredients.Ingredient;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StockDTO {
    private Long id;
    private Ingredient ingredient;
    private Long quantity;
    
    public static StockDTO fromEntity(Stock stock) {
        return StockDTO.builder()
            .id(stock.getId())
            .ingredient(stock.getIngredient())
            .quantity(stock.getQuantity())
            .build();
    }
}