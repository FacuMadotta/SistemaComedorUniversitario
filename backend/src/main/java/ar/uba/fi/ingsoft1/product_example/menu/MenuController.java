package ar.uba.fi.ingsoft1.product_example.menu;

import org.springframework.http.ResponseEntity;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.DeleteMapping;
import java.util.List;
import org.springframework.web.bind.annotation.PutMapping;

@RestController
@RequestMapping("/menu")
@CrossOrigin(origins = "*")
public class MenuController {

    private final MenuService menuService;
    private final MenuIngredientService menuIngredientService;

    public MenuController(MenuService menuService, MenuIngredientService menuIngredientService) {
        this.menuService = menuService;
        this.menuIngredientService = menuIngredientService;
    }

    @GetMapping
    @Operation(summary = "Get all menus")
    public List<MenuListDTO> getAllMenus() {
        return menuService.getAllMenus().stream()
            .map(MenuListDTO::fromEntity)
            .collect(java.util.stream.Collectors.toList());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get menu by ID")
    public MenuListDTO getMenuById(@PathVariable Long id) {
        return MenuListDTO.fromEntity(menuService.getMenuById(id));
    }

    @GetMapping("/available")
    @Operation(summary = "Get available menus")
    public List<MenuListDTO> getAvailableMenus() {
        return menuService.getAvailableMenus().stream()
            .map(MenuListDTO::fromEntity)
            .collect(java.util.stream.Collectors.toList());
    }

    @PostMapping
    @Operation(summary = "Create a new menu")
    public Menu createMenu(@RequestBody Menu menu) {
        return menuService.createMenu(menu);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing menu")
    public Menu updateMenu(@PathVariable Long id, @RequestBody Menu updatedMenu) {
        return menuService.updateMenu(id, updatedMenu);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a menu by ID")
    public void deleteMenu(@PathVariable Long id) {
        menuService.deleteMenu(id);
    }

    @PostMapping("/with-ingredients")
    @Operation(summary = "Create a new menu with ingredients")
    @ResponseStatus(HttpStatus.CREATED)
    public MenuWithIngredientsResponse createMenuWithIngredients(@RequestBody CreateMenuWithIngredientsRequest request) {

        return menuIngredientService.createMenuWithIngredients(request);
    }


}
