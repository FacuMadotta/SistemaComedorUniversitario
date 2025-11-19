package ar.uba.fi.ingsoft1.product_example.user.validator;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JpegFormatExpressionTest {

    @Test
    void interpret_returnsTrue_whenStartsWithJpegMagicBytes() {
        ImageFormatExpression expr = new JpegFormatExpression();

        byte[] jpegHeader = new byte[] {(byte) 0xFF, (byte) 0xD8};

        assertThat(expr.interpret(jpegHeader)).isTrue();
    }

    @Test
    void interpret_returnsFalse_whenBytesAreNullOrTooShortOrWrong() {
        ImageFormatExpression expr = new JpegFormatExpression();

        assertThat(expr.interpret(null)).isFalse();
        assertThat(expr.interpret(new byte[]{})).isFalse();
        assertThat(expr.interpret(new byte[]{(byte) 0xFF})).isFalse();
        assertThat(expr.interpret(new byte[]{0x00, (byte) 0xD8})).isFalse();
    }
}
