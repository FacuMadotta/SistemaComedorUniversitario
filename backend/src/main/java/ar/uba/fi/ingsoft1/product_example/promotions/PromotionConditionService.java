package ar.uba.fi.ingsoft1.product_example.promotions;

import java.util.List;

import ar.uba.fi.ingsoft1.product_example.promotions.dtos.CartDTO;
import ar.uba.fi.ingsoft1.product_example.promotions.dtos.PromotionConditionCreateDTO;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.ConditionEvaluator;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.ConditionEvaluatorFactory;
import org.springframework.stereotype.Service;

import ar.uba.fi.ingsoft1.product_example.promotions.enums.ConditionTypes;
import ar.uba.fi.ingsoft1.product_example.promotions.enums.Operator;
import ar.uba.fi.ingsoft1.product_example.promotions.enums.WeekDay;
import ar.uba.fi.ingsoft1.product_example.menu.menu.MenuRepository;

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
            PromotionCondition condition = createConditionEntity(conditionDTO, promotion);
            ConditionEvaluator evaluator = ConditionEvaluatorFactory.getEvaluator(condition.getCondition_type(), menuRepository);
            evaluator.verifyColumns(condition);

            promotionConditionRepository.save(condition);
        }
    }

    public void replaceConditionsForPromotion(List<PromotionConditionCreateDTO> conditions, Promotion promotion) {

        List<PromotionCondition> existing = getConditionsForPromotion(promotion);
        if (!existing.isEmpty()) {
            promotionConditionRepository.deleteAll(existing);
            promotionConditionRepository.flush();
        }

        if (conditions != null && !conditions.isEmpty()) {
            saveAllConditionsForPromotion(conditions, promotion);
        }
    }

    private List<PromotionCondition> getConditionsForPromotion(Promotion promotion) {
        return promotionConditionRepository.findByPromotionId(promotion.getId());
    }

    public java.util.List<Long> getProductIdsReferencedByConditions(Promotion promotion) {
        java.util.List<Long> ids = new java.util.ArrayList<>();
        java.util.List<PromotionCondition> conditions = getConditionsForPromotion(promotion);
        for (PromotionCondition c : conditions) {
            if (c.getCondition_type() == ar.uba.fi.ingsoft1.product_example.promotions.enums.ConditionTypes.MINIMUM_QUANTITY) {
                try {
                    Long productId = Long.parseLong(c.getCondition_value());
                    ids.add(productId);
                } catch (NumberFormatException ex) {
                    continue;
                }
            }
        }
        return ids;
    }

    public boolean evaluateConditionsForPromotion(Promotion promotion, CartDTO cart, String userEmail) {
        List<PromotionCondition> conditions = getConditionsForPromotion(promotion);

        for (PromotionCondition condition : conditions) {
            ConditionEvaluator evaluator = ConditionEvaluatorFactory.getEvaluator(condition.getCondition_type(), menuRepository);
            if (!evaluator.evaluate(condition, cart, userEmail)) {
                return false;
            }
        }
        return true;
    }

    private PromotionCondition createConditionEntity(PromotionConditionCreateDTO conditionDTO, Promotion promotion) {
        ConditionTypes conditionType = ConditionTypes.fromValue(conditionDTO.getCondition_type());

        Operator operator;
        switch (conditionType) {
            case SPECIFIC_DAY:
                operator = Operator.EQUALS;
                break;
            case MINIMUM_QUANTITY:
            case MINIMUM_AMOUNT:
            case CATEGORY_COUNT:
            case AFTER_HOURS:
                operator = Operator.GREATER_OR_EQUAL;
                break;
            default:
                operator = Operator.EQUALS;
        }
        WeekDay weekDay = null;
        if (conditionDTO.getWeek_day() != null) {
            weekDay = WeekDay.fromValue(conditionDTO.getWeek_day());
        }

        return PromotionCondition.builder()
                .promotion(promotion)
                .condition_type(conditionType)
                .condition_value(conditionDTO.getCondition_value())
                .amount(conditionDTO.getAmount())
                .operator(operator)
                .week_day(weekDay)
                .build();
    }

    public List<PromotionCondition> getConditionsByPromotionId(Long promotionId) {
        return promotionConditionRepository.findByPromotionId(promotionId);
    }
}
