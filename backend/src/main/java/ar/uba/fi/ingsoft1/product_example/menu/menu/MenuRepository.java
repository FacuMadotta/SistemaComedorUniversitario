package ar.uba.fi.ingsoft1.product_example.menu.menu;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface MenuRepository extends JpaRepository<Menu, Long> {
    List<Menu> findByDisponibilityTrue();
    
    boolean existsByName(String name);
    
    @Query("SELECT DISTINCT m FROM Menu m LEFT JOIN FETCH m.stockItems s LEFT JOIN FETCH s.ingredient")
    List<Menu> findAllWithIngredients();
    
    @Query("SELECT DISTINCT m FROM Menu m LEFT JOIN FETCH m.stockItems s LEFT JOIN FETCH s.ingredient WHERE m.disponibility = true")
    List<Menu> findByDisponibilityTrueWithIngredients();
    
    @Query("SELECT DISTINCT m FROM Menu m LEFT JOIN FETCH m.stockItems s LEFT JOIN FETCH s.ingredient WHERE s.ingredient.id = :ingredientId")
    List<Menu> findMenusByIngredientId(@Param("ingredientId") Long ingredientId);
}
