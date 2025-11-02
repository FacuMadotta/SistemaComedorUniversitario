package ar.uba.fi.ingsoft1.product_example.promotions;

import java.math.BigDecimal;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import ar.uba.fi.ingsoft1.product_example.menu.Menu;
import ar.uba.fi.ingsoft1.product_example.promotions.enums.BenefitType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity(name = "promotion_benefits")
@Getter
@Setter
@Table(name = "promotion_benefits")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PromotionBenefit {

    @Id
    @Setter(value = lombok.AccessLevel.NONE)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "promotion_id", nullable = false)
    private Promotion promotion;

    @Column(name = "benefit_type", nullable = false)
    @Enumerated(jakarta.persistence.EnumType.STRING)
    private BenefitType benefit_type;

    @Column(name = "value", nullable = false)
    @Min(value = 1, message = "El valor del beneficio no puede ser negativo")
    private Double value;

    @ManyToOne
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "target_product_id")
    private Menu target_product;

    @Column(name = "quantity")
    private Integer quantity; //Usado en promociones como 3x2 para stackear la promocion ante 6 unidades o mas.
}
