package ar.uba.fi.ingsoft1.product_example.menu.menu;

import ar.uba.fi.ingsoft1.product_example.menu.menu.Menu;
import ar.uba.fi.ingsoft1.product_example.menu.menu.MenuRepository;
import ar.uba.fi.ingsoft1.product_example.menu.menu.MenuService;
import ar.uba.fi.ingsoft1.product_example.menu.stock.StockRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class MenuServiceTest {

    @Mock
    private MenuRepository menuRepository;

    @Mock
    private StockRepository stockRepository;

    @InjectMocks
    private MenuService menuService;

    private Menu menu;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        menu = Menu.builder()
                .id(1L)
                .name("Milanesa")
                .description("Con papas")
                .price(2500L)
                .disponibility(true)
                .build();
    }

    @Test
    void getAllMenus_returnsAllMenus() {
        when(menuRepository.findAllWithIngredients()).thenReturn(List.of(menu));

        List<Menu> result = menuService.getAllMenus();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Milanesa");
    }

    @Test
    void getMenuById_returnsMenu_whenExists() {
        when(menuRepository.findById(1L)).thenReturn(Optional.of(menu));

        Menu result = menuService.getMenuById(1L);

        assertThat(result).isEqualTo(menu);
    }

    @Test
    void getMenuById_throws_whenNotFound() {
        when(menuRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> menuService.getMenuById(1L));
    }

    @Test
    void getAvailableMenus_returnsOnlyAvailable() {
        when(menuRepository.findByDisponibilityTrueWithIngredients()).thenReturn(List.of(menu));

        List<Menu> result = menuService.getAvailableMenus();

        assertThat(result).containsExactly(menu);
    }

    @Test
    void createMenu_savesAndReturnsMenu() {
        when(menuRepository.save(menu)).thenReturn(menu);

        Menu result = menuService.createMenu(menu);

        verify(menuRepository, times(1)).save(menu);
        assertThat(result).isEqualTo(menu);
    }

    @Test
    void updateMenu_updatesFieldsCorrectly() {
        Menu updated = Menu.builder().name("Pizza").description("Con muzzarella").price(2000L).disponibility(true).build();
        when(menuRepository.findById(1L)).thenReturn(Optional.of(menu));
        when(menuRepository.save(any(Menu.class))).thenAnswer(inv -> inv.getArgument(0));

        Menu result = menuService.updateMenu(1L, updated);

        assertThat(result.getName()).isEqualTo("Pizza");
        assertThat(result.getDescription()).isEqualTo("Con muzzarella");
    }

    @Test
    void deleteMenu_callsRepositoryDelete() {
        when(menuRepository.existsById(1L)).thenReturn(true);
        when(stockRepository.findByMenuId(1L)).thenReturn(List.of());
        
        menuService.deleteMenu(1L);
        
        verify(menuRepository, times(1)).existsById(1L);
        verify(menuRepository, times(1)).deleteById(1L);
    }
}
