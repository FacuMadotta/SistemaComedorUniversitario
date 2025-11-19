package ar.uba.fi.ingsoft1.product_example.menu.stock;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;

import java.util.List;

@RestController
@RequestMapping("/stock")
@CrossOrigin(origins = "*")
public class StockController {

    private final StockService stockService;

    public StockController(StockService stockService) {
        this.stockService = stockService;
    }

    @GetMapping
    @Operation(summary = "Get all stock entries")
    public List<Stock> getAllStock() {
        return stockService.getAllStock();
    }

    @GetMapping("/menu/{menuId}")
    @Operation(summary = "Get ingredients for a specific menu")
    public List<Stock> getMenuIngredients(@PathVariable Long menuId) {
        return stockService.getStockByMenuId(menuId);
    }

    @GetMapping("/ingredient/{ingredientId}")
    @Operation(summary = "Get ingredient usage in menus")
    public List<Stock> getIngredientUsage(@PathVariable Long ingredientId) {
        return stockService.getStockByIngredientId(ingredientId);
    }

    @GetMapping("/low")
    @Operation(summary = "Get low stock items")
    public List<Stock> getLowStock(@RequestParam(defaultValue = "10") Long threshold) {
        return stockService.getLowStockItems(threshold);
    }

    @PostMapping("/menu/{menuId}/add-ingredient")
    @Operation(summary = "Add ingredient to a menu")
    @ResponseStatus(HttpStatus.CREATED)
    public Stock addIngredientToMenu(@PathVariable Long menuId, @RequestBody AddIngredientRequest request) {
        return stockService.addIngredientToMenu(menuId, request.getIngredientId(), request.getQuantityNeeded());
    }

    @DeleteMapping("/menu/{menuId}/ingredient/{ingredientId}")
    @Operation(summary = "Remove ingredient from a menu")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeIngredientFromMenu(@PathVariable Long menuId, @PathVariable Long ingredientId) {
        stockService.removeIngredientFromMenu(menuId, ingredientId);
    }

    @PutMapping("/menu/{menuId}/ingredient/{ingredientId}")
    @Operation(summary = "Update required quantity of an ingredient in a menu")
    public Stock updateIngredientQuantity(@PathVariable Long menuId, @PathVariable Long ingredientId, 
                                        @RequestBody UpdateQuantityRequest request) {
        return stockService.updateRequiredQuantity(menuId, ingredientId, request.getQuantityNeeded());
    }

    @GetMapping("/menu/{menuId}/can-prepare")
    @Operation(summary = "Check if a menu can be prepared with current stock")
    public ResponseEntity<Boolean> canPrepareMenu(@PathVariable Long menuId, @RequestParam(defaultValue = "1") Integer portions) {
        boolean canPrepare = stockService.canPrepareMenu(menuId, portions);
        return ResponseEntity.ok(canPrepare);
    }

    // DTOs para Requests
    public static class AddIngredientRequest {
        private Long ingredientId;
        private Long quantityNeeded;

        public Long getIngredientId() { return ingredientId; }
        public void setIngredientId(Long ingredientId) { this.ingredientId = ingredientId; }
        
        public Long getQuantityNeeded() { return quantityNeeded; }
        public void setQuantityNeeded(Long quantityNeeded) { this.quantityNeeded = quantityNeeded; }
    }

    public static class UpdateQuantityRequest {
        private Long quantityNeeded;

        public Long getQuantityNeeded() { return quantityNeeded; }
        public void setQuantityNeeded(Long quantityNeeded) { this.quantityNeeded = quantityNeeded; }
    }
}