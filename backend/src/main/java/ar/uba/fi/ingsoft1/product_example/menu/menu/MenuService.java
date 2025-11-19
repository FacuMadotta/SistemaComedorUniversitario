package ar.uba.fi.ingsoft1.product_example.menu.menu;

import ar.uba.fi.ingsoft1.product_example.menu.stock.Stock;
import ar.uba.fi.ingsoft1.product_example.menu.dtos.MenuListDTO;
import org.springframework.stereotype.Service;

import ar.uba.fi.ingsoft1.product_example.common.exception.MenuNotFoundException;
import ar.uba.fi.ingsoft1.product_example.common.exception.MenuWithSameNameException;

import java.util.List;

@Service
public class MenuService {
    private final MenuRepository menuRepository;

    public MenuService(MenuRepository menuRepository) {
        this.menuRepository = menuRepository;
    }

    public List<Menu> getAllMenus() {
        List<Menu> menus = menuRepository.findAllWithIngredients();
        updateMenusAvailability(menus);
        return menus;
    }

    public List<MenuListDTO> getAllMenusDTO() {
        List<Menu> menus = getAllMenus();
        return menus.stream()
            .map(MenuListDTO::fromEntity)
            .toList();
    }

    public Menu getMenuById(Long id) {
        return menuRepository.findById(id)
                .orElseThrow(() -> new MenuNotFoundException(id));
    }
     
    public MenuListDTO getMenuByIdDTO(Long id) {
        return MenuListDTO.fromEntity(getMenuById(id));
    }

    public List<Menu> getAvailableMenus() {
        List<Menu> menus = menuRepository.findByDisponibilityTrueWithIngredients();
        updateMenusAvailability(menus);
        return menus.stream().filter(Menu::isDisponibility).toList();
    }

    public List<MenuListDTO> getAvailableMenusDTO() {
        List<Menu> menus = getAvailableMenus();
        return menus.stream()
            .map(MenuListDTO::fromEntity)
            .toList();
    }

    public List<Menu> getAllMenusWithIngredients() {
        List<Menu> menus = menuRepository.findAllWithIngredients();
        updateMenusAvailability(menus);
        return menus;
    }

    public List<Menu> getAvailableMenusWithIngredients() {
        List<Menu> menus = menuRepository.findByDisponibilityTrueWithIngredients();
        updateMenusAvailability(menus);
        return menus.stream().filter(Menu::isDisponibility).toList();
    }

    public Menu createMenu(Menu menu) {
        if (menuRepository.existsByName(menu.getName())) {
            throw new MenuWithSameNameException(menu.getName());
        }
        
        Menu savedMenu = menuRepository.save(menu);
        return savedMenu;
    }

    public Menu updateMenu(Long id, Menu updatedMenu) {
        Menu existing = getMenuById(id);
        existing.setName(updatedMenu.getName());
        existing.setDescription(updatedMenu.getDescription());
        existing.setCategory(updatedMenu.getCategory());
        existing.setPrice(updatedMenu.getPrice());
        existing.setDisponibility(updatedMenu.isDisponibility());
        existing.setEstimatedTime(updatedMenu.getEstimatedTime());
        
        Menu savedMenu = menuRepository.save(existing);
        
        return savedMenu;
    }

    public void deleteMenu(Long id) {
        if (!menuRepository.existsById(id)) {
            throw new MenuNotFoundException(id);
        }
        
        menuRepository.deleteById(id);
    }

    private void updateMenusAvailability(List<Menu> menus) {
        for (Menu menu : menus) {
            boolean isAvailable = checkMenuAvailability(menu);
            if (menu.isDisponibility() != isAvailable) {
                menu.setDisponibility(isAvailable);
                menuRepository.save(menu);
            }
        }
    }

    private boolean checkMenuAvailability(Menu menu) {
        if (menu.getStockItems() == null || menu.getStockItems().isEmpty()) {
            return true; 
        }

        for (Stock stockItem : menu.getStockItems()) {
            Long requiredQuantity = stockItem.getQuantity();
            Long availableQuantity = stockItem.getIngredient().getQuantity();
            
            if (availableQuantity < requiredQuantity) {
                return false;
            }
        }
        
        return true; 
    }

}
