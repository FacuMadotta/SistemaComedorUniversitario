package ar.uba.fi.ingsoft1.product_example.menu;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class MenuService {
    private final MenuRepository menuRepository;

    public MenuService(MenuRepository menuRepository) {
        this.menuRepository = menuRepository;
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
        return menuRepository.save(menu);
    }

    public Menu updateMenu(Long id, Menu updatedMenu) {
        Menu existing = getMenuById(id);
        existing.setName(updatedMenu.getName());
        existing.setDescription(updatedMenu.getDescription());
        existing.setPrice(updatedMenu.getPrice());
        existing.setDisponibility(updatedMenu.isDisponibility());
        existing.setTimeToCook(updatedMenu.getTimeToCook());
        return menuRepository.save(existing);
    }

    public void deleteMenu(Long id) {
        menuRepository.deleteById(id);
    }
}
