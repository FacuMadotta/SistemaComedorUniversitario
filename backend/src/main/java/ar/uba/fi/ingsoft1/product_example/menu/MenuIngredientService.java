package ar.uba.fi.ingsoft1.product_example.menu;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class MenuIngredientService {
    private final MenuService menuService;
    private final StockService stockService;

    public MenuIngredientService(MenuService menuService, StockService stockService) {
        this.menuService = menuService;
        this.stockService = stockService;
    }

    public MenuWithIngredientsResponse createMenuWithIngredients(CreateMenuWithIngredientsRequest request) {
        Menu createdMenu = menuService.createMenu(request.getMenu());
        List<Stock> stockEntries = new ArrayList<>();
        for (MenuIngredientRequest ingredient : request.getIngredients()) {
            stockEntries.add(stockService.addIngredientToMenu(
                createdMenu.getId(), ingredient.getIngredientId(), ingredient.getQuantityNeeded()));
        }
        return new MenuWithIngredientsResponse(createdMenu, stockEntries);
    }
}