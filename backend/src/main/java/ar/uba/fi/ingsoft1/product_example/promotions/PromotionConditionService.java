package ar.uba.fi.ingsoft1.product_example.promotions;

import java.util.List;

import org.springframework.stereotype.Service;

import ar.uba.fi.ingsoft1.product_example.promotions.enums.ConditionTypes;
import ar.uba.fi.ingsoft1.product_example.promotions.enums.Operator;
import ar.uba.fi.ingsoft1.product_example.promotions.enums.WeekDay;
import ar.uba.fi.ingsoft1.product_example.menu.MenuRepository;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.InvalidConditionProductIdException;
import jakarta.transaction.Transactional;

@Service
public class PromotionConditionService {

    private final PromotionConditionRepository promotionConditionRepository;
    private final MenuRepository menuRepository;

    public PromotionConditionService(PromotionConditionRepository promotionConditionRepository, MenuRepository menuRepository) {
        this.promotionConditionRepository = promotionConditionRepository;
        this.menuRepository = menuRepository;
    }

    public void saveAllConditionsForPromotion(List<PromotionConditionCreateDTO> conditions, Promotion promotion) {

        for (PromotionConditionCreateDTO conditionDTO : conditions) {
            ConditionTypes conditionType = ConditionTypes.fromValue(conditionDTO.getCondition_type());

            Operator operator;
            switch (conditionType) {
                case SPECIFIC_DAY:
                    operator = Operator.EQUALS;
                    break;
                case MINIMUM_QUANTITY:
                case MINIMUM_AMOUNT:
                case CATEGORY_COUNT:
                    operator = Operator.GREATER_OR_EQUAL;
                    break;
                default:
                    operator = Operator.EQUALS;
            }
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

            ConditionEvaluator evaluator = ConditionEvaluatorFactory.getEvaluator(conditionType, menuRepository);
            evaluator.verifyColumns(condition);

            if (conditionType == ConditionTypes.MINIMUM_QUANTITY) {
                Long productId = Long.parseLong(condition.getCondition_value());
                if (!menuRepository.existsById(productId)) {
                    throw new InvalidConditionProductIdException(condition.getCondition_value());
                }
            }
            promotionConditionRepository.save(condition);
        }
    }

    public void replaceConditionsForPromotion(List<PromotionConditionCreateDTO> conditions, Promotion promotion) {
        // delete existing
        List<PromotionCondition> existing = getConditionsForPromotion(promotion);
        if (!existing.isEmpty()) {
            promotionConditionRepository.deleteAll(existing);
        }

        // if caller provided a non-null list, save new ones (empty list means clear)
        if (conditions != null && !conditions.isEmpty()) {
            saveAllConditionsForPromotion(conditions, promotion);
        }
    }

    private List<PromotionCondition> getConditionsForPromotion(Promotion promotion) {
        return promotionConditionRepository.findByPromotionId(promotion.getId());
    }

    public boolean evaluateConditionsForPromotion(Promotion promotion, CartDTO cart) {
        List<PromotionCondition> conditions = getConditionsForPromotion(promotion);

        for (PromotionCondition condition : conditions) {
            ConditionEvaluator evaluator = ConditionEvaluatorFactory.getEvaluator(condition.getCondition_type(), menuRepository);
            if (!evaluator.evaluate(condition, cart)) {
                return false;
            }
        }
        return true;
    }
}
