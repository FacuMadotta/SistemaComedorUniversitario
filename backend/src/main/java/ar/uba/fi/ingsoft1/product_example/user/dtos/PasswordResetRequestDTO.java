// PasswordResetRequestDTO.java
package ar.uba.fi.ingsoft1.product_example.user.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record PasswordResetRequestDTO(
    @NotBlank(message = "Email es requerido")
    @Email(message = "Email debe tener formato válido")
    String email
) {}