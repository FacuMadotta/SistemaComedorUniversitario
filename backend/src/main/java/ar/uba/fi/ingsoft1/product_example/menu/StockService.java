package ar.uba.fi.ingsoft1.product_example.menu;

import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class StockService {
    
    private final StockRepository stockRepository;
    private final MenuService menuService;
    private final IngredientService ingredientService;

    public StockService(StockRepository stockRepository, MenuService menuService, IngredientService ingredientService) {
        this.stockRepository = stockRepository;
        this.menuService = menuService;
        this.ingredientService = ingredientService;
    }
    
    public List<Stock> getAllStock() {
        return stockRepository.findAll();
    }

    public List<Stock> getStockByMenuId(Long menuId) {
        return stockRepository.findByMenuId(menuId);
    }

    public List<Stock> getStockByIngredientId(Long ingredientId) {
        return stockRepository.findByIngredientId(ingredientId);
    }

    public List<Stock> getLowStockItems(Long threshold) {
        return stockRepository.findLowStockItems(threshold != null ? threshold : 10L);
    }

    public Optional<Stock> getStockByMenuAndIngredient(Long menuId, Long ingredientId) {
        return stockRepository.findByMenuIdAndIngredientId(menuId, ingredientId);
    }
    
    /**
     * Agregar un ingrediente a un menú con la cantidad necesaria para prepararlo
     */
    public Stock addIngredientToMenu(Long menuId, Long ingredientId, Long quantityNeeded) {
        Menu menu = menuService.getMenuById(menuId);
        Ingredient ingredient = ingredientService.getIngredientById(ingredientId);
        
        // Verificar si ya existe la relación
        Optional<Stock> existingStock = getStockByMenuAndIngredient(menuId, ingredientId);
        if (existingStock.isPresent()) {
            throw new RuntimeException("El ingrediente ya está asociado a este menú. Use actualizar cantidad.");
        }
        
        Stock newStock = new Stock(ingredient, menu, quantityNeeded);
        return stockRepository.save(newStock);
    }

    /**
     * Actualizar la cantidad necesaria de un ingrediente para un menú
     */
    public Stock updateRequiredQuantity(Long menuId, Long ingredientId, Long newQuantityNeeded) {
        Stock stock = getStockByMenuAndIngredient(menuId, ingredientId)
                .orElseThrow(() -> new RuntimeException("No se encontró la relación menú-ingrediente"));
        
        stock.setQuantity(newQuantityNeeded);
        return stockRepository.save(stock);
    }

    /**
     * Remover un ingrediente de un menú
     */
    public void removeIngredientFromMenu(Long menuId, Long ingredientId) {
        Stock stock = getStockByMenuAndIngredient(menuId, ingredientId)
                .orElseThrow(() -> new RuntimeException("No se encontró la relación menú-ingrediente"));
        
        stockRepository.delete(stock);
    }

    /**
     * Verificar si hay suficientes ingredientes para preparar un menú
     */
    public boolean canPrepareMenu(Long menuId, Integer portions) {
        List<Stock> requiredIngredients = getStockByMenuId(menuId);
        
        for (Stock stock : requiredIngredients) {
            Long requiredQuantity = stock.getQuantity() * portions;
            Long availableQuantity = stock.getIngredient().getQuantity();
            
            if (availableQuantity < requiredQuantity) {
                return false;
            }
        }
        return true;
    }
}