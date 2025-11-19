package ar.uba.fi.ingsoft1.product_example.menu.ingredient;

import ar.uba.fi.ingsoft1.product_example.common.exception.IngredientAlreadyExistsException;
import ar.uba.fi.ingsoft1.product_example.common.exception.IngredientNotFoundException;
import ar.uba.fi.ingsoft1.product_example.common.exception.IngredientUsedInMenuException;
import ar.uba.fi.ingsoft1.product_example.menu.stock.Stock;
import ar.uba.fi.ingsoft1.product_example.menu.stock.StockRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import ar.uba.fi.ingsoft1.product_example.menu.ingredients.Ingredient;
import ar.uba.fi.ingsoft1.product_example.menu.ingredients.IngredientRepository;
import ar.uba.fi.ingsoft1.product_example.menu.ingredients.IngredientService;


class IngredientServiceTest {

    @Mock
    private IngredientRepository ingredientRepository;

    @Mock
    private StockRepository stockRepository;

    @InjectMocks
    private IngredientService ingredientService;

    private Ingredient ingredient;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        ingredient = Ingredient.builder()
                .id(1L)
                .name("Tomate")
                .quantity(100L)
                .build();
    }

    @Test
    void getAllIngredients_returnsAll() {
        when(ingredientRepository.findAll()).thenReturn(List.of(ingredient));

        List<Ingredient> result = ingredientService.getAllIngredients();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Tomate");
    }

    @Test
    void getIngredientById_returnsIngredient_whenExists() {
        when(ingredientRepository.findById(1L)).thenReturn(Optional.of(ingredient));

        Ingredient result = ingredientService.getIngredientById(1L);

        assertThat(result).isEqualTo(ingredient);
    }

    @Test
    void getIngredientById_throws_whenNotFound() {
        when(ingredientRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(IngredientNotFoundException.class,
                () -> ingredientService.getIngredientById(1L));
    }

    @Test
    void searchIngredientsByName_delegatesToRepository() {
        when(ingredientRepository.findByNameContainingIgnoreCase("tom"))
                .thenReturn(List.of(ingredient));

        List<Ingredient> result = ingredientService.searchIngredientsByName("tom");

        assertThat(result).containsExactly(ingredient);
    }

    @Test
    void createIngredient_saves_whenNameNotExists() {
        Ingredient newIng = Ingredient.builder().name("Lechuga").quantity(50L).build();

        when(ingredientRepository.existsByName("Lechuga")).thenReturn(false);
        when(ingredientRepository.save(newIng)).thenReturn(newIng);

        Ingredient saved = ingredientService.createIngredient(newIng);

        verify(ingredientRepository).save(newIng);
        assertThat(saved).isEqualTo(newIng);
    }

    @Test
    void createIngredient_throws_whenNameAlreadyExists() {
        Ingredient newIng = Ingredient.builder().name("Tomate").quantity(50L).build();

        when(ingredientRepository.existsByName("Tomate")).thenReturn(true);

        assertThrows(IngredientAlreadyExistsException.class,
                () -> ingredientService.createIngredient(newIng));

        verify(ingredientRepository, never()).save(any());
    }

    @Test
    void updateIngredient_updates_whenNameFreeOrSame() {
        Ingredient updated = Ingredient.builder().name("Tomate cherry").quantity(80L).build();

        when(ingredientRepository.findById(1L)).thenReturn(Optional.of(ingredient));
        when(ingredientRepository.existsByName("Tomate cherry")).thenReturn(false);
        when(ingredientRepository.save(any(Ingredient.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        Ingredient result = ingredientService.updateIngredient(1L, updated);

        assertThat(result.getName()).isEqualTo("Tomate cherry");
        assertThat(result.getQuantity()).isEqualTo(80L);
    }

    @Test
    void updateIngredient_throws_whenChangingToExistingName() {
        Ingredient updated = Ingredient.builder().name("Lechuga").quantity(80L).build();

        when(ingredientRepository.findById(1L)).thenReturn(Optional.of(ingredient));
        when(ingredientRepository.existsByName("Lechuga")).thenReturn(true);

        assertThrows(IngredientAlreadyExistsException.class,
                () -> ingredientService.updateIngredient(1L, updated));

        verify(ingredientRepository, never()).save(any());
    }

    @Test
    void deleteIngredient_deletes_whenExistsAndNotUsed() {
        when(ingredientRepository.existsById(1L)).thenReturn(true);
        when(stockRepository.findByIngredientId(1L)).thenReturn(List.of());

        ingredientService.deleteIngredient(1L);

        verify(ingredientRepository).deleteById(1L);
    }

    @Test
    void deleteIngredient_throws_whenNotFound() {
        when(ingredientRepository.existsById(1L)).thenReturn(false);

        assertThrows(IngredientNotFoundException.class,
                () -> ingredientService.deleteIngredient(1L));

        verify(ingredientRepository, never()).deleteById(any());
    }

    @Test
    void deleteIngredient_throws_whenUsedInMenu() {
        when(ingredientRepository.existsById(1L)).thenReturn(true);
        when(stockRepository.findByIngredientId(1L))
                .thenReturn(List.of(new Stock()));

        assertThrows(IngredientUsedInMenuException.class,
                () -> ingredientService.deleteIngredient(1L));

        verify(ingredientRepository, never()).deleteById(any());
    }
}