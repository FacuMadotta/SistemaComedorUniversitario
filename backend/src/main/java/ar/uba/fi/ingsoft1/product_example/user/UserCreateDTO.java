package ar.uba.fi.ingsoft1.product_example.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import java.util.function.Function;

public record UserCreateDTO(
        @NotBlank
        @Email
            String username,
        @NotBlank
            String password,
        @NotBlank
            String name,
        @NotBlank
            String surname,
        @Min(value = 0)
        @Max(value = 120)
            int age,
        @NotBlank
            String direction,
        @NotBlank
            String role,
            String profile_image
) implements UserCredentials {
    public User asUser(Function<String, String> encryptPassword) {
        return new User(username,
                encryptPassword.apply(password),
                role,
                name,
                surname,
                age,
                direction,
                profile_image);
    }
}
