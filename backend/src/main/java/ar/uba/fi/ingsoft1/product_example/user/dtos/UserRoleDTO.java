package ar.uba.fi.ingsoft1.product_example.user.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UserRoleDTO(
        @NotNull Long userId,
        @NotBlank String role
) {}

