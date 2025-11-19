package ar.uba.fi.ingsoft1.product_example.menu.stock;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StockRepository extends JpaRepository<Stock, Long> {
    
    List<Stock> findByMenuId(Long menuId);
    
    List<Stock> findByIngredientId(Long ingredientId);
    
    Optional<Stock> findByMenuIdAndIngredientId(Long menuId, Long ingredientId);
    
    @Query("SELECT s FROM Stock s WHERE s.quantity < :threshold")
    List<Stock> findLowStockItems(@Param("threshold") Long threshold);
    
}