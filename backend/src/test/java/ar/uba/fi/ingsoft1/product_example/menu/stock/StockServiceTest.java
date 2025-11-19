package ar.uba.fi.ingsoft1.product_example.menu.stock;

import ar.uba.fi.ingsoft1.product_example.common.exception.IngredientAlreadyAssociatedException;
import ar.uba.fi.ingsoft1.product_example.common.exception.NotRelationshipException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import ar.uba.fi.ingsoft1.product_example.menu.menu.Menu;
import ar.uba.fi.ingsoft1.product_example.menu.menu.MenuService;
import ar.uba.fi.ingsoft1.product_example.menu.ingredients.Ingredient;
import ar.uba.fi.ingsoft1.product_example.menu.ingredients.IngredientService;

class StockServiceTest {

    @Mock
    private StockRepository stockRepository;

    @Mock
    private MenuService menuService;

    @Mock
    private IngredientService ingredientService;

    @InjectMocks
    private StockService stockService;

    private final Long menuId = 1L;
    private final Long ingredientId = 2L;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void getAllStock_returnsAll() {
        Stock stock = Stock.builder().id(10L).quantity(5L).build();
        when(stockRepository.findAll()).thenReturn(List.of(stock));

        List<Stock> result = stockService.getAllStock();

        assertThat(result).containsExactly(stock);
    }

    @Test
    void getStockByMenuId_returnsFilteredByMenu() {
        Stock stock = Stock.builder().id(10L).quantity(5L).build();
        when(stockRepository.findByMenuId(menuId)).thenReturn(List.of(stock));

        List<Stock> result = stockService.getStockByMenuId(menuId);

        assertThat(result).containsExactly(stock);
    }

    @Test
    void getStockByIngredientId_returnsFilteredByIngredient() {
        Stock stock = Stock.builder().id(10L).quantity(5L).build();
        when(stockRepository.findByIngredientId(ingredientId)).thenReturn(List.of(stock));

        List<Stock> result = stockService.getStockByIngredientId(ingredientId);

        assertThat(result).containsExactly(stock);
    }

    @Test
    void getLowStockItems_usesGivenThreshold() {
        Long threshold = 5L;
        Stock stock = Stock.builder().id(10L).quantity(3L).build();
        when(stockRepository.findLowStockItems(threshold)).thenReturn(List.of(stock));

        List<Stock> result = stockService.getLowStockItems(threshold);

        verify(stockRepository).findLowStockItems(threshold);
        assertThat(result).containsExactly(stock);
    }

    @Test
    void getLowStockItems_usesDefaultThreshold_whenNull() {
        Stock stock = Stock.builder().id(10L).quantity(3L).build();
        when(stockRepository.findLowStockItems(10L)).thenReturn(List.of(stock));

        List<Stock> result = stockService.getLowStockItems(null);

        verify(stockRepository).findLowStockItems(10L);
        assertThat(result).containsExactly(stock);
    }

    @Test
    void addIngredientToMenu_createsNewStock_whenNotAssociated() {
        Menu menu = mock(Menu.class);
        Ingredient ingredient = mock(Ingredient.class);

        when(menuService.getMenuById(menuId)).thenReturn(menu);
        when(ingredientService.getIngredientById(ingredientId)).thenReturn(ingredient);
        when(stockRepository.findByMenuIdAndIngredientId(menuId, ingredientId))
                .thenReturn(Optional.empty());

        Stock saved = Stock.builder()
                .id(99L)
                .menu(menu)
                .ingredient(ingredient)
                .quantity(3L)
                .build();

        when(stockRepository.save(any(Stock.class))).thenReturn(saved);

        Stock result = stockService.addIngredientToMenu(menuId, ingredientId, 3L);

        verify(stockRepository).save(any(Stock.class));
        assertThat(result).isEqualTo(saved);
    }

    @Test
    void addIngredientToMenu_throws_whenIngredientAlreadyAssociated() {
        Menu menu = mock(Menu.class);
        Ingredient ingredient = mock(Ingredient.class);
        Stock existing = Stock.builder().id(1L).menu(menu).ingredient(ingredient).quantity(5L).build();

        when(menuService.getMenuById(menuId)).thenReturn(menu);
        when(ingredientService.getIngredientById(ingredientId)).thenReturn(ingredient);
        when(stockRepository.findByMenuIdAndIngredientId(menuId, ingredientId))
                .thenReturn(Optional.of(existing));

        assertThrows(IngredientAlreadyAssociatedException.class,
                () -> stockService.addIngredientToMenu(menuId, ingredientId, 3L));

        verify(stockRepository, never()).save(any());
    }

    @Test
    void updateRequiredQuantity_updatesAndSaves() {
        Stock existing = Stock.builder()
                .id(1L)
                .quantity(5L)
                .build();

        when(stockRepository.findByMenuIdAndIngredientId(menuId, ingredientId))
                .thenReturn(Optional.of(existing));
        when(stockRepository.save(existing)).thenAnswer(inv -> inv.getArgument(0));

        Stock result = stockService.updateRequiredQuantity(menuId, ingredientId, 20L);

        assertThat(result.getQuantity()).isEqualTo(20L);
        verify(stockRepository).save(existing);
    }

    @Test
    void updateRequiredQuantity_throws_whenRelationshipNotFound() {
        when(stockRepository.findByMenuIdAndIngredientId(menuId, ingredientId))
                .thenReturn(Optional.empty());

        assertThrows(NotRelationshipException.class,
                () -> stockService.updateRequiredQuantity(menuId, ingredientId, 20L));

        verify(stockRepository, never()).save(any());
    }

    @Test
    void removeIngredientFromMenu_deletesStock_whenRelationshipExists() {
        Stock existing = Stock.builder()
                .id(1L)
                .quantity(5L)
                .build();

        when(stockRepository.findByMenuIdAndIngredientId(menuId, ingredientId))
                .thenReturn(Optional.of(existing));

        stockService.removeIngredientFromMenu(menuId, ingredientId);

        verify(stockRepository).delete(existing);
    }

    @Test
    void removeIngredientFromMenu_throws_whenRelationshipNotFound() {
        when(stockRepository.findByMenuIdAndIngredientId(menuId, ingredientId))
                .thenReturn(Optional.empty());

        assertThrows(NotRelationshipException.class,
                () -> stockService.removeIngredientFromMenu(menuId, ingredientId));

        verify(stockRepository, never()).delete(any());
    }

    @Test
    void canPrepareMenu_returnsTrue_whenAllIngredientsEnough() {
        Ingredient ingredient = mock(Ingredient.class);
        when(ingredient.getQuantity()).thenReturn(100L);

        Stock s1 = new Stock();
        s1.setIngredient(ingredient);
        s1.setQuantity(5L); // por porción

        when(stockRepository.findByMenuId(menuId)).thenReturn(List.of(s1));

        boolean result = stockService.canPrepareMenu(menuId, 10); // requiere 50

        assertThat(result).isTrue();
    }

    @Test
    void canPrepareMenu_returnsFalse_whenAnyIngredientInsufficient() {
        Ingredient ingredient = mock(Ingredient.class);
        when(ingredient.getQuantity()).thenReturn(20L);

        Stock s1 = new Stock();
        s1.setIngredient(ingredient);
        s1.setQuantity(5L); // por porción

        when(stockRepository.findByMenuId(menuId)).thenReturn(List.of(s1));

        boolean result = stockService.canPrepareMenu(menuId, 10); // requiere 50

        assertThat(result).isFalse();
    }
}
