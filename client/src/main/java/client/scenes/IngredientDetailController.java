package client.scenes;

import client.api.ServerApi;
import client.ui.ScreenManager;
import com.google.inject.Inject;
import commons.dto.IngredientDTO;
import commons.dto.IngredientUsageDTO;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.util.Optional;

/**
 * Controller for the Ingredient Detail scene.
 * <p>
 * This class manages displaying detailed information about a single ingredient,
 * including its nutritional values, calories, usage in recipes, and allows
 * editing of name and nutrition values.
 */
public class IngredientDetailController {

    /** Label displaying the ingredient name. */
    @FXML
    Label titleLabel;

    /** Label displaying protein content. */
    @FXML
    Label proteinLabel;

    /** Label displaying fat content. */
    @FXML
    Label fatLabel;

    /** Label displaying carbohydrate content. */
    @FXML
    Label carbsLabel;

    /** Label displaying calculated calories. */
    @FXML
    Label caloriesLabel;

    /** Label displaying usage information (recipes where ingredient is used). */
    @FXML
    Label usageLabel;

    /** API utility for server communication. */
    private final ServerApi api;

    /** Screen manager for scene switching. */
    private final ScreenManager screenManager;

    /** The currently loaded ingredient. */
    private IngredientDTO currentIngredient;

    /**
     * Constructor with dependency injection.
     *
     * @param api           API utility for server communication
     * @param screenManager Screen manager for navigation
     */
    @Inject
    public IngredientDetailController(ServerApi api, ScreenManager screenManager) {
        this.api = api;
        this.screenManager = screenManager;
    }

    /**
     * Loads an ingredient by its ID and refreshes the display.
     *
     * @param ingredientId ID of the ingredient to load
     */
    public void setIngredientId(long ingredientId) {
        try {
            currentIngredient = api.getIngredient(ingredientId);
            refreshDisplay();
        } catch (Exception e) {
            titleLabel.setText("Failed to load ingredient");
        }
    }

    /**
     * Updates all UI labels to show the current ingredient's data,
     * including nutritional values, calories, and recipe usage.
     */
    private void refreshDisplay() {
        try {
            titleLabel.setText(currentIngredient.getName());
            proteinLabel.setText("Protein: " + currentIngredient.getProtein() + " g");
            fatLabel.setText("Fat: " + currentIngredient.getFat() + " g");
            carbsLabel.setText("Carbs: " + currentIngredient.getCarbs() + " g");
            caloriesLabel.setText("Calories: " + currentIngredient.getCalories() + " kcal");

            IngredientUsageDTO usage = api.getIngredientUsage(currentIngredient.getId());
            if (usage.getRecipeCount() == 0) {
                usageLabel.setText("Not used in any recipes");
                usageLabel.setStyle("-fx-text-fill: gray;");
            } else {
                String recipeList = String.join(", ", usage.getRecipeNames());
                usageLabel.setText("Used in " + usage.getRecipeCount() + " recipe(s): " +
                        recipeList);
                usageLabel.setStyle("-fx-text-fill: #2196F3;");
            }
        } catch (Exception e) {
            usageLabel.setText("Failed to load usage info");
        }
    }

    /**
     * Opens a dialog allowing the user to edit the protein, fat, and carb values
     * for the current ingredient. Updates are sent to the server and display refreshed.
     */
    @FXML
    public void onEditNutrition() {
        if (currentIngredient == null) return;

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Edit Nutrition");
        dialog.setHeaderText("Edit nutrition for " + currentIngredient.getName()
                + "\n(Calories are calculated automatically)");

        ButtonType saveButton = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButton, ButtonType.CANCEL);

        TextField proteinField =
                new TextField(String.valueOf(currentIngredient.getProtein()));
        TextField fatField =
                new TextField(String.valueOf(currentIngredient.getFat()));
        TextField carbsField =
                new TextField(String.valueOf(currentIngredient.getCarbs()));

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        grid.addRow(0, new Label("Protein (g):"), proteinField);
        grid.addRow(1, new Label("Fat (g):"), fatField);
        grid.addRow(2, new Label("Carbs (g):"), carbsField);

