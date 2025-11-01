package ar.uba.fi.ingsoft1.product_example.promotions;

import java.util.List;

import org.springframework.stereotype.Service;

import ar.uba.fi.ingsoft1.product_example.promotions.enums.ConditionTypes;
import ar.uba.fi.ingsoft1.product_example.promotions.enums.Operator;
import ar.uba.fi.ingsoft1.product_example.promotions.enums.WeekDay;

@Service
public class PromotionConditionService {

    private final PromotionConditionRepository promotionConditionRepository;

    public PromotionConditionService(PromotionConditionRepository promotionConditionRepository) {
        this.promotionConditionRepository = promotionConditionRepository;
    }

    public void saveAllConditionsForPromotion(List<PromotionConditionCreateDTO> conditions, Promotion promotion) {

        for (PromotionConditionCreateDTO conditionDTO : conditions) {
            ConditionTypes conditionType = ConditionTypes.fromValue(conditionDTO.getCondition_type());
            Operator operator = Operator.fromValue(conditionDTO.getOperator());
            WeekDay weekDay = null;
            if (conditionDTO.getWeek_day() != null) {
                weekDay = WeekDay.fromValue(conditionDTO.getWeek_day());
            }

            PromotionCondition condition = PromotionCondition.builder()
                    .promotion(promotion)
                    .condition_type(conditionType)
                    .condition_value(conditionDTO.getCondition_value())
                    .amount(conditionDTO.getAmount())
                    .operator(operator)
                    .week_day(weekDay)
                    .build();
            promotionConditionRepository.save(condition);
        }
    }

    private List<PromotionCondition> getConditionsForPromotion(Promotion promotion) {
        return promotionConditionRepository.findByPromotionId(promotion.getId());
    }

    public boolean evaluateConditionsForPromotion(Promotion promotion, CartDTO cart) {
        List<PromotionCondition> conditions = getConditionsForPromotion(promotion);

        for (PromotionCondition condition : conditions) {
            if (!condition.evaluate(cart)) {
                return false;
            }
        }
        return true;
    }
}
