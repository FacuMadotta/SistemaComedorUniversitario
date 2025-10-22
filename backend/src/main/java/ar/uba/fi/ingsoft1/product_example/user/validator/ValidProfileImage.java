package ar.uba.fi.ingsoft1.product_example.user.validator;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = ProfileImageValidator.class)
@Target({ ElementType.FIELD })
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidProfileImage {
    String message() default "Imagen de perfil inválida o demasiado grande";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};

    long maxSizeKB() default 100; // límite de tamaño por defecto (100 KB)
}
