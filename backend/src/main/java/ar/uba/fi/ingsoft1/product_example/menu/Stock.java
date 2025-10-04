package ar.uba.fi.ingsoft1.product_example.products;

import ar.uba.fi.ingsoft1.product_example.brands.Brand;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.persistence.Column;
import Menu;
import Ingredient;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Stock {
    @ManyToOne
    @JoinColumn(name = "ingredient_id", nullable = false)
    private Ingredient ingredient;

    @ManyToOne
    @JoinColumn(name = "menu_id", nullable = false)
    private Menu menu;

    @Column(nullable = false)
    private Long quantity;

    public Stock(Long id_ingredient, Long id_menu, Long quantity) {
        this.id_ingredient = id_ingredient;
        this.id_menu = id_menu;
        this.quantity = quantity;
    }
}
