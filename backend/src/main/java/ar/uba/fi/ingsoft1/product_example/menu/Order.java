package ar.uba.fi.ingsoft1.product_example.menu;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalTime;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.HashMap;
import java.util.Map;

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

    private LocalTime timeAprox;

    private LocalTime timeOrdered;

    private LocalDate dateOrdered;

    private LocalTime timeDelivered;

    @PrePersist
    public void prePersist() {
        ZoneId appZone = ZoneId.of("America/Argentina/Buenos_Aires");
        ZonedDateTime nowInAppZone = ZonedDateTime.now(appZone);
        this.timeOrdered = nowInAppZone.toLocalTime();
        this.dateOrdered = nowInAppZone.toLocalDate();
    }
}