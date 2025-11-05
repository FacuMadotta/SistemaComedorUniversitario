package ar.uba.fi.ingsoft1.product_example.menu;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Builder;

import java.util.HashSet;
import java.util.Set;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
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
    @Builder.Default
    private Integer estimatedTime = 15;

    @Column(nullable = true)
    @Size(min = 1, message = "La categoría no puede estar vacía")
    private String category;

    @OneToMany(mappedBy = "menu", cascade = CascadeType.ALL, fetch = jakarta.persistence.FetchType.LAZY)
    @Builder.Default
    private List<Stock> stockItems = new java.util.ArrayList<>();

    public boolean hasStock(){
        return this.disponibility;
    }
} 
