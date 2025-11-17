package ar.uba.fi.ingsoft1.product_example.user.validator;

public interface ImageFormatExpression {
    boolean interpret(byte[] bytes);
}
