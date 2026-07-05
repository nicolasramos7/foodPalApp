package client.ui;

import client.scenes.MainCtrl;
import com.google.inject.Inject;

public class ScreenManager {
    /**
     * Host interface for different screens in the application.
     */
    interface ScreenHost {
        /**
         * Unused
         */
        void showAdd();
        /** Show the recipe overview screen. */
        void showOverview();
        /**
         * Show the detail view of a recipe.
         *
         * @param id the ID of the recipe
         */
        void showRecipeDetail(long id);
        /** Show the ingredients list screen. */

        void showIngredients();
        /**
         * Show the detail view of an ingredient.
         *
         * @param id the ID of the ingredient
         */
        void showIngredientDetail(long id);
    }

    private final ScreenHost host;
    /**
     * Constructs a ScreenManager with the given main controller.
     *
     * @param mainCtrl the main controller used to show screens
     */
    @Inject
    public ScreenManager(MainCtrl mainCtrl) {
        this(new ScreenHost() {
            @Override
            public void showOverview() {
                mainCtrl.showOverview();
            }

            @Override
            public void showAdd() {
                // MainCtrl exposes a static showAddRecipe(); call it directly on the class
                MainCtrl.showAddRecipe();
            }

            @Override
            public void showRecipeDetail(long id) {
                mainCtrl.showRecipeDetail(id);
            }

            @Override
            public void showIngredients() {
                mainCtrl.showIngredients();
            }

            @Override
            public void showIngredientDetail(long id) {
                mainCtrl.showIngredientDetail(id);
            }
        });
    }
    /**
     * Constructs a ScreenManager with a given screen host.
     *
     * @param host the ScreenHost implementation to delegate screen operations to
     */
    ScreenManager(ScreenHost host) {
        this.host = host;
    }
    /**
     * Shows the screen corresponding to the given {@link Screens} enum.
     *
     * @param screen the screen to display
     * @throws IllegalArgumentException if the screen is unknown
     */
    public void show(Screens screen) {
        switch (screen) {
            case LIST -> host.showOverview();
            default -> throw new IllegalArgumentException("Unknown screen: " + screen);
        }
    }
    /**
     * Shows the overview/list of recipes screen.
     */
    public void showList() {
        host.showOverview();
    }
    /**
     * Shows the "Add Recipe" screen.
     */
    public void showAdd() {                       // removed @Override (not overriding anything)
        MainCtrl.showAddRecipe();
    }
    /**
     * Shows the detail view for a specific recipe.
     *
     * @param recipeId the ID of the recipe to display
     */
    public void showDetail(long recipeId) {
        host.showRecipeDetail(recipeId);
    }
    /**
     * Shows the list of ingredients screen.
     */
    public void showIngredients() {
        host.showIngredients();
    }




    /**
     * Shows the detail view for a specific ingredient.
     *
     * @param id the ID of the ingredient to display
     */
    public void showIngredientDetail(long id) {
        host.showIngredientDetail(id);
    }
}

