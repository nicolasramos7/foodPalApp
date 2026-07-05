package server.service;

import commons.Ingredient;
import commons.Recipe;
import commons.RecipeIngredient;
import commons.Unit;
import commons.dto.RecipeDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import server.database.IngredientRepository;
import server.database.RecipeRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RecipeSearchServiceTest {

    @Mock
    private RecipeRepository recipeRepository;

    @Mock
    private IngredientRepository ingredientRepository;

    @InjectMocks
    private RecipeService recipeService;

    private Recipe pasta;
    private Recipe salad;

    @BeforeEach
    void setup() {
        pasta = recipeWithIngredients(
                1L,
                "Pasta Primavera",
                List.of("Boil water", "Add pasta", "Serve"),
                "Tomato", "Pasta"
        );

        salad = recipeWithIngredients(
                2L,
                "Green Salad",
                List.of("Chop lettuce", "Add tomato", "Serve"),
                "Lettuce", "Tomato"
        );
    }

    @Test
    void search_blankQuery_returnsAllRecipes() {
        when(recipeRepository.findAll()).thenReturn(List.of(pasta, salad));

        List<RecipeDTO> result = recipeService.search("   ");

        assertEquals(Set.of(1L, 2L), ids(result));
        verify(recipeRepository, times(1)).findAll();
        verify(recipeRepository, never()).searchToken(anyString());
    }

    @Test
    void search_nullQuery_returnsAllRecipes() {
        when(recipeRepository.findAll()).thenReturn(List.of(pasta, salad));

        List<RecipeDTO> result = recipeService.search(null);

        assertEquals(Set.of(1L, 2L), ids(result));
        verify(recipeRepository, times(1)).findAll();
        verify(recipeRepository, never()).searchToken(anyString());
    }

    @Test
    void search_singleToken_returnsRepoMatches() {
        when(recipeRepository.searchToken("tomato")).thenReturn(List.of(pasta, salad));

        List<RecipeDTO> result = recipeService.search("tomato");

        assertEquals(Set.of(1L, 2L), ids(result));
        verify(recipeRepository, times(1)).searchToken("tomato");
        verify(recipeRepository, never()).findAll();
    }

    @Test
    void search_multiToken_isAndSemantics() {
        when(recipeRepository.searchToken("tomato")).thenReturn(List.of(pasta, salad));
        when(recipeRepository.searchToken("water")).thenReturn(List.of(pasta));

        List<RecipeDTO> result = recipeService.search("tomato water");

        assertEquals(Set.of(1L), ids(result));
        verify(recipeRepository, times(1)).searchToken("tomato");
        verify(recipeRepository, times(1)).searchToken("water");
    }

    @Test
    void search_trimsAndSplits_multipleSpaces() {
        when(recipeRepository.searchToken("tomato")).thenReturn(List.of(pasta, salad));
        when(recipeRepository.searchToken("water")).thenReturn(List.of(pasta));

        List<RecipeDTO> result = recipeService.search("   tomato    water   ");

        assertEquals(Set.of(1L), ids(result));
        verify(recipeRepository).searchToken("tomato");
        verify(recipeRepository).searchToken("water");
    }

    @Test
    void search_stopsEarlyWhenNoMatches() {
        when(recipeRepository.searchToken("tomato")).thenReturn(List.of());
        // if your service short-circuits correctly, it should never ask for "water"
        List<RecipeDTO> result = recipeService.search("tomato water");

        assertTrue(result.isEmpty());
        verify(recipeRepository, times(1)).searchToken("tomato");
        verify(recipeRepository, never()).searchToken("water");
    }

    private static Set<Long> ids(List<RecipeDTO> dtos) {
        return dtos.stream().map(RecipeDTO::getId).collect(Collectors.toSet());
    }

    private static Recipe recipeWithIngredients(long id, String name, List<String> steps, String... ingredientNames) {
        Recipe r = new Recipe();
        r.id = id;
        r.name = name;
        r.steps = new ArrayList<>(steps);
        r.ingredients = new ArrayList<>();

        long riId = 1;
        for (String ingName : ingredientNames) {
            Ingredient ing = new Ingredient();
            ing.name = ingName;
            ing.protein = 0;
            ing.fat = 0;
            ing.carbs = 0;

            RecipeIngredient ri = new RecipeIngredient();
            ri.id = riId++;
            ri.ingredient = ing;
            ri.amount = 1;
            ri.unit = Unit.GRAMS;

            r.ingredients.add(ri);
        }
        return r;
    }
}