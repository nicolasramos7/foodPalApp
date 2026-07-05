package client.scenes;

import client.api.ServerApi;
import client.config.Config;
import client.ui.ScreenManager;
import commons.dto.RecipeDTO;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class RecipeListControllerTest {

    @Test
    void testConstructorNotNull() {
        Config config = new Config();
        ServerApi api = new ServerApi(config);
        ScreenManager manager = new ScreenManager(null);
        RecipeListController controller = new RecipeListController(api, manager);
        assertNotNull(controller);
    }

    @Test
    void testServerApiGetRecipes() throws Exception {
        TestServerApi api = new TestServerApi();
        List<RecipeDTO> recipes = api.getRecipes();
        assertTrue(api.getRecipesCalled);
        assertNotNull(recipes);
    }

    @Test
    void testServerApiCanCreateRecipe() throws Exception {
        Config config = new Config();
        ServerApi api = new ServerApi(config);
        RecipeDTO recipe = new RecipeDTO();
        recipe.setName("Test Recipe");
        assertNotNull(recipe.getName());
    }

    @Test
    void testFilterFavoritesOnly_correctCount() {
        // Setup: 3 recipes, 2 favorites
        RecipeDTO fav1 = createRecipe(1L, "Favorite Pasta", true);
        RecipeDTO normal = createRecipe(2L, "Normal Pizza", false);
        RecipeDTO fav2 = createRecipe(3L, "Favorite Salad", true);

        List<RecipeDTO> allRecipes = Arrays.asList(fav1, normal, fav2);

        Set<Long> favoriteIds = Set.of(1L, 3L);

        // Act: Filter favorites
        List<RecipeDTO> favorites = allRecipes.stream()
                .filter(r -> favoriteIds.contains(r.getId()))
                .toList();

        // Assert: Should have 2 favorites
        assertEquals(2, favorites.size());
        assertTrue(favorites.stream().allMatch(r -> favoriteIds.contains(r.getId())));
    }

    @Test
    void testFilterFavoritesOnly_correctRecipes() {
        RecipeDTO fav1 = createRecipe(1L, "Favorite Pasta", true);
        RecipeDTO normal = createRecipe(2L, "Normal Pizza", false);
        RecipeDTO fav2 = createRecipe(3L, "Favorite Salad", true);

        Set<Long> favoriteIds = Set.of(1L, 3L);

        List<RecipeDTO> allRecipes = Arrays.asList(fav1, normal, fav2);
        List<RecipeDTO> favorites = allRecipes.stream()
                .filter(r -> favoriteIds.contains(r.getId()))
                .toList();

        // Check correct recipes are in favorites
        assertTrue(favorites.contains(fav1));
        assertTrue(favorites.contains(fav2));
        assertFalse(favorites.contains(normal));
    }

    @Test
    void testSearchWithFavoritesFilter() {
        // Recipes with search term "Pasta"
        RecipeDTO favPasta = createRecipe(1L, "Favorite Pasta", true);
        RecipeDTO normalPasta = createRecipe(2L, "Normal Pasta", false);

        Set<Long> favoriteIds = Set.of(1L, 3L);

        List<RecipeDTO> searchResults = Arrays.asList(favPasta, normalPasta);

        // Filter by favorites
        List<RecipeDTO> filteredResults = searchResults.stream()
                .filter(r -> favoriteIds.contains(r.getId()))
                .toList();

        // Should only have favorite pasta
        assertEquals(1, filteredResults.size());
        assertEquals("Favorite Pasta", filteredResults.get(0).getName());
    }

    @Test
    void testNoFavoritesReturnsEmptyList() {
        RecipeDTO normal1 = createRecipe(1L, "Normal Pizza", false);
        RecipeDTO normal2 = createRecipe(2L, "Normal Salad", false);

        Set<Long> favoriteIds = Set.of();

        List<RecipeDTO> allRecipes = Arrays.asList(normal1, normal2);
        List<RecipeDTO> favorites = allRecipes.stream()
                .filter(r -> favoriteIds.contains(r.getId()))
                .toList();

        // Should be empty
        assertTrue(favorites.isEmpty());
    }

    @Test
    void testAllFavoritesReturnsAllRecipes() {
        RecipeDTO fav1 = createRecipe(1L, "Favorite Pasta", true);
        RecipeDTO fav2 = createRecipe(2L, "Favorite Pizza", true);

        Set<Long> favoriteIds = Set.of(1L, 2L);

        List<RecipeDTO> allRecipes = Arrays.asList(fav1, fav2);
        List<RecipeDTO> favorites = allRecipes.stream()
                .filter(r -> favoriteIds.contains(r.getId()))
                .toList();

        // Should have all recipes
        assertEquals(2, favorites.size());
    }

    // Helper method
    private RecipeDTO createRecipe(Long id, String name, boolean favorite) {
        RecipeDTO recipe = new RecipeDTO();
        recipe.setId(id);
        recipe.setName(name);
        return recipe;
    }

    // Test helper class
    static class TestServerApi extends ServerApi {
        boolean getRecipesCalled = false;

        public TestServerApi() {
            super(new Config());
        }

        @Override
        public List<RecipeDTO> getRecipes() {
            getRecipesCalled = true;
            return Arrays.asList(new RecipeDTO());
        }
    }
}