package ar.uba.fi.ingsoft1.product_example.promotions.dtos;

import java.time.LocalDate;
import java.util.List;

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
public class PromotionUpdateDTO {

    @Size(min = 1, message = "El nombre no puede estar vacío")
    private String name;
    private String description;
    private LocalDate start_date;
    private LocalDate end_date;
    private Boolean active;

    private List<PromotionConditionCreateDTO> conditions;

    private PromotionBenefitCreateDTO benefits;
}
