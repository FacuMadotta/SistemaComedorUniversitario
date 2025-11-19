package ar.uba.fi.ingsoft1.product_example.user.validator;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class SvgFormatExpressionTest {

    @Test
    void interpret_returnsTrue_whenContentContainsSvgTag() {
        ImageFormatExpression expr = new SvgFormatExpression();

        String svg = "<svg width=\"10\" height=\"10\"></svg>";
        byte[] bytes = svg.getBytes(StandardCharsets.UTF_8);

        assertThat(expr.interpret(bytes)).isTrue();
    }

    @Test
    void interpret_returnsFalse_whenBytesAreNullEmptyOrWithoutSvg() {
        ImageFormatExpression expr = new SvgFormatExpression();

        assertThat(expr.interpret(null)).isFalse();
        assertThat(expr.interpret(new byte[]{})).isFalse();

        String notSvg = "<html><body>hola</body></html>";
        assertThat(expr.interpret(notSvg.getBytes(StandardCharsets.UTF_8))).isFalse();
    }
}
