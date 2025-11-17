package ar.uba.fi.ingsoft1.product_example.user.validator;

import java.nio.charset.StandardCharsets;

public class SvgFormatExpression implements ImageFormatExpression {
    @Override
    public boolean interpret(byte[] bytes) {
        if (bytes == null || bytes.length == 0) return false;
        String content = new String(bytes, StandardCharsets.UTF_8).trim();
        return content.startsWith("<svg") || content.contains("<svg");
    }
}
