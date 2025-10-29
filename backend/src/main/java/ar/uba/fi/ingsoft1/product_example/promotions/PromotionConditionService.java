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
            ConditionTypes conditionType = ConditionTypes.fromValue(conditionDTO.condition_type());
            Operator operator = Operator.fromValue(conditionDTO.operator());
            WeekDay weekDay = null;
            if (conditionDTO.week_day() != null) {
                weekDay = WeekDay.fromValue(conditionDTO.week_day());
            }

            PromotionCondition condition = PromotionCondition.builder()
                    .promotion(promotion)
                    .condition_type(conditionType)
                    .condition_value(conditionDTO.condition_value())
                    .amount(conditionDTO.amount())
                    .operator(operator)
                    .week_day(weekDay)
                    .build();
            promotionConditionRepository.save(condition);
        }
    }
}
