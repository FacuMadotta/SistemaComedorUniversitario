package ar.uba.fi.ingsoft1.product_example.menu.stock;

import ar.uba.fi.ingsoft1.product_example.menu.ingredients.Ingredient;
import ar.uba.fi.ingsoft1.product_example.menu.ingredients.IngredientService;
import ar.uba.fi.ingsoft1.product_example.menu.menu.Menu;
import ar.uba.fi.ingsoft1.product_example.menu.menu.MenuService;
import org.springframework.stereotype.Service;

import ar.uba.fi.ingsoft1.product_example.common.exception.IngredientAlreadyAssociatedException;
import ar.uba.fi.ingsoft1.product_example.common.exception.NotRelationshipException;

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
    
    public Stock addIngredientToMenu(Long menuId, Long ingredientId, Long quantityNeeded) {
        Menu menu = menuService.getMenuById(menuId);
        Ingredient ingredient = ingredientService.getIngredientById(ingredientId);
        
        Optional<Stock> existingStock = getStockByMenuAndIngredient(menuId, ingredientId);
        if (existingStock.isPresent()) {
            throw new IngredientAlreadyAssociatedException(ingredientId, menuId);
        }

        Stock newStock = Stock.builder()
                .ingredient(ingredient)
                .menu(menu)
                .quantity(quantityNeeded)
                .build();
        return stockRepository.save(newStock);
    }

    public Stock updateRequiredQuantity(Long menuId, Long ingredientId, Long newQuantityNeeded) {
        Stock stock = getStockByMenuAndIngredient(menuId, ingredientId)
                .orElseThrow(() -> new NotRelationshipException(ingredientId, menuId));
        
        stock.setQuantity(newQuantityNeeded);
        return stockRepository.save(stock);
    }

    public void removeIngredientFromMenu(Long menuId, Long ingredientId) {
        Stock stock = getStockByMenuAndIngredient(menuId, ingredientId)
                .orElseThrow(() -> new NotRelationshipException(ingredientId, menuId));
        
        stockRepository.delete(stock);
    }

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