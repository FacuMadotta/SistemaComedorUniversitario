package ar.uba.fi.ingsoft1.product_example.menu;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class IngredientService {
    
    private final IngredientRepository ingredientRepository;
    private final StockRepository stockRepository;

    public IngredientService(IngredientRepository ingredientRepository, StockRepository stockRepository) {
        this.ingredientRepository = ingredientRepository;
        this.stockRepository = stockRepository;
    }

    public List<Ingredient> getAllIngredients() {
        return ingredientRepository.findAll();
    }

    public Ingredient getIngredientById(Long id) {
        return ingredientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ingredient not found with id: " + id));
    }

    public List<Ingredient> searchIngredientsByName(String name) {
        return ingredientRepository.findByNameContainingIgnoreCase(name);
    }

    public Ingredient createIngredient(Ingredient ingredient) {
        if (ingredientRepository.existsByName(ingredient.getName())) {
            throw new RuntimeException("Ingredient with name '" + ingredient.getName() + "' already exists");
        }
        return ingredientRepository.save(ingredient);
    }

    public Ingredient updateIngredient(Long id, Ingredient updatedIngredient) {
        Ingredient existing = getIngredientById(id);
        
        // Verificar si el nuevo nombre ya existe (excepto para el mismo ingrediente)
        if (!existing.getName().equals(updatedIngredient.getName()) && 
            ingredientRepository.existsByName(updatedIngredient.getName())) {
            throw new RuntimeException("Ingredient with name '" + updatedIngredient.getName() + "' already exists");
        }
        
        existing.setName(updatedIngredient.getName());
        existing.setQuantity(updatedIngredient.getQuantity());
        
        // Actualizar el ingrediente
        Ingredient savedIngredient = ingredientRepository.save(existing);
        
        return savedIngredient;
    }

    public void deleteIngredient(Long id) {
        if (!ingredientRepository.existsById(id)) {
            throw new RuntimeException("Ingredient not found with id: " + id);
        }
        
        // Verificar si el ingrediente está siendo usado en menús
        List<Stock> stockEntries = stockRepository.findByIngredientId(id);
        if (!stockEntries.isEmpty()) {
            throw new RuntimeException("Cannot delete ingredient. It is being used in " + stockEntries.size() + " menu(s). Remove it from menus first.");
        }
        
        ingredientRepository.deleteById(id);
    }
}