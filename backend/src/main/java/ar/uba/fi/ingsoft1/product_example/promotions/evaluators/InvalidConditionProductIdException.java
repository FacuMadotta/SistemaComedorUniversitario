package ar.uba.fi.ingsoft1.product_example.promotions.evaluators;

public class InvalidConditionProductIdException extends IllegalArgumentException {
    public InvalidConditionProductIdException(String value) {
        super("ID de producto de la condición inválido: " + value);
    }
    
}
