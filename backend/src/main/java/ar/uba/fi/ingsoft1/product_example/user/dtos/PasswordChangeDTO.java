package ar.uba.fi.ingsoft1.product_example.user.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PasswordChangeDTO(
    @NotBlank(message = "Contraseña actual es requerida")
    String currentPassword,

    @NotBlank(message = "Nueva contraseña es requerida")
    @Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres")
    String newPassword,

    @NotBlank(message = "Repetir nueva contraseña es requerida")
    String newPasswordConfirm
) {}
