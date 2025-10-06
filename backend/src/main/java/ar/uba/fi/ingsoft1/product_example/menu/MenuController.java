package ar.uba.fi.ingsoft1.product_example.menu;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/menus")
@CrossOrigin(origins = "*")
public class MenuController {

    private final MenuService menuService;

    public MenuController(MenuService menuService) {
        this.menuService = menuService;
    }

    // GET /api/menus -> devuelve todos los menús
    @GetMapping
    public List<Menu> getAllMenus() {
        return menuService.getAllMenus();
    }

    // GET /api/menus/{id} -> devuelve un menú específico
    @GetMapping("/{id}")
    public Menu getMenuById(@PathVariable Long id) {
        return menuService.getMenuById(id);
    }

    // GET /api.availabke -> devuelve los menús disponibles
    @GetMapping("/available")
    public List<Menu> getAvailableMenus() {
        return menuService.getAvailableMenus();
    }

}
