package ar.uba.fi.ingsoft1.product_example.menu.ingredients;

import ar.uba.fi.ingsoft1.product_example.menu.stock.Stock;
import ar.uba.fi.ingsoft1.product_example.menu.stock.StockService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;

import java.util.List;

@RestController
@RequestMapping("/ingredients")
@CrossOrigin(origins = "*")
public class IngredientController {

    private final IngredientService ingredientService;
    private final StockService stockService;

    public IngredientController(IngredientService ingredientService, StockService stockService) {
        this.ingredientService = ingredientService;
        this.stockService = stockService;
    }

    @GetMapping
    @Operation(summary = "Get all ingredients")
    public List<Ingredient> getAllIngredients() {
        return ingredientService.getAllIngredients();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get ingredient by ID")
    public Ingredient getIngredientById(@PathVariable Long id) {
        return ingredientService.getIngredientById(id);
    }

    @GetMapping("/{id}/usage")
    @Operation(summary = "Get menus using the ingredient")
    public List<Stock> getIngredientUsage(@PathVariable Long id) {
        return stockService.getStockByIngredientId(id);
    }

    @PostMapping
    @Operation(summary = "Create a new ingredient")
    @ResponseStatus(HttpStatus.CREATED)
    public Ingredient createIngredient(@RequestBody Ingredient ingredient) {
        return ingredientService.createIngredient(ingredient);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing ingredient")
    public Ingredient updateIngredient(@PathVariable Long id, @RequestBody Ingredient ingredient) {
        return ingredientService.updateIngredient(id, ingredient);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an ingredient by ID")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteIngredient(@PathVariable Long id) {
        ingredientService.deleteIngredient(id);
    }
}