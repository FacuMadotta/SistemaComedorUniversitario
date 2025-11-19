package ar.uba.fi.ingsoft1.product_example.menu.ingredients;

import java.util.List;

import ar.uba.fi.ingsoft1.product_example.menu.dtos.MenuDTO;
import ar.uba.fi.ingsoft1.product_example.menu.dtos.StockDTO;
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
public class MenuWithIngredientsResponse {
        private MenuDTO menu;
        private List<StockDTO> ingredients;
}
