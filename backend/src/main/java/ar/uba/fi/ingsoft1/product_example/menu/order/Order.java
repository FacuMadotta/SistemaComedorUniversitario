package ar.uba.fi.ingsoft1.product_example.menu.order;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.HashMap;
import java.util.Map;

import ar.uba.fi.ingsoft1.product_example.menu.order.enums.PaymentMethod;

@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long price;

    @Column(name = "client_id", nullable = false)
    private Long clientId;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "order_menu_quantities", joinColumns = @JoinColumn(name = "order_id"))
    @MapKeyColumn(name = "menu_id")
    @Column(name = "quantity")
    private Map<Long, Integer> menuQuantities = new HashMap<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "order_menu_names", joinColumns = @JoinColumn(name = "order_id"))
    @MapKeyColumn(name = "menu_id")
    @Column(name = "menu_name")
    private Map<Long, String> menuNames = new HashMap<>();

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    private ZonedDateTime timeDelivered;

    private ZonedDateTime timeOrdered;
    
    private ZonedDateTime estimatedReadyTime;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentMethod paymentMethod;


    @PrePersist
    public void prePersist() {
        this.timeOrdered = ZonedDateTime.now(ZoneId.of("America/Argentina/Buenos_Aires"));
    }
}