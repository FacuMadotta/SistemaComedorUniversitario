package ar.uba.fi.ingsoft1.product_example.menu.ingredient;

import ar.uba.fi.ingsoft1.product_example.common.exception.InsufficientIngredientQuantityException;
import ar.uba.fi.ingsoft1.product_example.menu.dtos.MenuDTO;
import ar.uba.fi.ingsoft1.product_example.menu.menu.Menu;
import ar.uba.fi.ingsoft1.product_example.menu.menu.MenuService;
import ar.uba.fi.ingsoft1.product_example.menu.stock.Stock;
import ar.uba.fi.ingsoft1.product_example.menu.stock.StockService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import ar.uba.fi.ingsoft1.product_example.menu.ingredients.CreateMenuWithIngredientsRequest;
import ar.uba.fi.ingsoft1.product_example.menu.ingredients.MenuIngredientRequest;
import ar.uba.fi.ingsoft1.product_example.menu.ingredients.MenuWithIngredientsResponse;
import ar.uba.fi.ingsoft1.product_example.menu.ingredients.MenuIngredientService;
import ar.uba.fi.ingsoft1.product_example.menu.ingredients.IngredientService;
import ar.uba.fi.ingsoft1.product_example.menu.ingredients.Ingredient;

class MenuIngredientServiceTest {

    @Mock
    private MenuService menuService;

    @Mock
    private StockService stockService;

    @Mock
    private IngredientService ingredientService;

    @InjectMocks
    private MenuIngredientService menuIngredientService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createMenuWithIngredients_createsMenuAndStockEntries() {
        // request con 1 ingrediente
        Menu menu = new Menu();
        MenuIngredientRequest reqItem = MenuIngredientRequest.builder()
                .ingredientId(1L)
                .quantityNeeded(10L)
                .build();

        CreateMenuWithIngredientsRequest request =
                CreateMenuWithIngredientsRequest.builder()
                        .menu(menu)
                        .ingredients(List.of(reqItem))
                        .build();

        Ingredient ingredient = Ingredient.builder()
                .id(1L)
                .name("Tomate")
                .quantity(100L)
                .build();

        when(ingredientService.getIngredientById(1L)).thenReturn(ingredient);

        Menu createdMenu = new Menu();
        when(menuService.createMenu(menu)).thenReturn(createdMenu);

        Stock stock = new Stock();
        when(stockService.addIngredientToMenu(any(), any(), any()))
                .thenReturn(stock);

        MenuWithIngredientsResponse response =
                menuIngredientService.createMenuWithIngredients(request);

        assertThat(response).isNotNull();
        assertThat(response.getMenu()).isInstanceOf(MenuDTO.class);
        assertThat(response.getIngredients()).hasSize(1);
    }

    @Test
    void createMenuWithIngredients_throws_whenIngredientInsufficient() {
        Menu menu = new Menu();
        MenuIngredientRequest reqItem = MenuIngredientRequest.builder()
                .ingredientId(1L)
                .quantityNeeded(50L)
                .build();

        CreateMenuWithIngredientsRequest request =
                CreateMenuWithIngredientsRequest.builder()
                        .menu(menu)
                        .ingredients(List.of(reqItem))
                        .build();

        Ingredient ingredient = Ingredient.builder()
                .id(1L)
                .name("Tomate")
                .quantity(10L)
                .build();

        when(ingredientService.getIngredientById(1L)).thenReturn(ingredient);

        assertThrows(InsufficientIngredientQuantityException.class,
                () -> menuIngredientService.createMenuWithIngredients(request));

        verify(menuService, never()).createMenu(any());
        verify(stockService, never()).addIngredientToMenu(any(), any(), any());
    }
}