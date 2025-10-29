package ar.uba.fi.ingsoft1.product_example.promotions;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PromotionConditionCreateDTO(

    @NotNull(message = "El id de la promoción es requerido")
    Long promotion_id,

    @NotBlank(message = "El tipo de condición es requerido")
    String condition_type,

    String condition_value,

    @NotBlank(message = "El operador es requerido")
    String operator,

    Integer amount,

    Integer week_day
){ }
