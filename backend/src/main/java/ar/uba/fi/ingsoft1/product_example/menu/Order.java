package ar.uba.fi.ingsoft1.product_example.menu;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.HashMap;
import java.util.Map;
import java.time.ZonedDateTime;
import java.time.ZoneId;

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

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    private LocalDate dateOrdered;

    private LocalTime timeDelivered;

    private ZonedDateTime timeOrdered;
    
    private ZonedDateTime estimatedReadyTime;


    @PrePersist
    public void prePersist() {
        ZoneId appZone = ZoneId.of("America/Argentina/Buenos_Aires");
        ZonedDateTime nowInAppZone = ZonedDateTime.now(appZone);
        this.dateOrdered = nowInAppZone.toLocalDate();
        this.timeOrdered = ZonedDateTime.now(ZoneId.of("America/Argentina/Buenos_Aires"));
    }
}