package client.scenes;

import com.google.inject.Singleton;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.util.Pair;

/**
 * Main controller for scene navigation in the application.
 * <p>
 * Manages switching between recipe overview, add recipe, recipe detail,
 * ingredients list, and ingredient detail screens.
 * It holds references to controllers and their corresponding scenes.
 */
@Singleton
public class MainCtrl {

    /** The primary stage of the application. */
    private static Stage primaryStage;

    /** Controller and scene for recipe overview. */
    private RecipeListController overviewCtrl;
    private Scene overview;

    /** Controller and scene for adding a new recipe. */
    private static AddRecipeController addCtrl;
    private static Scene add;

    /** Controller and scene for recipe details. */
    private RecipeDetailController detailCtrl;
    private Scene detail;

    /** Controller and scene for ingredients list. */
    private IngredientsListController ingredientsCtrl;
    private Scene ingredients;

    /** Controller and scene for ingredient details. */
    private IngredientDetailController ingredientDetailCtrl;
    private Scene ingredientDetail;

    /**
     * Initializes the main controller with all required scenes and their controllers.
     *
     * @param primaryStage       the main application stage
     * @param overview           pair of overview controller and root node
     * @param add                pair of add recipe controller and root node
     * @param detail             pair of recipe detail controller and root node
     * @param ingredients        pair of ingredients list controller and root node
     * @param ingredientDetail   pair of ingredient detail controller and root node
     */
    public void initialize(Stage primaryStage,
                           Pair<RecipeListController, Parent> overview,
                           Pair<AddRecipeController, Parent> add,
                           Pair<RecipeDetailController, Parent> detail,
                           Pair<IngredientsListController, Parent> ingredients,
                           Pair<IngredientDetailController, Parent> ingredientDetail) {

        MainCtrl.primaryStage = primaryStage;

        this.overviewCtrl = overview.getKey();
        this.overview = new Scene(overview.getValue());

        this.addCtrl = add.getKey();
        MainCtrl.add = new Scene(add.getValue());

        this.detailCtrl = detail.getKey();
        this.detail = new Scene(detail.getValue());

        this.ingredientsCtrl = ingredients.getKey();
        this.ingredients = new Scene(ingredients.getValue());

        this.ingredientDetailCtrl = ingredientDetail.getKey();
        this.ingredientDetail = new Scene(ingredientDetail.getValue());
    }

    /**
     * Shows the recipe overview screen and refreshes its data.
     */
    public void showOverview() {
        primaryStage.setTitle("FoodPal: Recipes");
        primaryStage.setScene(overview);
        overviewCtrl.refresh();

        if (!primaryStage.isShowing()) {
            primaryStage.show();
        }
    }

    /**
     * Shows the add recipe screen.
     * Resets the form and refreshes the ingredient list.
     */
    public static void showAddRecipe() {
        addCtrl.resetForm();
        addCtrl.refreshIngredients();
        primaryStage.setTitle("Add Recipe");
        primaryStage.setScene(add);

        if (!primaryStage.isShowing()) {
            primaryStage.show();
        }
    }

    /**
     * Shows the recipe detail screen for the given recipe ID.
     *
     * @param recipeId the ID of the recipe to display
     */
    public void showRecipeDetail(long recipeId) {
        primaryStage.setTitle("Recipe Details");
        detailCtrl.setRecipeId(recipeId);
        primaryStage.setScene(detail);

        if (!primaryStage.isShowing()) {
            primaryStage.show();
        }
    }

    /**
     * Shows the ingredients list screen and refreshes the list.
     */
    public void showIngredients() {
        primaryStage.setTitle("Ingredients");
        primaryStage.setScene(ingredients);

        ingredientsCtrl.refresh();

        if (!primaryStage.isShowing()) {
            primaryStage.show();
        }
    }

    /**
     * Returns the primary stage of the application.
     *
     * @return the primary Stage
     */
    public Stage getPrimaryStage() {
        return primaryStage;
    }

    /**
     * Shows the ingredient detail screen for the given ingredient ID.
     *
     * @param ingredientId the ID of the ingredient to display
     */
    public void showIngredientDetail(long ingredientId) {
        primaryStage.setTitle("Ingredient Details");
        ingredientDetailCtrl.setIngredientId(ingredientId);
        primaryStage.setScene(ingredientDetail);

        if (!primaryStage.isShowing()) {
            primaryStage.show();
        }
    }
}
