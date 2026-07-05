package client.scenes;

import com.google.inject.Singleton;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.util.Pair;


@Singleton
public class TempCtrl {


    private Stage primaryStage;


    private RecipeListController overviewCtrl;
    private Scene overview;


    private AddRecipeCtrl2 addCtrl;
    private Scene add;


    // new
    private RecipeDetailController detailCtrl;
    private Scene detail;
    /**
     * Initializes the primary stage and sets up the add-recipe scene.
     *
     * @param primaryStage the main application stage
     * @param add          the add-recipe controller and its root node
     */
    public void initialize(Stage primaryStage,
                           Pair<AddRecipeCtrl2, Parent> add) {


        this.primaryStage = primaryStage;

        this.add = new Scene(add.getValue());

        showAdd();
    }

    /**
     * Not used anymore
     */
    public void showOverview() {

//        primaryStage.setTitle("FoodPal: Recipes"); // FIX 3: Correcte titel
//        primaryStage.setScene(overview);
//
//
//        overviewCtrl.refresh(); // FIX 4: Roep refresh aan op de RecipeListController
//
//
//        if (!primaryStage.isShowing()) {
//            primaryStage.show();
//        }
    }
    /**
     * Shows the add-recipe scene.
     */
    public void showAdd() {
        primaryStage.setTitle("Add Recipe");
        primaryStage.setScene(add);
        primaryStage.show();
    }

    /**
     * Shows the detail view for a specific recipe.
     *
     * @param recipeId the id of the recipe to display
     */
    public void showRecipeDetail(long recipeId) {
//        primaryStage.setTitle("Recipe Details");
//        primaryStage.setScene(detail);
//        detailCtrl.setRecipeId(recipeId);
    }
}
