package client.scenes;

import client.api.ServerApi;
import commons.dto.RecipeDTO;
import commons.dto.RecipeIngredientDTO;
import javafx.collections.FXCollections;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class AddRecipeControllerTest {

    // Fake ServerApi to capture calls
    static class FakeServerApi extends ServerApi {
        boolean addRecipeCalled = false;
        RecipeDTO passedRecipe;

        FakeServerApi() {
            super(null); // don't need real config
        }
        @Override
        public RecipeDTO addRecipe(RecipeDTO recipe) {
            addRecipeCalled = true;
            passedRecipe = recipe;
            return recipe;
        }
    }
    // Fake MainCtrl to capture navigation
    static class FakeMainCtrl extends MainCtrl {
        boolean overviewShown = false;

        @Override
        public void showOverview() {
            overviewShown = true;
        }
    }
    // Test that the controller can be constructed
    @Test
    void constructorCreatesController() {
        FakeServerApi serverApi = new FakeServerApi();
        FakeMainCtrl mainCtrl = new FakeMainCtrl();

        AddRecipeController controller = new AddRecipeController(serverApi, mainCtrl);
        assertNotNull(controller);
    }


    // Test cancel navigates to overview
    @Test
    void onCancelNavigatesToOverview() {
        FakeServerApi serverApi = new FakeServerApi();
        FakeMainCtrl mainCtrl = new FakeMainCtrl();
        AddRecipeController controller = new AddRecipeController(serverApi, mainCtrl);

        controller.onCancel();
        assertTrue(mainCtrl.overviewShown);
    }
}
