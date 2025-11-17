package ar.uba.fi.ingsoft1.product_example.user.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Base64;

public class ProfileImageValidator implements ConstraintValidator<ValidProfileImage, String> {

    private long maxBytes;

    @Override
    public void initialize(ValidProfileImage constraintAnnotation) {
        this.maxBytes = constraintAnnotation.maxSizeKB() * 1024;
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.trim().isEmpty()) {
            return true;
        }

        try {
            // Manejo de prefijos tipo data:image/png;base64,
            String base64Data = value.contains(",") ? value.split(",", 2)[1] : value;

            byte[] decodedBytes = Base64.getDecoder().decode(base64Data);

            if (decodedBytes.length > maxBytes) {
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate("La imagen excede el tamaño máximo permitido de " + (maxBytes / 1024) + " KB")
                       .addConstraintViolation();
                return false;
            }

            if (!isSupportedFormat(decodedBytes)) {
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate("Formato de imagen no soportado (solo PNG o JPEG)")
                       .addConstraintViolation();
                return false;
            }

            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private boolean isSupportedFormat(byte[] bytes) {

        ImageFormatExpression pngExpression = new PngFormatExpression();
        ImageFormatExpression jpegExpression = new JpegFormatExpression();
        ImageFormatExpression svgExpression = new SvgFormatExpression();

        return pngExpression.interpret(bytes) || jpegExpression.interpret(bytes) || svgExpression.interpret(bytes);
    }

}
