package ar.uba.fi.ingsoft1.product_example.config;

import ar.uba.fi.ingsoft1.product_example.common.exception.PromotionNotFoundException;
import ar.uba.fi.ingsoft1.product_example.promotions.exceptions.InvalidBenefitTypeException;
import ar.uba.fi.ingsoft1.product_example.promotions.exceptions.InvalidConditionTypeException;
import ar.uba.fi.ingsoft1.product_example.promotions.exceptions.InvalidOperatorException;
import ar.uba.fi.ingsoft1.product_example.promotions.exceptions.InvalidPromotionBenefitException;
import ar.uba.fi.ingsoft1.product_example.promotions.exceptions.InvalidWeekdayException;
import ar.uba.fi.ingsoft1.product_example.promotions.exceptions.PromotionAlreadyExists;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.InvalidConditionProductIdException;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.benefitExceptions.NotAmountPercentageException;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.benefitExceptions.NotFixedAmountException;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.benefitExceptions.NotFreeQuantityException;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.benefitExceptions.NotProductPercentageException;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.benefitExceptions.NotTargetCategoryException;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.benefitExceptions.NotTargetProductException;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.InvalidConditionCategoryValueException;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.conditionExceptions.NotAmountException;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.conditionExceptions.NotEvaluatorException;
import ar.uba.fi.ingsoft1.product_example.promotions.evaluators.conditionExceptions.NotWeekdayException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;

import java.util.Map;

@ControllerAdvice
public class GlobalPromotionExceptionHandler extends GlobalExceptionHandler {

    @ExceptionHandler(PromotionNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handlePromotionNotFoundException(
            PromotionNotFoundException ex, WebRequest request) {
        return makeResponseEntity(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(PromotionAlreadyExists.class)
    public ResponseEntity<Map<String, Object>> handlePromotionAlreadyExists(
            PromotionAlreadyExists ex, WebRequest request) {
        return makeResponseEntity(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(InvalidPromotionBenefitException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidPromotionBenefit(
            InvalidPromotionBenefitException ex, WebRequest request) {
        return makeResponseEntity(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler(InvalidBenefitTypeException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidBenefitType(
            InvalidBenefitTypeException ex, WebRequest request) {
        return makeResponseEntity(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler(InvalidWeekdayException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidWeekday(
            InvalidWeekdayException ex, WebRequest request) {
        return makeResponseEntity(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler({InvalidConditionTypeException.class, InvalidOperatorException.class})
    public ResponseEntity<Map<String, Object>> handleInvalidPromotionDomainExceptions(
            RuntimeException ex, WebRequest request) {
        return makeResponseEntity(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler({NotAmountException.class,
                        NotWeekdayException.class,
                        InvalidConditionCategoryValueException.class,
                        InvalidConditionProductIdException.class
                    })
    public ResponseEntity<Map<String, Object>> handleConditionEvaluatorExceptions(
            RuntimeException ex, WebRequest request) {
        return makeResponseEntity(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler({NotAmountPercentageException.class,
                        NotTargetProductException.class,
                        NotTargetCategoryException.class,
                        NotFreeQuantityException.class,
                        NotProductPercentageException.class,
                        NotFixedAmountException.class,
                        NotEvaluatorException.class
                    })
    public ResponseEntity<Map<String, Object>> handleBenefitEvaluatorExceptions(
            IllegalArgumentException ex, WebRequest request) {
        return makeResponseEntity(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }
}
