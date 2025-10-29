package ar.uba.fi.ingsoft1.product_example.promotions;

import java.time.LocalDate;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
public record PromotionCreateDTO (

    @NotBlank(message = "El nombre de la promoción no puede estar vacío")
    String name,

    @NotBlank(message = "La descripción de la promoción no puede estar vacía")
    String description,

    @NotNull(message = "La fecha de inicio de la promoción no puede estar vacía")
    LocalDate start_date,

    @NotNull(message = "La fecha de fin de la promoción no puede estar vacía")
    LocalDate end_date,

    @NotNull(message = "El estado de la promoción no puede estar vacío")
    boolean active,

    List<PromotionConditionCreateDTO> conditions,

    PromotionBenefitCreateDTO benefits
) {}
