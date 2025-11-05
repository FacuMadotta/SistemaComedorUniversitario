package ar.uba.fi.ingsoft1.product_example.promotions;

import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PromotionCreateDTO {

    @NotBlank(message = "El nombre de la promoción no puede estar vacío")
    @Size(max = 50, message = "El nombre de la promoción no puede exceder los 50 caracteres")
    private String name;

    @NotBlank(message = "La descripción de la promoción no puede estar vacía")
    @Size(max = 100, message = "La descripción de la promoción no puede exceder los 100 caracteres")
    private String description;

    @NotNull(message = "La fecha de inicio de la promoción no puede estar vacía")
    private LocalDate start_date;

    @NotNull(message = "La fecha de fin de la promoción no puede estar vacía")
    private LocalDate end_date;

    @NotNull(message = "El estado de la promoción no puede estar vacío")
    @JsonProperty("active")
    private boolean active;

    private List<PromotionConditionCreateDTO> conditions; //Sin Condicion es usado para descuentos en todas las compras.

    @NotNull(message = "Los beneficios de la promoción no pueden estar vacíos")
    private PromotionBenefitCreateDTO benefits;

}
