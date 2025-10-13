package ar.uba.fi.ingsoft1.product_example.menu;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Builder
@Getter
@Setter
public class MenuIngredientRequest {
    private Long ingredientId;
    private Long quantityNeeded;

}