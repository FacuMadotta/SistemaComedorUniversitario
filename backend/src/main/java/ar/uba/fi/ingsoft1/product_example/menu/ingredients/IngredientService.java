package ar.uba.fi.ingsoft1.product_example.menu.ingredients;

import ar.uba.fi.ingsoft1.product_example.menu.stock.Stock;
import ar.uba.fi.ingsoft1.product_example.menu.stock.StockRepository;
import org.springframework.stereotype.Service;

import ar.uba.fi.ingsoft1.product_example.common.exception.IngredientAlreadyExistsException;
import ar.uba.fi.ingsoft1.product_example.common.exception.IngredientNotFoundException;
import ar.uba.fi.ingsoft1.product_example.common.exception.IngredientUsedInMenuException;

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
                .orElseThrow(() -> new IngredientNotFoundException(id));
    }

    public List<Ingredient> searchIngredientsByName(String name) {
        return ingredientRepository.findByNameContainingIgnoreCase(name);
    }

    public Ingredient createIngredient(Ingredient ingredient) {
        if (ingredientRepository.existsByName(ingredient.getName())) {
            throw new IngredientAlreadyExistsException(ingredient.getName());
        }
        return ingredientRepository.save(ingredient);
    }

    public Ingredient updateIngredient(Long id, Ingredient updatedIngredient) {
        Ingredient existing = getIngredientById(id);
        
        if (!existing.getName().equals(updatedIngredient.getName()) && 
            ingredientRepository.existsByName(updatedIngredient.getName())) {
            throw new IngredientAlreadyExistsException(updatedIngredient.getName());
        }
        
        existing.setName(updatedIngredient.getName());
        existing.setQuantity(updatedIngredient.getQuantity());
        
        Ingredient savedIngredient = ingredientRepository.save(existing);
        
        return savedIngredient;
    }

    public void deleteIngredient(Long id) {
        if (!ingredientRepository.existsById(id)) {
            throw new IngredientNotFoundException(id);
        }
        
        List<Stock> stockEntries = stockRepository.findByIngredientId(id);
        if (!stockEntries.isEmpty()) {
            throw new IngredientUsedInMenuException(id, stockEntries.size());
        }
        
        ingredientRepository.deleteById(id);
    }
}