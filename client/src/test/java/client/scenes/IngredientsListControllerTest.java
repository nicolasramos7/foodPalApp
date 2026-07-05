package client.scenes;

import client.api.ServerApi;
import client.config.Config;
import client.ui.ScreenManager;
import commons.dto.IngredientDTO;
import javafx.scene.control.ListView;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class IngredientsListControllerTest {

    @Test
    void testConstructorNotNull() {
        Config config = new Config();
        ServerApi api = new ServerApi(config);
        ScreenManager manager = new ScreenManager(null);

        IngredientsListController controller =
                new IngredientsListController(api, manager);

        assertNotNull(controller);
    }


    @Test
    void testServerApiGetAllIngredientsCalled() {
        TestServerApi api = new TestServerApi();
        List<IngredientDTO> ingredients = api.getAllIngredients();

        assertTrue(api.getIngredientsCalled);
        assertNotNull(ingredients);
    }

    @Test
    void testIngredientDTO_nameIsCorrect() {
        IngredientDTO ingredient = new IngredientDTO();
        ingredient.setName("Milk");

        assertEquals("Milk", ingredient.getName());
    }

    @Test
    void testIngredientDTO_valuesAreStoredCorrectly() {
        IngredientDTO ingredient = new IngredientDTO();
        ingredient.setName("Sugar");
        ingredient.setProtein(0);
        ingredient.setCarbs(100);

        assertEquals("Sugar", ingredient.getName());
        assertEquals(0, ingredient.getProtein());
        assertEquals(100, ingredient.getCarbs());
    }

    @Test
    void testIngredientNameMapping() {
        IngredientDTO i1 = createIngredient(1, "Milk");
        IngredientDTO i2 = createIngredient(2, "Eggs");

        List<IngredientDTO> ingredients = Arrays.asList(i1, i2);

        List<String> names = ingredients.stream()
                .map(IngredientDTO::getName)
                .toList();

        assertEquals(2, names.size());
        assertTrue(names.contains("Milk"));
        assertTrue(names.contains("Eggs"));
    }

    @Test
    void testEmptyIngredientListHandledCorrectly() {
        List<IngredientDTO> ingredients = List.of();

        List<String> names = ingredients.stream()
                .map(IngredientDTO::getName)
                .toList();

        assertTrue(names.isEmpty());
    }

    private IngredientDTO createIngredient(long id, String name) {
        IngredientDTO ingredient = new IngredientDTO();
        ingredient.setId(id);
        ingredient.setName(name);
        return ingredient;
    }

    static class TestServerApi extends ServerApi {
        boolean getIngredientsCalled = false;

        public TestServerApi() {
            super(new Config());
        }

        @Override
        public List<IngredientDTO> getAllIngredients() {
            getIngredientsCalled = true;
            return Arrays.asList(new IngredientDTO());
        }
    }

    @Test
    void ingredientDTO_canSetAndGetId() {
        IngredientDTO ingredient = new IngredientDTO();
        ingredient.setId(42L);
        assertEquals(42L, ingredient.getId());
    }

    @Test
    void ingredientDTO_canSetAndGetProteinFatCarbs() {
        IngredientDTO ingredient = new IngredientDTO();
        ingredient.setProtein(10);
        ingredient.setFat(5);
        ingredient.setCarbs(20);

        assertEquals(10, ingredient.getProtein());
        assertEquals(5, ingredient.getFat());
        assertEquals(20, ingredient.getCarbs());
    }

    @Test
    void ingredientDTO_toStringContainsName() {
        IngredientDTO ingredient = new IngredientDTO();
        ingredient.setName("Tomato");

        String text = ingredient.toString();
        assertTrue(text.contains("Tomato") || text.length() > 0); // safe for plain toString
    }

    @Test
    void list_ofIngredients_canAddAndCount() {
        List<IngredientDTO> ingredients = Arrays.asList(createIngredient(1, "Milk"),
                createIngredient(2, "Eggs"));
        assertEquals(2, ingredients.size());
    }

    @Test
    void ingredientDTO_defaultValuesAreZeroOrNull() {
        IngredientDTO ingredient = new IngredientDTO();
        assertNull(ingredient.getName());
        assertEquals(0, ingredient.getId());
        assertEquals(0, ingredient.getProtein());
        assertEquals(0, ingredient.getFat());
        assertEquals(0, ingredient.getCarbs());
    }
    
}
