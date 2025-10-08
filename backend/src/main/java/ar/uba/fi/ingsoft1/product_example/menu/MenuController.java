package ar.uba.fi.ingsoft1.product_example.menu;

import org.springframework.http.ResponseEntity;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.DeleteMapping;
import java.util.List;
import org.springframework.web.bind.annotation.PutMapping;

@RestController
@RequestMapping("/menu")
@CrossOrigin(origins = "*")
public class MenuController {

    private final MenuService menuService;
    private final StockService stockService;

    public MenuController(MenuService menuService, StockService stockService) {
        this.menuService = menuService;
        this.stockService = stockService;
    }

    @GetMapping
    @Operation(summary = "Get all menus")
    public List<Menu> getAllMenus() {
        return menuService.getAllMenus();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get menu by ID")
    public Menu getMenuById(@PathVariable Long id) {
        return menuService.getMenuById(id);
    }

    @GetMapping("/available")
    @Operation(summary = "Get available menus")
    public List<Menu> getAvailableMenus() {
        return menuService.getAvailableMenus();
    }

    @PostMapping
    @Operation(summary = "Create a new menu")
    public Menu createMenu(@RequestBody Menu menu) {
        return menuService.createMenu(menu);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing menu")
    public Menu updateMenu(@PathVariable Long id, @RequestBody Menu updatedMenu) {
        return menuService.updateMenu(id, updatedMenu);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a menu by ID")
    public void deleteMenu(@PathVariable Long id) {
        menuService.deleteMenu(id);
    }

    @PostMapping("/with-ingredients")
    @Operation(summary = "Create a new menu with ingredients")
    @ResponseStatus(HttpStatus.CREATED)
    public MenuWithIngredientsResponse createMenuWithIngredients(@RequestBody CreateMenuWithIngredientsRequest request) {

        Menu createdMenu = menuService.createMenu(request.getMenu());
        
        // Agregar ingredientes
        List<Stock> stockEntries = new java.util.ArrayList<>();
        if (request.getIngredients() != null && !request.getIngredients().isEmpty()) {
            for (MenuIngredientRequest ingredient : request.getIngredients()) {
                Stock stock = stockService.addIngredientToMenu(
                    createdMenu.getId(), 
                    ingredient.getIngredientId(), 
                    ingredient.getQuantityNeeded()
                );
                stockEntries.add(stock);
            }
        }
        
        return new MenuWithIngredientsResponse(createdMenu, stockEntries);
    }

    // DTOs para crear menú con ingredientes
    public static class CreateMenuWithIngredientsRequest {
        private Menu menu;
        private List<MenuIngredientRequest> ingredients;

        public Menu getMenu() { return menu; }
        public void setMenu(Menu menu) { this.menu = menu; }
        
        public List<MenuIngredientRequest> getIngredients() { return ingredients; }
        public void setIngredients(List<MenuIngredientRequest> ingredients) { this.ingredients = ingredients; }
    }

    public static class MenuIngredientRequest {
        private Long ingredientId;
        private Long quantityNeeded;

        public Long getIngredientId() { return ingredientId; }
        public void setIngredientId(Long ingredientId) { this.ingredientId = ingredientId; }
        
        public Long getQuantityNeeded() { return quantityNeeded; }
        public void setQuantityNeeded(Long quantityNeeded) { this.quantityNeeded = quantityNeeded; }
    }

    public static class MenuWithIngredientsResponse {
        private Menu menu;
        private List<Stock> ingredients;

        public MenuWithIngredientsResponse(Menu menu, List<Stock> ingredients) {
            this.menu = menu;
            this.ingredients = ingredients;
        }

        public Menu getMenu() { return menu; }
        public void setMenu(Menu menu) { this.menu = menu; }
        
        public List<Stock> getIngredients() { return ingredients; }
        public void setIngredients(List<Stock> ingredients) { this.ingredients = ingredients; }
    }
}