        dialog.getDialogPane().setContent(grid);

        dialog.showAndWait().ifPresent(result -> {
            if (result == saveButton) {
                try {
                    currentIngredient.setProtein(
                            Double.parseDouble(proteinField.getText()));
                    currentIngredient.setFat(
                            Double.parseDouble(fatField.getText()));
                    currentIngredient.setCarbs(
                            Double.parseDouble(carbsField.getText()));

                    currentIngredient = api.updateIngredient(currentIngredient);
                    refreshDisplay();

                    new Alert(Alert.AlertType.INFORMATION,
                            "Nutrition values updated successfully.")
                            .showAndWait();

                } catch (NumberFormatException e) {
                    new Alert(Alert.AlertType.ERROR,
                            "Please enter valid numbers.")
                            .showAndWait();
                } catch (Exception e) {
                    new Alert(Alert.AlertType.ERROR,
                            "Failed to update nutrition: " + e.getMessage())
                            .showAndWait();
                }
            }
        });
    }

    /**
     * Opens a dialog to edit the ingredient's name. Checks usage before confirming
     * and propagates changes to recipes if necessary.
     */
    @FXML
    public void onEditName() {
        if (currentIngredient == null) return;

        TextInputDialog dialog = new TextInputDialog(currentIngredient.getName());
        dialog.setTitle("Edit Ingredient Name");
        dialog.setHeaderText("Edit name for: " + currentIngredient.getName());
        dialog.setContentText("New name:");

        Optional<String> result = dialog.showAndWait();

        result.ifPresent(newName -> {
            if (newName.trim().isEmpty()) {
                new Alert(Alert.AlertType.ERROR, "Name cannot be empty!").showAndWait();
                return;
            }

            if (newName.equals(currentIngredient.getName())) {
                new Alert(Alert.AlertType.INFORMATION, "Name unchanged.").showAndWait();
                return;
            }

            try {
                IngredientUsageDTO usage = api.getIngredientUsage(currentIngredient.getId());

                String message;
                if (usage.getRecipeCount() == 0) {
                    message = "Change ingredient name from \"" + currentIngredient.getName()
                            + "\" to \"" + newName + "\"?";
                } else {
                    String recipeList = String.join(", ", usage.getRecipeNames());
                    message = "Change ingredient name from \"" + currentIngredient.getName()
                            + "\" to \"" + newName + "\"?\n\n"
                            + "This will update the ingredient in " + usage.getRecipeCount()
                            + " recipe(s):\n"
                            + recipeList;
                }

                Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION, message,
                        ButtonType.YES, ButtonType.NO);
                confirmAlert.setTitle("Confirm Name Change");
                confirmAlert.setHeaderText("Update Ingredient Name?");

                Optional<ButtonType> confirmResult = confirmAlert.showAndWait();

                if (confirmResult.isPresent() && confirmResult.get() == ButtonType.YES) {
                    currentIngredient.setName(newName.trim());
                    currentIngredient = api.updateIngredient(currentIngredient);
                    refreshDisplay();

                    String successMsg = usage.getRecipeCount() == 0
                            ? "Ingredient name updated successfully!"
                            : "Ingredient name updated successfully!\n"
                            + "The change has been propagated to " + usage.getRecipeCount()
                            + " recipe(s).";

                    new Alert(Alert.AlertType.INFORMATION, successMsg).showAndWait();
                }

            } catch (Exception e) {
                new Alert(Alert.AlertType.ERROR,
                        "Failed to update ingredient: " + e.getMessage()).showAndWait();
            }
        });
    }

    /**
     * Navigates back to the ingredient overview screen.
     */
    @FXML
    public void onBackClick() {
        screenManager.showIngredients();
    }
}
