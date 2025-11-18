package ar.uba.fi.ingsoft1.product_example.menu.dtos;

import java.util.List;

import ar.uba.fi.ingsoft1.product_example.menu.stock.Stock;
import ar.uba.fi.ingsoft1.product_example.menu.ingredients.Ingredient;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Builder
@Getter
@Setter
public class IngredientUpdateResponseDTO {
    private Ingredient ingredient;
    private List<Stock> affectedMenus;

}
