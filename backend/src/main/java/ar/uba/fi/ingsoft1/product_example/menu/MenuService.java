package ar.uba.fi.ingsoft1.product_example.menu;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class MenuService {
    private final MenuRepository menuRepository;
    private final StockRepository stockRepository;

    public MenuService(MenuRepository menuRepository, StockRepository stockRepository) {
        this.menuRepository = menuRepository;
        this.stockRepository = stockRepository;
    }

    public List<Menu> getAllMenus() {
        return menuRepository.findAll();
    }

    public Menu getMenuById(Long id) {
        return menuRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Menu not found with id " + id));
    }

    public List<Menu> getAvailableMenus() {
        return menuRepository.findByDisponibilityTrue();
    }

    public Menu createMenu(Menu menu) {
        Menu savedMenu = menuRepository.save(menu);
        return savedMenu;
    }

    public Menu updateMenu(Long id, Menu updatedMenu) {
        Menu existing = getMenuById(id);
        existing.setName(updatedMenu.getName());
        existing.setDescription(updatedMenu.getDescription());
        existing.setPrice(updatedMenu.getPrice());
        existing.setDisponibility(updatedMenu.isDisponibility());
        
        Menu savedMenu = menuRepository.save(existing);
        
        return savedMenu;
    }

    public void deleteMenu(Long id) {
        if (!menuRepository.existsById(id)) {
            throw new RuntimeException("Menu not found with id: " + id);
        }
        
        // elimina todas las relaciones de stock para este menú
        List<Stock> stockEntries = stockRepository.findByMenuId(id);
        if (!stockEntries.isEmpty()) {
            stockRepository.deleteAll(stockEntries);
        }
        
        // eliminar el menú de la tabla menus
        menuRepository.deleteById(id);
    }
}
