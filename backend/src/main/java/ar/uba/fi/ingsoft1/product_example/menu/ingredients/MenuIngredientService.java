package ar.uba.fi.ingsoft1.product_example.menu.ingredients;

import java.util.ArrayList;
import java.util.List;

import ar.uba.fi.ingsoft1.product_example.menu.dtos.MenuDTO;
import ar.uba.fi.ingsoft1.product_example.menu.dtos.StockDTO;
import ar.uba.fi.ingsoft1.product_example.menu.menu.Menu;
import ar.uba.fi.ingsoft1.product_example.menu.menu.MenuService;
import ar.uba.fi.ingsoft1.product_example.menu.stock.Stock;
import ar.uba.fi.ingsoft1.product_example.menu.stock.StockService;
import org.springframework.stereotype.Service;

import ar.uba.fi.ingsoft1.product_example.common.exception.InsufficientIngredientQuantityException;

@Service
public class MenuIngredientService {
    private final MenuService menuService;
    private final StockService stockService;
    private final IngredientService ingredientService;

    public MenuIngredientService(MenuService menuService, StockService stockService, IngredientService ingredientService) {
        this.menuService = menuService;
        this.stockService = stockService;
        this.ingredientService = ingredientService;
    }

    public MenuWithIngredientsResponse createMenuWithIngredients(CreateMenuWithIngredientsRequest request) {
        validateIngredientsAvailability(request.getIngredients());
        
        Menu createdMenu = menuService.createMenu(request.getMenu());
        List<StockDTO> stockEntries = new ArrayList<>();
        for (MenuIngredientRequest ingredient : request.getIngredients()) {
            Stock stock = stockService.addIngredientToMenu(
                createdMenu.getId(), ingredient.getIngredientId(), ingredient.getQuantityNeeded());
            stockEntries.add(StockDTO.fromEntity(stock));
        }
        return MenuWithIngredientsResponse.builder()
                .menu(MenuDTO.fromEntity(createdMenu))
                .ingredients(stockEntries)
                .build();
    }

    private void validateIngredientsAvailability(List<MenuIngredientRequest> ingredients) {
        for (MenuIngredientRequest ingredient : ingredients) {
            Ingredient existingIngredient = ingredientService.getIngredientById(ingredient.getIngredientId());
            
            if (existingIngredient.getQuantity() < ingredient.getQuantityNeeded()) {
                throw new InsufficientIngredientQuantityException(
                    existingIngredient.getName(), 
                    existingIngredient.getQuantity(), 
                    ingredient.getQuantityNeeded()
                );
            }
        }
    }
}