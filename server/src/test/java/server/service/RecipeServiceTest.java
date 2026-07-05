package server.service;

import commons.Recipe;
import commons.dto.RecipeDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;
import server.database.RecipeRepository;
import server.database.IngredientRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecipeServiceTest {

    @Mock
    private RecipeRepository recipeRepository;

    @Mock
    private IngredientRepository ingredientRepository;

    @InjectMocks
    private RecipeService recipeService;

    private Recipe recipe;

    @BeforeEach
    void setUp() {
        recipe = new Recipe();
        recipe.id = 1L;
        recipe.name = "Pancakes";
        recipe.steps = List.of("Mix", "Fry");

        // empty ingredients list to simplify tests
        recipe.ingredients = new ArrayList<>();

        recipe.numberOfServings = 4;
    }

    @Test
    void getAll_returnsRecipesAsDTO() {
        when(recipeRepository.findAll()).thenReturn(List.of(recipe));

        var result = recipeService.getAll();

        assertEquals(1, result.size());
        assertEquals("Pancakes", result.get(0).getName());
        assertEquals(1L, result.get(0).getId());
    }

    @Test
    void getById_found() {
        when(recipeRepository.findAll()).thenReturn(List.of(recipe));

        RecipeDTO result = recipeService.getById(1L);

        assertNotNull(result);
        assertEquals("Pancakes", result.getName());
    }

    @Test
    void getById_notFound_throwsException() {
        when(recipeRepository.findAll()).thenReturn(List.of());

        assertThrows(ResponseStatusException.class,
                () -> recipeService.getById(1L));
    }

    //numberOfServings tests added when new attribute was added
    @Test
    void getAllMapsNumberOfServingsToDTO() {
        when(recipeRepository.findAll()).thenReturn(List.of(recipe));

        var result = recipeService.getAll();

        assertEquals(1, result.size());
        assertEquals(4, result.get(0).getNumberOfServings());
    }

    @Test
    void getByIdMapsNumberOfServingsToDTO() {
        when(recipeRepository.findAll()).thenReturn(List.of(recipe));

        RecipeDTO result = recipeService.getById(1L);

        assertNotNull(result);
        assertEquals(4, result.getNumberOfServings());
    }

    @Test
    void updateRecipe_updatesNumberOfServings() {
        Recipe existing = new Recipe();
        existing.id = 1L;
        existing.name = "Old";
        existing.steps = new ArrayList<>();
        existing.ingredients = new ArrayList<>();
        existing.numberOfServings = 1;

        RecipeDTO dto = new RecipeDTO();
        dto.setName("New");
        dto.setSteps(List.of("Step1"));
        dto.setIngredients(new ArrayList<>());
        dto.setNumberOfServings(6);

        when(recipeRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(recipeRepository.save(any(Recipe.class))).thenAnswer(inv -> inv.getArgument(0));

        RecipeDTO result = recipeService.updateRecipe(1L, dto);

        verify(recipeRepository).save(argThat(r -> r.numberOfServings == 6));
        /*
        line above basically ensures that after calling updateRecipe(), the service
        has to call recipeRepository.save(..) with a Recipe whose numberOfServings is 6
         */
        assertEquals(6, result.getNumberOfServings());
    }
}