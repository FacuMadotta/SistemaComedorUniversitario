package ar.uba.fi.ingsoft1.product_example.user.validator;

public class JpegFormatExpression implements ImageFormatExpression {
    @Override
    public boolean interpret(byte[] bytes) {
        return bytes != null && bytes.length >= 2 &&
                bytes[0] == (byte) 0xFF &&
                bytes[1] == (byte) 0xD8;
    }
}
