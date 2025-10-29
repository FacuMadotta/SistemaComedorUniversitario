package ar.uba.fi.ingsoft1.product_example.promotions;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PromotionBenefitCreateDTO(

    @NotNull(message = "El id de la promoción es requerido")
    Long promotion_id,

    @NotBlank(message = "El tipo de beneficio es requerido")
    String benefit_type,

    @NotNull(message = "El valor del beneficio es requerido")
    BigDecimal value,

    Long target_product_id,

    Integer quantity
){ }
