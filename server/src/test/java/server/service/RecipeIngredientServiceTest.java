package server.service;

import commons.Ingredient;
import commons.Recipe;
import commons.RecipeIngredient;
import commons.Unit;
import commons.dto.IngredientDTO;
import commons.dto.RecipeIngredientDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.web.server.ResponseStatusException;
import server.database.IngredientRepository;
import server.database.RecipeIngredientRepository;
import server.database.RecipeRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RecipeIngredientServiceTest {

    @Mock
    private RecipeIngredientRepository recipeIngredientRepository;

    @InjectMocks
    private RecipeIngredientService recipeIngredientService;

    @Mock
    private IngredientRepository ingredientRepository;

    @Mock
    private RecipeRepository recipeRepository;

    private Recipe recipe;
    private Ingredient ingredient;
    private RecipeIngredient recipeIngredient;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        recipe = new Recipe();
        recipe.id = 1L;

        ingredient = new Ingredient();
        ingredient.id = 2L;
        ingredient.name = "Sugar";

        recipeIngredient = new RecipeIngredient();
        recipeIngredient.id = 3L;
        recipeIngredient.recipe = recipe;
        recipeIngredient.ingredient = ingredient;
        recipeIngredient.amount = 100;
        recipeIngredient.unit = Unit.GRAMS;
    }

    @Test
    void editRecipeIngredient_success() {
        when(recipeIngredientRepository.findById(3L))
                .thenReturn(Optional.of(recipeIngredient));

        RecipeIngredientDTO recipeIngredientDTO = new RecipeIngredientDTO();
        recipeIngredientDTO.setAmount(200);
        recipeIngredientDTO.setUnit(Unit.KILOGRAMS);

        RecipeIngredientDTO result =
                recipeIngredientService.editRecipeIngredient(1L, 3L, recipeIngredientDTO);

        assertNotNull(result);
        assertEquals(200, result.getAmount());
        assertEquals(Unit.KILOGRAMS, result.getUnit());

        verify(recipeIngredientRepository).save(recipeIngredient);
    }

    @Test
    void editRecipeIngredient_wrongRecipeId_throwsException() {
        when(recipeIngredientRepository.findById(3L))
                .thenReturn(Optional.of(recipeIngredient));

        RecipeIngredientDTO recipeIngredientDTO = new RecipeIngredientDTO();
        recipeIngredientDTO.setAmount(50);
        recipeIngredientDTO.setUnit(Unit.GRAMS);

        assertThrows(ResponseStatusException.class, () ->
                recipeIngredientService.editRecipeIngredient(99L, 3L, recipeIngredientDTO)
        );

        verify(recipeIngredientRepository, never()).save(any());
    }

    @Test
    void deleteRecipeIngredient_success() {
        when(recipeIngredientRepository.findById(3L))
                .thenReturn(Optional.of(recipeIngredient));

        recipeIngredientService.deleteRecipeIngredient(1L, 3L);

        verify(recipeIngredientRepository).delete(recipeIngredient);
    }

    @Test
    void deleteRecipeIngredient_wrongRecipe_throwsException() {
        when(recipeIngredientRepository.findById(3L))
                .thenReturn(Optional.of(recipeIngredient));

        assertThrows(ResponseStatusException.class, () ->
                recipeIngredientService.deleteRecipeIngredient(99L, 3L)
        );

        verify(recipeIngredientRepository, never()).delete(any());
    }

    @Test
    void deleteRecipeIngredient_notFound_throwsException() {
        when(recipeIngredientRepository.findById(3L))
                .thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () ->
                recipeIngredientService.deleteRecipeIngredient(1L, 3L)
        );
    }

    @Test
    void addIngredient_success() {
        Recipe recipe = new Recipe();
        recipe.id = 1L;

        Ingredient ingredient = new Ingredient("Cheese", 10, 5, 1);
        ingredient.id = 2L;

        IngredientDTO ingredientDTO = new IngredientDTO();
        ingredientDTO.setId(ingredient.id);

        RecipeIngredientDTO dto = new RecipeIngredientDTO();
        dto.setIngredient(ingredientDTO);
        dto.setAmount(100);
        dto.setUnit(Unit.GRAMS);

        when(recipeRepository.findById(1L))
                .thenReturn(Optional.of(recipe));

        when(ingredientRepository.findById(2L))
                .thenReturn(Optional.of(ingredient));

        when(recipeIngredientRepository.save(any(RecipeIngredient.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        RecipeIngredientDTO result =
                recipeIngredientService.addIngredientToRecipe(1L, dto);

        assertNotNull(result);
        assertEquals(100, result.getAmount());
        assertEquals(Unit.GRAMS, result.getUnit());
        assertEquals("Cheese", result.getIngredient().getName());

        verify(recipeIngredientRepository).save(any(RecipeIngredient.class));
    }

    @Test
    void addIngredient_recipeNotFound() {
        RecipeIngredientDTO dto = new RecipeIngredientDTO();

        assertThrows(ResponseStatusException.class, () ->
                recipeIngredientService.addIngredientToRecipe(999, dto));
    }
}
