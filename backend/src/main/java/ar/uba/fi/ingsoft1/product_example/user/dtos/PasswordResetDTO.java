// PasswordResetDTO.java
package ar.uba.fi.ingsoft1.product_example.user.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PasswordResetDTO(
    @NotBlank(message = "Token es requerido")
    String token,
    
    @NotBlank(message = "Nueva contraseña es requerida")
    @Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres")
    String newPassword
) {}