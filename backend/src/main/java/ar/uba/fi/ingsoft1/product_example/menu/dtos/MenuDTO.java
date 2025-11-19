package ar.uba.fi.ingsoft1.product_example.menu.dtos;

import ar.uba.fi.ingsoft1.product_example.menu.menu.Menu;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MenuDTO {
    private Long id;
    private String name;
    private String description;
    private Long price;
    private Integer estimatedTime;
    private boolean disponibility;
    private String category;
    
    public static MenuDTO fromEntity(Menu menu) {
        return MenuDTO.builder()
            .id(menu.getId())
            .name(menu.getName())
            .description(menu.getDescription())
            .price(menu.getPrice())
            .disponibility(menu.isDisponibility())
            .estimatedTime(menu.getEstimatedTime())
            .category(menu.getCategory())
            .build();
    }
}