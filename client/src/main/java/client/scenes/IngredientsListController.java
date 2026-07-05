package client.scenes;

import client.api.ServerApi;
import client.ui.ScreenManager;
import com.google.inject.Inject;
import commons.dto.IngredientDTO;
import commons.dto.IngredientUsageDTO;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.List;
import java.util.Optional;

/**
 * Controller for the Ingredients List scene.
 * <p>
 * This class manages displaying all ingredients in a ListView,
 * allows adding new ingredients, deleting existing ones,
 * and navigating to the ingredient detail screen.
 */
public class IngredientsListController {

    /** ListView displaying all ingredients. */
    @FXML
    private ListView<IngredientDTO> ingredientListView;

    /** API for server communication. */
    private final ServerApi serverApi;

    /** Screen manager for navigation between screens. */
    private final ScreenManager screenManager;

    /**
     * Constructor with dependency injection.
     *
     * @param serverApi     API utility for server communication
     * @param screenManager Screen manager for navigation
     */
    @Inject
    public IngredientsListController(ServerApi serverApi, ScreenManager screenManager) {
        this.serverApi = serverApi;
        this.screenManager = screenManager;
    }

    /**
     * Initializes the controller. Loads ingredients from the server
     * and sets up double-click behavior to open ingredient details.
     */
    @FXML
    public void initialize() {
        loadIngredients();

        ingredientListView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                IngredientDTO selected =
                        ingredientListView.getSelectionModel().getSelectedItem();

                if (selected != null) {
                    screenManager.showIngredientDetail(selected.getId());
                }
            }
        });
    }

    /**
     * Refreshes the ingredient list when the screen becomes visible again.
     */
    public void refresh() {
        loadIngredients();
    }

    /**
     * Loads all ingredients from the server and populates the ListView.
     * Sets up a cell factory to display ingredient names.
     */
    private void loadIngredients() {
        try {
            List<IngredientDTO> ingredients = serverApi.getAllIngredients();

            ingredientListView.setItems(
                    FXCollections.observableArrayList(ingredients)
            );

            ingredientListView.setCellFactory(lv -> new ListCell<>() {
                @Override
                protected void updateItem(IngredientDTO item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? null : item.getName());
                }
            });

        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Failed to load ingredients")
                    .showAndWait();
        }
    }

    /**
     * Handles deleting the selected ingredient.
     * Prompts the user for confirmation and shows usage information
     * before deletion. Updates the ListView after deletion.
     */
    @FXML
    private void onDelete() {
        IngredientDTO selected = ingredientListView.getSelectionModel().getSelectedItem();

        if (selected == null) {
            new Alert(Alert.AlertType.WARNING, "Please select an ingredient to delete.")
                    .showAndWait();
            return;
        }

        try {
            IngredientUsageDTO usage = serverApi.getIngredientUsage(selected.getId());

            String message;
            if (usage.getRecipeCount() == 0) {
                message = "Are you sure you want to delete \"" + selected.getName() + "\"?\n\n"
                        + "This ingredient is not used in any recipes.";
            } else {
                String recipeList = String.join(", ", usage.getRecipeNames());
                message = "Are you sure you want to delete \"" + selected.getName() + "\"?\n\n"
                        + "⚠️ This ingredient is used in " + usage.getRecipeCount()
                        + " recipe(s):\n"
                        + recipeList + "\n\n"
                        + "It will be removed from all these recipes!";
            }

            Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION, message,
                    ButtonType.YES, ButtonType.NO);
            confirmAlert.setTitle("Confirm Deletion");
            confirmAlert.setHeaderText("Delete Ingredient?");

            Optional<ButtonType> result = confirmAlert.showAndWait();

            if (result.isPresent() && result.get() == ButtonType.YES) {
                serverApi.deleteIngredient(selected.getId());
                loadIngredients();
                new Alert(Alert.AlertType.INFORMATION,
                        "Ingredient \"" + selected.getName() + "\" deleted successfully.")
                        .showAndWait();
            }

        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR,
                    "Failed to delete ingredient: " + e.getMessage()).showAndWait();
        }
    }

    /**
     * Handles adding a new ingredient.
     * Prompts the user for name, protein, fat, and carb values,
     * creates the ingredient on the server, and refreshes the ListView.
     */
    @FXML
    private void onAddIngredient() {

        TextInputDialog nameDialog = new TextInputDialog();
        nameDialog.setTitle("Create Ingredient");
        nameDialog.setHeaderText("Enter ingredient name");
        nameDialog.setContentText("Name:");

        Optional<String> nameOpt = nameDialog.showAndWait();
        if (nameOpt.isEmpty()) return;

        String name = nameOpt.get().trim();
        if (name.isEmpty()) {
            new Alert(Alert.AlertType.ERROR, "Name cannot be empty.").showAndWait();
            return;
        }

        Double protein = promptDouble("Protein per 100g (g):");
        if (protein == null) return;

        Double fat = promptDouble("Fat per 100g (g):");
        if (fat == null) return;

        Double carbs = promptDouble("Carbs per 100g (g):");
        if (carbs == null) return;

        try {
            IngredientDTO dto = new IngredientDTO(0, name, protein, fat, carbs);
            serverApi.createIngredient(dto);
            loadIngredients();
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR,
                    "Failed to create ingredient: " + e.getMessage())
                    .showAndWait();
        }
    }

    /**
     * Prompts the user for a non-negative double value.
     *
     * @param label the prompt message
     * @return the entered double value, or null if invalid or cancelled
     */
    private Double promptDouble(String label) {
        TextInputDialog d = new TextInputDialog("0");
        d.setTitle("Create Ingredient");
        d.setHeaderText(label);
        d.setContentText("Value:");

        Optional<String> s = d.showAndWait();
        if (s.isEmpty()) return null;

        try {
            double val = Double.parseDouble(s.get().trim());
            if (val < 0) throw new NumberFormatException();
            return val;
        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.ERROR,
                    "Value must be a number (non-negative)").showAndWait();
            return null;
        }
    }

    /**
     * Navigates back to the main ingredients list screen.
     */
    @FXML
    void onBack() {
        screenManager.showList();
    }
}
