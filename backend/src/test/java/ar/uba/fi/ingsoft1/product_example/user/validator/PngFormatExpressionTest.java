package ar.uba.fi.ingsoft1.product_example.user.validator;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PngFormatExpressionTest {

    @Test
    void interpret_returnsTrue_whenStartsWithPngMagicBytes() {
        ImageFormatExpression expr = new PngFormatExpression();

        byte[] pngHeader = new byte[] {
                (byte) 0x89,
                0x50,
                0x4E,
                0x47
        };

        assertThat(expr.interpret(pngHeader)).isTrue();
    }

    @Test
    void interpret_returnsFalse_whenBytesAreNullOrTooShortOrWrong() {
        ImageFormatExpression expr = new PngFormatExpression();

        assertThat(expr.interpret(null)).isFalse();
        assertThat(expr.interpret(new byte[]{})).isFalse();
        assertThat(expr.interpret(new byte[]{(byte) 0x89})).isFalse();
        assertThat(expr.interpret(new byte[]{0x00, 0x50, 0x4E, 0x47})).isFalse();
    }
}
