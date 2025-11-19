package ar.uba.fi.ingsoft1.product_example.user.validator;

import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;

import java.lang.annotation.Annotation;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class ProfileImageValidatorTest {

    private ProfileImageValidator createValidator(long maxSizeKb) {
        ProfileImageValidator validator = new ProfileImageValidator();

        ValidProfileImage annotation = new ValidProfileImage() {
            @Override
            public Class<? extends Annotation> annotationType() {
                return ValidProfileImage.class;
            }

            @Override
            public String message() {
                return "msg";
            }

            @Override
            public Class<?>[] groups() {
                return new Class[0];
            }

            @Override
            public Class<? extends Payload>[] payload() {
                return new Class[0];
            }

            @Override
            public long maxSizeKB() {
                return maxSizeKb;
            }
        };

        validator.initialize(annotation);
        return validator;
    }

   private final ConstraintValidatorContext context =
            mock(ConstraintValidatorContext.class, RETURNS_DEEP_STUBS);

    @Test
    void isValid_returnsFalse_whenImageExceedsMaxSize() {
        ProfileImageValidator validator = createValidator(1);
        byte[] bigImage = new byte[2048];
        String base64 = Base64.getEncoder().encodeToString(bigImage);

        boolean result = validator.isValid(base64, context);

        assertThat(result).isFalse();
    }

    @Test
    void isValid_returnsFalse_forUnsupportedFormat() {
        ProfileImageValidator validator = createValidator(1);
        byte[] randomBytes = new byte[] { 0x00, 0x01, 0x02, 0x03 };
        String base64 = Base64.getEncoder().encodeToString(randomBytes);

        boolean result = validator.isValid(base64, context);

        assertThat(result).isFalse();
    }
}
