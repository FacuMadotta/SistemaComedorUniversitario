package ar.uba.fi.ingsoft1.product_example.user.validator;

public class PngFormatExpression implements ImageFormatExpression {
    @Override
    public boolean interpret(byte[] bytes) {
        return bytes != null && bytes.length >= 4 &&
                bytes[0] == (byte) 0x89 &&
                bytes[1] == 0x50 &&
                bytes[2] == 0x4E &&
                bytes[3] == 0x47;
    }
}
