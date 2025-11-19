package ar.uba.fi.ingsoft1.product_example.menu.dtos;

import java.util.List;
import java.util.stream.Collectors;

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
public class MenuListDTO {
    private Long id;
    private String name;
    private String description;
    private Long price;
    private boolean disponibility;
    private Integer estimatedTime;
    private String category;
    private List<StockItemDTO> stockItems;
    
    public static MenuListDTO fromEntity(Menu menu) {
        List<StockItemDTO> stockItems = menu.getStockItems() != null 
            ? menu.getStockItems().stream()
                .map(StockItemDTO::fromEntity)
                .collect(Collectors.toList())
            : List.of();
            
        return MenuListDTO.builder()
            .id(menu.getId())
            .name(menu.getName())
            .description(menu.getDescription())
            .price(menu.getPrice())
            .disponibility(menu.isDisponibility())
            .category(menu.getCategory())
            .stockItems(stockItems)
            .estimatedTime(menu.getEstimatedTime())
            .build();
    }
}