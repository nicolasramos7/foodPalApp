package client.scenes;

import client.api.ServerApi;
import com.google.inject.Inject;
import commons.Unit;
import commons.dto.IngredientDTO;
import commons.dto.RecipeDTO;
import commons.dto.RecipeIngredientDTO;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.util.StringConverter;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

/**
 * Controller for the "Add Recipe" scene.
 * <p>
 * Allows users to create a new recipe by specifying its name, ingredients, and steps.
 * Handles input validation, interactions with the server, and UI updates.
 */
public class AddRecipeController implements Initializable {

    /** API utility to communicate with the server. */
    private final ServerApi serverApi;

    /** Main controller to manage scene switching. */
    private final MainCtrl mainCtrl;

    // UI controls (must match fx:id in FXML)

    /** Text field for entering the recipe name. */
    @FXML
    TextField recipeNameField;

    /** Dropdown to select an ingredient. */
    @FXML
    private ComboBox<IngredientDTO> ingredientDropdown;

    /** Text field to enter the amount of the ingredient. */
    @FXML
    private TextField amountField;

    /** Dropdown to select the unit of measurement. */
    @FXML
    private ComboBox<Unit> unitDropdown;

    /** ListView to show the added ingredients. */
    @FXML
    ListView<RecipeIngredientDTO> ingredientListView;

    /** Text field for adding a preparation step. */
    @FXML
    TextField stepField;

    /** ListView to show the preparation steps. */
    @FXML
    ListView<String> stepsListView;

    @FXML
    private TextField numberOfServingsField;

    @Inject
    public AddRecipeController(ServerApi serverApi, MainCtrl mainCtrl) {
        this.serverApi = serverApi;
        this.mainCtrl = mainCtrl;
    }

    /**
     * Initializes the controller after the FXML is loaded.
     *
     * @param location  the location used to resolve relative paths for the root object
     * @param resources the resources used to localize the root object
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Populate unit dropdown
        unitDropdown.getItems().setAll(Unit.values());

        // Ingredient list cell factory: display amount + unit + name
        ingredientListView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(RecipeIngredientDTO item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getAmount() + " "
                            + item.getUnit().getUnit() + " "
                            + (item.getIngredient() != null ? item.getIngredient().getName()
                            : "<no ingredient>"));
                }
            }
        });

        // Steps list doesn't need special factory (strings are fine)
        stepsListView.setItems(FXCollections.observableArrayList());

        // Load ingredients from server into ComboBox
        try {
            List<IngredientDTO> all = serverApi.getAllIngredients();
            ingredientDropdown.setItems(FXCollections.observableArrayList(all));
        } catch (Exception e) {
            new Alert(AlertType.WARNING,
                    "Could not load ingredients: " + e.getMessage()).showAndWait();
            ingredientDropdown.setItems(FXCollections.observableArrayList());
        }

        // Show ingredient names in the ComboBox
        ingredientDropdown.setConverter(new StringConverter<IngredientDTO>() {
            @Override
            public String toString(IngredientDTO object) {
                return object == null ? "" : object.getName();
            }

            @Override
            public IngredientDTO fromString(String string) {
                return null; // not used
            }
        });

        numberOfServingsField.setTextFormatter(new TextFormatter<>(change -> {
            String newText = change.getControlNewText();
            return newText.matches("\\d*") ? change : null;
        }));
    }

    /**
     * Called when the user presses "Save Recipe".
     * Validates input, creates the recipe object,
     * sends it to the server, and returns to the overview.
     */
    @FXML
    void createRecipe() {
        try {
            String name = recipeNameField.getText();
            if (name == null || name.trim().isEmpty()) {
                new Alert(AlertType.ERROR, "Recipe must have a name").showAndWait();
                return;
            }

            int servings;
            try {
                servings = Integer.parseInt(numberOfServingsField.getText().trim());
                if (servings <= 0) {
                    new Alert(AlertType.ERROR, "Number of servings must be at least 1").showAndWait();
                    return;
                }
            } catch (NumberFormatException e) {
                new Alert(AlertType.ERROR, "Number of servings must be a whole number").showAndWait();
                return;
            }

            RecipeDTO recipe = new RecipeDTO();
            recipe.setName(name);

            recipe.setNumberOfServings(servings);

            // Ingredients & steps
            recipe.setIngredients(new ArrayList<>(ingredientListView.getItems()));
            recipe.setSteps(new ArrayList<>(stepsListView.getItems()));

            // send to server
            serverApi.addRecipe(recipe);

            // go back to overview
            mainCtrl.showOverview();

        } catch (Exception e) {
            e.printStackTrace();
            new Alert(AlertType.ERROR, "Failed to create recipe: " + e.getMessage()).showAndWait();
        }
    }

    /**
     * Adds the currently selected ingredient, amount, and unit to the ingredient list.
     * Resets the input fields after adding.
     */
    @FXML
    void onAddIngredient() {
        IngredientDTO ingredient = ingredientDropdown.getValue();
        if (ingredient == null) {
            new Alert(AlertType.WARNING, "Please select an ingredient").showAndWait();
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountField.getText().trim());
        } catch (NumberFormatException e) {
            new Alert(AlertType.WARNING, "Amount must be a number").showAndWait();
            return;
        }

