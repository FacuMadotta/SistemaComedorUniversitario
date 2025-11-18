package ar.uba.fi.ingsoft1.product_example.menu.ingredients;

import java.util.List;

import ar.uba.fi.ingsoft1.product_example.menu.menu.Menu;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Builder
@Getter
@Setter
public class CreateMenuWithIngredientsRequest {
    private Menu menu;
    private List<MenuIngredientRequest> ingredients;

    public Menu getMenu() { return menu; }
    public void setMenu(Menu menu) { this.menu = menu; }
    
    public List<MenuIngredientRequest> getIngredients() { return ingredients; }
    public void setIngredients(List<MenuIngredientRequest> ingredients) { this.ingredients = ingredients; }
}