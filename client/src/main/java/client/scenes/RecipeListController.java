package client.scenes;

import client.api.ServerApi;
import client.ui.ScreenManager;
import com.google.inject.Inject;
import commons.dto.RecipeDTO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.KeyCode;

import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

public class RecipeListController implements Initializable {

    @Inject
    private ServerApi serverApi;

    @Inject
    private ScreenManager screenManager;

    private List<RecipeDTO> recipes;

    @FXML
    private ListView<String> recipeListView;

    @FXML
    private Button addButton;

    @FXML
    private Button removeButton;

    @FXML
    private Button editButton;

    @FXML
    private Button refreshButton;

    @FXML
    private Button favoritesButton;

    @FXML
    private TextField searchBar;

    private boolean showingFavoritesOnly = false;

    private final client.utils.LocalFavoritesConfig favoritesConfig =
            new client.utils.LocalFavoritesConfig(
                    client.utils.ConfigPathLocator.findFavoritesConfigOrCreate());

    /**
     * Creates a new RecipeListController with the given server API and screen manager.
     *
     * @param serverApi      the API used to communicate with the server
     * @param screenManager  the screen manager for navigating between views
     */

    @Inject
    public RecipeListController(ServerApi serverApi, ScreenManager screenManager) {
        this.serverApi = serverApi;
        this.screenManager = screenManager;
    }

    /**
     * initialize components' function
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupButtonEvents();
        setupListViewDoubleClick();
        setupSearchBarKeyHandler();
        refresh();
    }

    /**
     * FIX 2: De navigatie methode aanpassen om de ID te gebruiken,
     * consistent met MainCtrl/ScreenManager.
     * @param recipe recipe object
     */
    private void openRecipeDetail(RecipeDTO recipe) {
        System.out.println("open detail");
        screenManager.showDetail(recipe.getId());
    }

    /**
     * refresh
     */
    @FXML
    public void refresh() {
        try {
            this.recipes = serverApi.getRecipes();
            ObservableList<String> names = FXCollections.observableArrayList();

            for (RecipeDTO recipe : recipes) {
                // Add star emoji for favorites
                String displayName = favoritesConfig.isFavorite(recipe.getId())
                        ? "⭐ " + recipe.getName()
                        : recipe.getName();
                names.add(displayName);
            }

            recipeListView.setItems(names);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * open addRecipe Scene
     */
    public void addRecipe() {
        screenManager.showAdd();
        System.out.println("recipe added");
    }
    /**
     * Opens the detail view for the currently selected recipe so it can be edited.
     */

    @FXML
    public void editRecipe() {
        int index = recipeListView.getSelectionModel().getSelectedIndex();
        if(index < 0 || index >= recipes.size()) return;

        RecipeDTO selected = recipes.get(index);
        screenManager.showDetail(selected.getId()); // <-- unified screen
    }

    /**
     * Removes the currently selected recipe after confirming with the user.
     * Also removes it from favorites and the server, then refreshes the recipe list.
     */

    @FXML
    public void removeRecipe() {
        int index = recipeListView.getSelectionModel().getSelectedIndex();

        if(index < 0 || index >= recipes.size()) {
            return;
        }

        RecipeDTO selectedRecipe = recipes.get(index);

        // Optional: confirmation dialog
        Alert confirm = new Alert(
                Alert.AlertType.CONFIRMATION,
                "Delete recipe \"" + selectedRecipe.getName() + "\"?",
                ButtonType.OK, ButtonType.CANCEL
        );
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isEmpty() || result.get() != ButtonType.OK) {
            return;
        }

        try {
            long idToDelete = selectedRecipe.getId();
            favoritesConfig.removeFavorite(idToDelete);

            // Call the server
            serverApi.deleteRecipe(idToDelete);

            // Reload list from server
            refresh();
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR,
                    "Failed to delete recipe: " + e.getMessage()).showAndWait();
        }
    }

    /**
     * method is bound with searchBar. method will search the recipes that is given by user.
     * this searchBar can find recipe with similar pattern,such as
     * user type "pa" the result might be pasta, pancake...
     * @param keyEvent key listener
     */
    public void search(KeyEvent keyEvent) {
        String query = searchBar.getText().trim();

        if (query.isEmpty()) {
            if (showingFavoritesOnly) {
                showFavoritesOnly();
            } else {
                refresh();
            }
            return;
        }

        try {
            // Call server API to get recipes by name
            List<RecipeDTO> filteredRecipes = serverApi.searchRecipes(query);

            // If favorites filter is on, also filter by favorite
            if (showingFavoritesOnly) {
                filteredRecipes = filteredRecipes.stream()
                        .filter(r -> favoritesConfig.isFavorite(r.getId()))
                        .toList();
            }

            // Update your ListView
            ObservableList<String> names = FXCollections.observableArrayList();
            for (RecipeDTO recipe : filteredRecipes) {
                // Add star emoji for favorites
                String displayName = favoritesConfig.isFavorite(recipe.getId())
                        ? "⭐ " + recipe.getName()
                        : recipe.getName();
                names.add(displayName);
            }
            recipeListView.setItems(names);

            // Update the recipes list so double-click still works
            this.recipes = filteredRecipes;

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Toggle between showing all recipes and favorites only
     */
    @FXML
    public void toggleFavoritesFilter() {
        showingFavoritesOnly = !showingFavoritesOnly;

        if (showingFavoritesOnly) {
            favoritesButton.setText("Show All");
            showFavoritesOnly();
        } else {
            favoritesButton.setText("Show Favorites");
            refresh();
        }
    }

    /**
     * Show only favorite recipes
     */
    private void showFavoritesOnly() {
        try {
            // Filter to show only favorites
            List<RecipeDTO> favoriteRecipes = recipes.stream()
                    .filter(r -> favoritesConfig.isFavorite(r.getId()))
                    .toList();

            ObservableList<String> names = FXCollections.observableArrayList();
            for (RecipeDTO recipe : favoriteRecipes) {
                // Add star emoji for favorites
                String displayName = "⭐ " + recipe.getName();
                names.add(displayName);
            }

            recipeListView.setItems(names);

            // Update recipes list so double-click works
            this.recipes = favoriteRecipes;

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Handle button events
     */
    private void setupButtonEvents() {
        addButton.setOnAction(event -> addRecipe());
        removeButton.setOnAction(event -> removeRecipe());
    }

    /**
     * set up double click event on viewlist (recipeList)
     */
    private void setupListViewDoubleClick() {
        recipeListView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                int index = recipeListView.getSelectionModel().getSelectedIndex();
                if (index >= 0 && index < recipes.size()) {
                    RecipeDTO selectedRecipe = recipes.get(index);
                    openRecipeDetail(selectedRecipe);
                }
            }
        });
    }

    /**
     * Opens the ingredients window
     */
    @FXML
    private void openIngredients() {
        screenManager.showIngredients();
    }

    /**
     * Setup ESC key handler for search bar
     */
    private void setupSearchBarKeyHandler() {
        searchBar.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                searchBar.clear();
                if (showingFavoritesOnly) {
                    showFavoritesOnly();
                } else {
                    refresh();
                }
            }
        });
    }
}