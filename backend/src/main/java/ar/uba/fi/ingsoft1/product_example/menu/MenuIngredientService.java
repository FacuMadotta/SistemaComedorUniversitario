package ar.uba.fi.ingsoft1.product_example.menu;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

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
        // Validar que todos los ingredientes existan y tengan suficiente cantidad disponible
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
            // Verificar que el ingrediente existe y obtener sus datos
            Ingredient existingIngredient = ingredientService.getIngredientById(ingredient.getIngredientId());
            
            // Verificar que hay suficiente cantidad disponible
            if (existingIngredient.getQuantity() < ingredient.getQuantityNeeded()) {
                throw new RuntimeException("No hay suficiente cantidad del ingrediente '" + 
                    existingIngredient.getName() + "'. Disponible: " + existingIngredient.getQuantity() + 
                    ", Requerido: " + ingredient.getQuantityNeeded());
            }
        }
    }
}