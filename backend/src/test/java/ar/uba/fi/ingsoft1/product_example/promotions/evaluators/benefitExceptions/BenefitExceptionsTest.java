package ar.uba.fi.ingsoft1.product_example.promotions.evaluators.benefitExceptions;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BenefitExceptionsTest {

    @Test
    void notAmountPercentageMessageContainsPrefix() {
        var ex = new NotAmountPercentageException("detalle");
        assertTrue(ex.getMessage().contains("Beneficio de porcentaje de monto inválido:"));
        assertTrue(ex.getMessage().contains("detalle"));
    }

    @Test
    void notEvaluatorMessageContainsPrefix() {
        var ex = new NotEvaluatorException("tipoX");
        assertTrue(ex.getMessage().contains("Tipo de beneficio inválido:"));
    }

    @Test
    void notFixedAmountMessageContainsPrefix() {
        var ex = new NotFixedAmountException("monto");
        assertTrue(ex.getMessage().contains("Beneficio de monto fijo inválido:"));
    }

    @Test
    void notFreeQuantityMessageContainsPrefix() {
        var ex = new NotFreeQuantityException("cant");
        assertTrue(ex.getMessage().contains("Cantidad gratuita inválida en beneficio:"));
    }

    @Test
    void notProductPercentageMessageContainsPrefix() {
        var ex = new NotProductPercentageException("producto 12");
        assertTrue(ex.getMessage().contains("Beneficio de porcentaje de producto inválido:"));
    }

    @Test
    void notTargetProductMessageContainsPrefix() {
        var ex = new NotTargetProductException("producto objetivo inválido");
        assertTrue(ex.getMessage().contains("Producto objetivo inválido en el beneficio:"));
    }

    @Test
    void notTargetCategoryMessageContainsPrefix() {
        var ex = new NotTargetCategoryException("categoría inválida");
        assertTrue(ex.getMessage().contains("Categoría objetivo inválida en el beneficio :"));
    }
}
