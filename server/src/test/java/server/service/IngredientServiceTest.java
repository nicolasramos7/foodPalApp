package server.service;

import commons.Ingredient;
import commons.Recipe;
import commons.RecipeIngredient;
import commons.dto.IngredientUsageDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;
import server.database.IngredientRepository;
import server.database.RecipeIngredientRepository;

import java.util.List;
import java.util.Optional;
import commons.dto.IngredientDTO;
import static org.mockito.Mockito.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IngredientServiceTest {

    @Mock
    private IngredientRepository ingredientRepository;

    @Mock
    private RecipeIngredientRepository recipeIngredientRepository;

    @InjectMocks
    private IngredientService ingredientService;

    private Ingredient ingredient;

    @BeforeEach
    void setUp() {
        ingredient = new Ingredient();
        ingredient.id = 1L;
        ingredient.name = "Sugar";
        ingredient.protein = 0;
        ingredient.fat = 0;
        ingredient.carbs = 100;
    }

    @Test
    void getAll_returnsIngredientsAsDTO() {
        when(ingredientRepository.findAll()).thenReturn(List.of(ingredient));
        var result = ingredientService.getAll();
        assertEquals(1, result.size());
        assertEquals("Sugar", result.get(0).getName());
    }

    @Test
    void getIngredientById_found() {
        when(ingredientRepository.findAll()).thenReturn(List.of(ingredient));
        var result = ingredientService.getIngredientById(1L);
        assertEquals("Sugar", result.getName());
    }

    @Test
    void getIngredientById_notFound_throwsException() {
        when(ingredientRepository.findAll()).thenReturn(List.of());
        assertThrows(ResponseStatusException.class, () -> ingredientService.getIngredientById(1L));
    }

    @Test
    void create_createsIngredientAndReturnsDTO() {
        IngredientDTO dto = new IngredientDTO();
        dto.setName("Flour");
        dto.setProtein(10);
        dto.setFat(2);
        dto.setCarbs(76);

        when(ingredientRepository.save(any(Ingredient.class))).thenReturn(ingredient);

        var result = ingredientService.create(dto);

        assertEquals("Flour", result.getName());
        assertEquals(10, result.getProtein());
        assertEquals(2, result.getFat());
        assertEquals(76, result.getCarbs());
    }

    @Test
    void update_updatesIngredientAndReturnsDTO() {
        when(ingredientRepository.findById(1L)).thenReturn(java.util.Optional.of(ingredient));

        IngredientDTO dto = new IngredientDTO();
        dto.setName("Brown Sugar");
        dto.setProtein(1);
        dto.setFat(0);
        dto.setCarbs(99);

        var result = ingredientService.update(1L, dto);

        assertEquals("Brown Sugar", result.getName());
        assertEquals(1, result.getProtein());
        assertEquals(0, result.getFat());
        assertEquals(99, result.getCarbs());
    }

    @Test
    void update_notFound_throwsException() {
        when(ingredientRepository.findById(1L)).thenReturn(java.util.Optional.empty());

        assertThrows(ResponseStatusException.class, () -> ingredientService.update(1L, new IngredientDTO()));
    }

    @Test
    void create_withZeroValues_createsIngredient() {
        IngredientDTO dto = new IngredientDTO();
        dto.setName("Water");
        dto.setProtein(0);
        dto.setFat(0);
        dto.setCarbs(0);

        when(ingredientRepository.save(any(Ingredient.class))).thenReturn(ingredient);

        var result = ingredientService.create(dto);

        assertEquals("Water", result.getName());
        assertEquals(0, result.getProtein());
        assertEquals(0, result.getFat());
        assertEquals(0, result.getCarbs());
    }

    @Test
    void update_keepsIdSame() {
        when(ingredientRepository.findById(1L)).thenReturn(java.util.Optional.of(ingredient));

        IngredientDTO dto = new IngredientDTO();
        dto.setName("Updated Sugar");
        dto.setProtein(5);
        dto.setFat(1);
        dto.setCarbs(50);

        var result = ingredientService.update(1L, dto);

        assertEquals(1L, result.getId());
        assertEquals("Updated Sugar", result.getName());
    }


    @Test
    void getIngredientUsage_withRecipes_returnsCorrectCount() {
        // Arrange
        Recipe recipe1 = new Recipe("Pasta");
        recipe1.id = 1L;
        Recipe recipe2 = new Recipe("Pizza");
        recipe2.id = 2L;
        Recipe recipe3 = new Recipe("Cake");
        recipe3.id = 3L;

        RecipeIngredient ri1 = new RecipeIngredient();
        ri1.recipe = recipe1;
        ri1.ingredient = ingredient;

        RecipeIngredient ri2 = new RecipeIngredient();
        ri2.recipe = recipe2;
        ri2.ingredient = ingredient;

        RecipeIngredient ri3 = new RecipeIngredient();
        ri3.recipe = recipe3;
        ri3.ingredient = ingredient;

        when(ingredientRepository.findById(1L)).thenReturn(Optional.of(ingredient));
        when(ingredientRepository.countRecipesUsingIngredient(1L)).thenReturn(3L);
        when(recipeIngredientRepository.findByIngredientId(1L))
                .thenReturn(List.of(ri1, ri2, ri3));

        // Act
        IngredientUsageDTO result = ingredientService.getIngredientUsage(1L);

        // Assert
        assertEquals(1L, result.getIngredientId());
        assertEquals("Sugar", result.getIngredientName());
        assertEquals(3L, result.getRecipeCount());
        assertEquals(3, result.getRecipeNames().size());
        assertTrue(result.getRecipeNames().contains("Pasta"));
        assertTrue(result.getRecipeNames().contains("Pizza"));
        assertTrue(result.getRecipeNames().contains("Cake"));
    }

    @Test
    void getIngredientUsage_withNoRecipes_returnsZeroCount() {
        // Arrange
        when(ingredientRepository.findById(1L)).thenReturn(Optional.of(ingredient));
        when(ingredientRepository.countRecipesUsingIngredient(1L)).thenReturn(0L);
        when(recipeIngredientRepository.findByIngredientId(1L)).thenReturn(List.of());

        // Act
        IngredientUsageDTO result = ingredientService.getIngredientUsage(1L);

        // Assert
        assertEquals(1L, result.getIngredientId());
        assertEquals("Sugar", result.getIngredientName());
        assertEquals(0L, result.getRecipeCount());
        assertTrue(result.getRecipeNames().isEmpty());
    }

    @Test
    void getIngredientUsage_ingredientNotFound_throwsException() {
        // Arrange
        when(ingredientRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResponseStatusException.class,
                () -> ingredientService.getIngredientUsage(999L));
    }

    @Test
    void deleteIngredient_cascadesAndDeletesIngredient() {
        // Arrange
        when(ingredientRepository.findById(1L)).thenReturn(Optional.of(ingredient));

        // Act
        ingredientService.deleteIngredient(1L);

        // Assert
        verify(recipeIngredientRepository, times(1)).deleteByIngredientId(1L);
        verify(ingredientRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteIngredient_notFound_throwsException() {
        // Arrange
        when(ingredientRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResponseStatusException.class,
                () -> ingredientService.deleteIngredient(999L));

        // Verify cascade delete was never called
        verify(recipeIngredientRepository, never()).deleteByIngredientId(anyLong());
        verify(ingredientRepository, never()).deleteById(anyLong());
    }

    @Test
    void getIngredientUsage_sortedRecipeNames() {
        // Arrange
        Recipe recipe1 = new Recipe("Zebra Cake");
        recipe1.id = 1L;
        Recipe recipe2 = new Recipe("Apple Pie");
        recipe2.id = 2L;
        Recipe recipe3 = new Recipe("Muffin");
        recipe3.id = 3L;

        RecipeIngredient ri1 = new RecipeIngredient();
        ri1.recipe = recipe1;
        RecipeIngredient ri2 = new RecipeIngredient();
        ri2.recipe = recipe2;
        RecipeIngredient ri3 = new RecipeIngredient();
        ri3.recipe = recipe3;

        when(ingredientRepository.findById(1L)).thenReturn(Optional.of(ingredient));
        when(ingredientRepository.countRecipesUsingIngredient(1L)).thenReturn(3L);
        when(recipeIngredientRepository.findByIngredientId(1L))
                .thenReturn(List.of(ri1, ri2, ri3));

        // Act
        IngredientUsageDTO result = ingredientService.getIngredientUsage(1L);

        // Assert - Check names are sorted alphabetically
        List<String> names = result.getRecipeNames();
        assertEquals("Apple Pie", names.get(0));
        assertEquals("Muffin", names.get(1));
        assertEquals("Zebra Cake", names.get(2));
    }
}