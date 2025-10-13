package ar.uba.fi.ingsoft1.product_example.menu;

import java.util.List;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Builder
@Getter
@Setter
public class MenuWithIngredientsResponse {
        private Menu menu;
        private List<Stock> ingredients;
}
