package ar.uba.fi.ingsoft1.product_example.user.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UserDataDTO(
        @NotNull Long id,
        @NotBlank String username,
        @NotBlank String name,
        @NotBlank String surname,
        @NotBlank String role
) {}