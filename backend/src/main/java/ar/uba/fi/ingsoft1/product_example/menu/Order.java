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
import java.time.LocalTime;
import Menu;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order {

    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne
    @JoinColumn(name = "menu_id", nullable = false)
    private Menu menu;

    @Column(nullable = false)
    private String status = "Orden Tomada"; // Orden Tomada / Preparando / Para Retirar / Entregado

    @Column(nullable = false)
    private Long price;

    @Column(nullable = false)
    private Long id_client; // Falta hacer el Client para hacer  @JoinColumn(name = "client_id", nullable = false)

    private Time timeAprox;

    @Column(nullable = false)
    private Time timeOrdered;

    private Time timeDelivered;

    public Order(Long id_menu, Long id_client) {
        this.id_menu = id_menu;
        this.id_client = id_client;
    }
}