        Unit unit = unitDropdown.getValue();
        if (unit == null) {
            new Alert(AlertType.WARNING, "Please select a unit").showAndWait();
            return;
        }

        RecipeIngredientDTO ri = new RecipeIngredientDTO();
        ri.setIngredient(ingredient);
        ri.setAmount(amount);
        ri.setUnit(unit);

        ingredientListView.getItems().add(ri);

        // reset input fields
        ingredientDropdown.setValue(null);
        amountField.clear();
        unitDropdown.setValue(null);
    }

    /**
     * Refreshes the ingredient dropdown from the server.
     */
    public void refreshIngredients() {
        try {
            ingredientDropdown.setItems(
                    FXCollections.observableArrayList(serverApi.getAllIngredients())
            );
        } catch (Exception e) {
            ingredientDropdown.setItems(FXCollections.observableArrayList());
        }
    }

    /**
     * Adds the current step text to the steps list.
     */
    @FXML
    void onAddStep() {
        String step = stepField.getText();
        if (step == null || step.trim().isEmpty()) {
            return;
        }

        stepsListView.getItems().add(step.trim());
        stepField.clear();
    }

    /**
     * Cancels recipe creation and returns to the overview scene.
     */
    @FXML
    void onCancel() {
        mainCtrl.showOverview();
    }

    /**
     * Edits the currently selected step in-place using a text input dialog.
     */
    @FXML
    void onEditStep() {
        int idx = stepsListView.getSelectionModel().getSelectedIndex();
        if (idx < 0) return;

        String current = stepsListView.getItems().get(idx);
        TextInputDialog dialog = new TextInputDialog(current);
        dialog.setTitle("Edit Step");
        dialog.setHeaderText("Edit preparation step");
        dialog.setContentText("Step:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(newText -> {
            if (newText.trim().isEmpty()) {
                new Alert(AlertType.WARNING, "Step cannot be empty").showAndWait();
                return;
            }
            stepsListView.getItems().set(idx, newText.trim());
        });
    }

    /**
     * Deletes the selected step after user confirmation.
     */
    @FXML
    void onDeleteStep() {
        int idx = stepsListView.getSelectionModel().getSelectedIndex();
        if (idx < 0) return;

        Alert confirm = new Alert(AlertType.CONFIRMATION,
                "Delete this step?", ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {
                stepsListView.getItems().remove(idx);
            }
        });
    }

    /**
     * Creates a new ingredient by prompting the user for name and nutritional values.
     * Saves the ingredient on the server and refreshes the dropdown.
     */
    @FXML
    void onNewIngredient() {
        try {
            // Name
            TextInputDialog nameDialog = new TextInputDialog();
            nameDialog.setTitle("Create Ingredient");
            nameDialog.setHeaderText("Enter ingredient name");
            nameDialog.setContentText("Name:");
            Optional<String> nameOpt = nameDialog.showAndWait();
            if (nameOpt.isEmpty()) return;
            String name = nameOpt.get().trim();
            if (name.isEmpty()) {
                new Alert(AlertType.ERROR, "Name cannot be empty.").showAndWait();
                return;
            }

            Double protein = promptDouble("Protein per 100g (g):");
            if (protein == null) return;

            Double fat = promptDouble("Fat per 100g (g):");
            if (fat == null) return;

            Double carbs = promptDouble("Carbs per 100g (g):");
            if (carbs == null) return;

            IngredientDTO toCreate = new IngredientDTO(0, name, protein, fat, carbs);
            IngredientDTO created = serverApi.createIngredient(toCreate);

            // refresh ingredient dropdown
            List<IngredientDTO> items = new ArrayList<>(serverApi.getAllIngredients());
            ingredientDropdown.setItems(FXCollections.observableArrayList(items));
            ingredientDropdown.setValue(created); // preselect new ingredient

        } catch (Exception e) {
            e.printStackTrace();
            new Alert(AlertType.ERROR, "Failed to create ingredient: " +
                    e.getMessage()).showAndWait();
        }
    }

    /**
     * Prompts the user for a double value with the given label.
     *
     * @param label the prompt label to display
     * @return the entered double value, or null if cancelled or invalid
     */
    private Double promptDouble(String label) {
        TextInputDialog d = new TextInputDialog("0");
        d.setTitle("Create Ingredient");
        d.setHeaderText(label);
        d.setContentText("Value:");

        Optional<String> s = d.showAndWait();
        if (s.isEmpty()) return null;

        String txt = s.get().trim();
        if (txt.isEmpty()) return 0.0;

        try {
            double val = Double.parseDouble(txt);
            if (val < 0) {
                new Alert(AlertType.ERROR, "Value cannot be negative.").showAndWait();
                return null;
            }
            return val;
        } catch (NumberFormatException e) {
            new Alert(AlertType.ERROR, "Value must be a number.").showAndWait();
            return null;
        }
    }

    /**
     * Resets the form by clearing all input fields, selections, and list views.
     */
    public void resetForm() {
        recipeNameField.clear();

        numberOfServingsField.clear();

        ingredientDropdown.setValue(null);
        amountField.clear();
        unitDropdown.setValue(null);
        ingredientListView.getItems().clear();
        stepField.clear();
        stepsListView.getItems().clear();
    }
}
