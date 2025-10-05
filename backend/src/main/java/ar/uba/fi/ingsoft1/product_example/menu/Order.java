package ar.uba.fi.ingsoft1.product_example.menu;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalTime;

@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "menu_id", nullable = false)
    private Menu menu;

    @Column(nullable = false)
    private String status = "Orden Tomada"; // Orden Tomada / Preparando / Para Retirar / Entregado

    @Column(nullable = false)
    private BigDecimal price;

    //reemplazar por relación cuando se cree la entidad Client
    @Column(name = "client_id", nullable = false)
    private Long clientId;

    private LocalTime timeAprox;

    @Column(nullable = false)
    private LocalTime timeOrdered = LocalTime.now();

    private LocalTime timeDelivered;

    public Order(Menu menu, Long clientId) {
        this.menu = menu;
        this.clientId = clientId;
        this.timeOrdered = LocalTime.now();
    }
}
