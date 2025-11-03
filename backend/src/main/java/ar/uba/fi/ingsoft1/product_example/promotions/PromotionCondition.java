package ar.uba.fi.ingsoft1.product_example.promotions;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import ar.uba.fi.ingsoft1.product_example.promotions.enums.ConditionTypes;
import ar.uba.fi.ingsoft1.product_example.promotions.enums.Operator;
import ar.uba.fi.ingsoft1.product_example.promotions.enums.WeekDay;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity(name = "condiciones_promocion")
@Getter
@Setter
@Table(name = "condiciones_promocion")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PromotionCondition {

    @Id
    @Setter(value = lombok.AccessLevel.NONE)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "promotion_id", nullable = false)
    private Promotion promotion;

    @Column(name = "condition_type", nullable = false)
    @Enumerated(jakarta.persistence.EnumType.STRING)
    private ConditionTypes condition_type;

    @Column(name = "condition_value")
    private String condition_value;

    @Column(name = "operator", nullable = false)
    @Enumerated(jakarta.persistence.EnumType.STRING)
    private Operator operator;

    @Column(name = "amount")
    @Min(value = 1, message = "Amount must be at least 1")
    private Integer amount;

    @Column(name = "week_day")
    @Enumerated(jakarta.persistence.EnumType.STRING)
    private WeekDay week_day;


    public boolean evaluate(CartDTO cart) {
        ConditionEvaluator evaluator = ConditionEvaluatorFactory.getEvaluator(this.condition_type);
        return evaluator.evaluate(this, cart);
    }
}
