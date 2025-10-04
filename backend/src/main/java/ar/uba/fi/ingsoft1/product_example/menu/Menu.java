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
java.time.LocalTime

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Menu {

    @Id
    @GeneratedValue
    private Long id;

    @Column(nullable = false)
    private String name;

    private String description;

    @Column(nullable = false)
    private Long price;

    @Column(nullable = false)
    private boolean disponibility;

    @Column(nullable = false)
    private Time timeToCook;

    public Menu(String name, String description, Long price, boolean disponibility, Time timeToCook) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.disponibility = disponibility;
        this.timeToCook = timeToCook;
    }

    public boolean hasStock(){
        return this.disponibility;
    }
}
