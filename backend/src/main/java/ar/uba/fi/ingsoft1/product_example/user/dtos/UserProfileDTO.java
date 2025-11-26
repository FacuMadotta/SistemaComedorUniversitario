package ar.uba.fi.ingsoft1.product_example.user.dtos;

import ar.uba.fi.ingsoft1.product_example.user.validator.ValidProfileImage;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Email;

public record UserProfileDTO(
    @Email(message = "El nombre de usuario debe ser un email válido") 
    String username,

    String role,

    String name,

    String surname,

    @Min(0)
    Integer age,

    String direction,

    @ValidProfileImage(maxSizeKB = 2048, message = "La imagen de perfil debe ser una imagen válida en formato PNG o JPEG y no debe superar los 512 KB")
    String profile_image
) {}
