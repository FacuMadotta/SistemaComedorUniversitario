package ar.uba.fi.ingsoft1.product_example.menu;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalTime;

@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "menu_id", nullable = false)
    private Menu menu;

    @Column(nullable = false)
    private OrderStatus status = OrderStatus.ORDEN_TOMADA;

    @Column(nullable = false)
    private BigDecimal price;

    //reemplazar por relación cuando se cree la entidad Client
    @Column(name = "client_id", nullable = false)
    private Long clientId;

    private LocalTime timeAprox;

    @Column(nullable = false)
    private LocalTime timeOrdered = LocalTime.now();

    private LocalTime timeDelivered;

}
