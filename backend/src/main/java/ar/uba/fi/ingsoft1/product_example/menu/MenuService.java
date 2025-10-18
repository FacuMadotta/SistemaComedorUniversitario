package ar.uba.fi.ingsoft1.product_example.menu;

import org.springframework.stereotype.Service;

import ar.uba.fi.ingsoft1.product_example.common.exception.MenuNotFoundException;

import java.util.List;

@Service
public class MenuService {
    private final MenuRepository menuRepository;

    public MenuService(MenuRepository menuRepository) {
        this.menuRepository = menuRepository;
    }

    public List<Menu> getAllMenus() {
        List<Menu> menus = menuRepository.findAllWithIngredients();
        // Actualizar disponibilidad basada en stock de ingredientes
        updateMenusAvailability(menus);
        return menus;
    }

    public Menu getMenuById(Long id) {
        return menuRepository.findById(id)
                .orElseThrow(() -> new MenuNotFoundException(id));
    }

    public List<Menu> getAvailableMenus() {
        List<Menu> menus = menuRepository.findByDisponibilityTrueWithIngredients();
        // Actualizar disponibilidad basada en stock de ingredientes
        updateMenusAvailability(menus);
        return menus.stream().filter(Menu::isDisponibility).toList();
    }

    public List<Menu> getAllMenusWithIngredients() {
        List<Menu> menus = menuRepository.findAllWithIngredients();
        // Actualizar disponibilidad basada en stock de ingredientes
        updateMenusAvailability(menus);
        return menus;
    }

    public List<Menu> getAvailableMenusWithIngredients() {
        List<Menu> menus = menuRepository.findByDisponibilityTrueWithIngredients();
        // Actualizar disponibilidad basada en stock de ingredientes
        updateMenusAvailability(menus);
        return menus.stream().filter(Menu::isDisponibility).toList();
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
            throw new MenuNotFoundException(id);
        }
        
        menuRepository.deleteById(id);
    }

    /**
     * Actualiza la disponibilidad de los menús basándose en el stock disponible de ingredientes
     */
    private void updateMenusAvailability(List<Menu> menus) {
        for (Menu menu : menus) {
            boolean isAvailable = checkMenuAvailability(menu);
            if (menu.isDisponibility() != isAvailable) {
                menu.setDisponibility(isAvailable);
                menuRepository.save(menu);
            }
        }
    }

    /**
     * Actualiza la disponibilidad de todos los menús (método público para uso externo)
     */
    public void updateAllMenusAvailability() {
        List<Menu> allMenus = menuRepository.findAllWithIngredients();
        updateMenusAvailability(allMenus);
    }

    /**
     * Verifica si un menú está disponible basándose en el stock de sus ingredientes
     */
    private boolean checkMenuAvailability(Menu menu) {
        if (menu.getStockItems() == null || menu.getStockItems().isEmpty()) {
            return true; // Si no tiene ingredientes definidos, está disponible
        }

        for (Stock stockItem : menu.getStockItems()) {
            Long requiredQuantity = stockItem.getQuantity();
            Long availableQuantity = stockItem.getIngredient().getQuantity();
            
            // Si algún ingrediente no tiene suficiente stock, el menú no está disponible
            if (availableQuantity < requiredQuantity) {
                return false;
            }
        }
        
        return true; // Todos los ingredientes tienen suficiente stock
    }

}
