package client.scenes;

import client.api.ServerApi;
import client.ui.ScreenManager;
import com.google.inject.Inject;
import commons.Unit;
import commons.dto.IngredientDTO;
import commons.dto.RecipeDTO;
import commons.dto.RecipeIngredientDTO;
import javafx.animation.PauseTransition;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;
import javafx.util.Duration;
import javafx.scene.control.Alert;
import javafx.scene.control.TextInputDialog;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.*;

import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.*;

import client.utils.UnitNormalizerHelper;

import client.utils.RecipeScalingHelper;

public class RecipeDetailController {

    private static final String ING_PREFIX = "__ING__:";


    @FXML
    Label proteinLabel;

    @FXML
    Label fatLabel;

    @FXML
    Label carbohydrateLabel;

    @FXML
    private Label caloriesPer100gLabel;

    @FXML
    private Label titleLabel;

    @FXML
    private ListView<String> stepList;

    @FXML
    ListView<RecipeIngredientDTO> recipeIngredientList;

    @FXML
    private Button downloadButton;

    @FXML
    public Button favoriteButton;   //made public for tests

    @FXML
    Label numberOfServingsLabel;

    private final ServerApi api;
    private final ScreenManager screenManager;
    public RecipeDTO currentRecipe; //made public for tests

    @FXML
    private Label portionLabel;

    private double portionFactor = 1.0;

    public double scaleFactor = 1.0; //client-only display scaling

    private final client.utils.LocalFavoritesConfig favoritesConfig =
            new client.utils.LocalFavoritesConfig(
                    client.utils.ConfigPathLocator.findFavoritesConfigOrCreate());

    /**
     * Initializes the RecipeDetailController after its root element has been
     * completely processed.
     */
    @FXML
    public void initialize() {
        recipeIngredientList.setCellFactory(lv -> new ListCell<RecipeIngredientDTO>() {
            private final HBox box = new HBox(8);
            private final Label label = new Label();
            private final Button editButton = new Button("Edit");
            private final Button deleteButton = new Button("Delete");

            {
                box.getChildren().addAll(label, editButton, deleteButton);
                editButton.setOnAction(e -> openEditDialog(getItem()));
                deleteButton.setOnAction(e -> deleteIngredient(getItem()));
            }

            @Override
            protected void updateItem(RecipeIngredientDTO item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    double factor = client.utils.
                            PortionSizingHelper.combinedFactor(scaleFactor, portionFactor);
                    label.setText(formatIngredientForDisplay(item, factor));
                    setGraphic(box);
                }
            }
        });
    }
    /**
     * Formats an ingredient into a human-readable string, scaling the amount by
     * the given factor when appropriate.
     *
     * @param item   the ingredient to format (may be null)
     * @param factor scaling factor for the ingredient amount
     * @return a formatted ingredient string, or an empty string if the item is null
     */

    private String formatIngredientForDisplay(RecipeIngredientDTO item, double factor) {
        if (item == null) return "";

        String name = (item.getIngredient() == null)
                ? "ingredient"
                : item.getIngredient().getName();

        Unit unit = item.getUnit();
        if (unit == null) {
            double scaled = item.getAmount() * factor;
            return formatNumber(scaled) + " of " + name;
        }

        if (unit == Unit.TO_TASTE) {
            return "to taste of " + name;
        }

        // For informal-ish units, you can either scale them or not.
        // To avoid weird values like "1.5 pinch", we keep them unscaled here.
        double effectiveFactor = (unit == Unit.PINCH || unit == Unit.DASH) ? 1.0 : factor;
        double scaled = item.getAmount() * effectiveFactor;

        UnitNormalizerHelper.Normalized norm = UnitNormalizerHelper.normalize(scaled, unit);
        double displayAmount = norm.getAmount();
        Unit displayUnit = norm.getUnit();

        if (unit == Unit.PINCH) {
            if (Math.abs(scaled - 1.0) < 1e-9) return "a pinch of " + name;
            return formatNumber(scaled) + " pinch of " + name;
        }

        if (unit == Unit.DASH) {
            if (Math.abs(scaled - 1.0) < 1e-9) return "a dash of " + name;
            return formatNumber(scaled) + " dash of " + name;
        }

        return formatNumber(displayAmount) + " " + displayUnit.getUnit() + " of " + name;
    }
    /**
     * Formats a number for display by removing unnecessary decimals.
     * Whole numbers are shown without a decimal point; fractional values
     * are rounded to two decimal places with trailing zeros removed.
     *
     * @param v the number to format
     * @return a clean, human-readable string representation of the number
     */

    private String formatNumber(double v) {
        double rounded = Math.rint(v);
        if (Math.abs(v - rounded) < 1e-9) {
            return String.valueOf((long) rounded);
        }
        String s = String.format(java.util.Locale.US, "%.2f", v);
        return s.replaceAll("\\.?0+$", "");
    }

    /**
     * Constructor with dependency injection
     * @param api ServerApi to fetch recipe data
     * @param screenManager ScreenManager for navigation
     */
    @Inject
    public RecipeDetailController(ServerApi api, ScreenManager screenManager) {
        this.api = api;
        this.screenManager = screenManager;
    }

    /**
     * Load and display a recipe by its ID
     * @param id The recipe ID to load
     */
    public void setRecipeId(long id) {
        try {
            RecipeDTO recipe = api.getRecipe(id);
            this.currentRecipe = recipe;
            resetScaleFactor();
            resetPortionFactor();

            titleLabel.setText(recipe.getName());
            int servings = recipe.getNumberOfServings();
            numberOfServingsLabel.setText("Number of Servings: " + servings);

            if (recipe.getIngredients() != null && !recipe.getIngredients().isEmpty()) {
                recipeIngredientList.setItems(
                        FXCollections.observableArrayList(recipe.getIngredients())
                );
                populateNutritionTotals(recipe.getIngredients());
            } else {
                recipeIngredientList.setItems(FXCollections.observableArrayList());
                populateNutritionTotals(recipe.getIngredients());

            }


            List<String> stepsToShow;
            if (recipe.getSteps() == null || recipe.getSteps().isEmpty()) {
                stepsToShow = List.of("No steps available");
            } else {
                List<String> steps = recipe.getSteps();
                if (!steps.isEmpty() && steps.get(0).startsWith(ING_PREFIX)) {
                    stepsToShow = steps.subList(1, steps.size()); // skip encoded ingredients
                } else {
                    stepsToShow = steps;
                }
                if (stepsToShow.isEmpty()) stepsToShow = List.of("No steps available");
            }
            stepList.setItems(FXCollections.observableArrayList(stepsToShow));

        } catch (Exception e) {
            System.err.println("Failed to load recipe: " + e.getMessage());
            titleLabel.setText("Error loading recipe");
            recipeIngredientList.setItems(FXCollections.observableArrayList());
            stepList.setItems(FXCollections.observableArrayList("No steps available"));
            numberOfServingsLabel.setText("Number of Servings: -");
        }
        applyScaleToUI();
        updateFavoriteButton();
    }

    /**
     * Format an ingredient for display
     * @param ing The RecipeIngredientDTO to format
     * @return A readable string like "200g Flour" or "2 PIECES Egg"
     */
    private String formatIngredient(RecipeIngredientDTO ing) {
        String ingredientName = ing.getIngredient().getName();
        double amount = ing.getAmount();
        String unit = ing.getUnit().toString();

        return String.format("%.1f %s %s", amount, unit, ingredientName);
    }

    /**
     * Handle back button click
     */
    @FXML
    public void onBackClick() {
        screenManager.showList();
    }

    /**
     *  Calculates and displays the total nutrition (protein, fat, carbohydrates) for the
     *  currently displayed recipe amounts.
     * @param ingredients ingredients to populate
     */
    void populateNutritionTotals(List<RecipeIngredientDTO> ingredients) {
        double totalProtein = 0.0;
        double totalFat = 0.0;
        double totalCarbs = 0.0;

        double totalCalories = 0.0;
        double totalWeightGrams = 0.0;

        for (RecipeIngredientDTO ri : ingredients) {
            if (ri == null || ri.getIngredient() == null) continue;

            Unit unit = ri.getUnit();
            if (isInformalUnit(unit)) {
                continue; // ignore informal amounts entirely
            }

            double factor = client.utils.PortionSizingHelper.combinedFactor(scaleFactor, portionFactor);
            double scaledAmount = ri.getAmount() * factor;
            double grams = toGrams(scaledAmount, unit);

            if (!(grams > 0) || Double.isNaN(grams)) {
                continue; // ignore unknown/unconvertible units or non-positive amounts
            }

            IngredientDTO ing = ri.getIngredient();

            totalWeightGrams += grams;

            totalProtein += ing.getProtein() * grams / 100.0;
            totalFat += ing.getFat() * grams / 100.0;
            totalCarbs += ing.getCarbs() * grams / 100.0;

            totalCalories += ing.getCalories() * grams / 100.0;
        }

        UnitNormalizerHelper.Normalized p = UnitNormalizerHelper.normalize(totalProtein, Unit.GRAMS);
        proteinLabel.setText(round(p.getAmount()) + " " + p.getUnit().getUnit());

        UnitNormalizerHelper.Normalized f = UnitNormalizerHelper.normalize(totalFat, Unit.GRAMS);
        fatLabel.setText(round(f.getAmount()) + " " + f.getUnit().getUnit());

        UnitNormalizerHelper.Normalized c = UnitNormalizerHelper.normalize(totalCarbs, Unit.GRAMS);
        carbohydrateLabel.setText(round(c.getAmount()) + " " + c.getUnit().getUnit());

        if (caloriesPer100gLabel != null) {
            if (totalWeightGrams > 0) {
                double kcalPer100g = (totalCalories * 100.0) / totalWeightGrams;

                long kcal = Math.round(kcalPer100g);
                long kJ = Math.round(kcalPer100g * 4.184);

                caloriesPer100gLabel.setText(kcal + " kcal/ " + kJ + " kJ");
            } else {
                caloriesPer100gLabel.setText("-");
            }
        }
    }
    /**
     * Checks whether the given unit is considered informal (e.g. pinch, dash, or to taste).
     *
     * @param unit the unit to check
     * @return true if the unit is informal, false otherwise
     */

    private boolean isInformalUnit(Unit unit) {
        if (unit == null) return false;
        String n = unit.name();
        return n.equals("TO_TASTE") || n.equals("PINCH") || n.equals("DASH");
    }

    /**
     * Converts the given amount+unit to grams for nutrition estimation.
     * Uses reasonable approximations for volume-based units.
     * Returns NaN if it cannot convert.
     */
    private double toGrams(double amount, Unit unit) {
        if (unit == null) return Double.NaN;
        if (amount <= 0) return Double.NaN;

        String n = unit.name();

        if (n.equals("GRAMS")) return amount;
        if (n.equals("KILOGRAMS")) return amount * 1000.0;

        // Approximate volume as water-equivalent weight for estimation.
        if (n.equals("MILLILITERS")) return amount;          // 1 ml ~ 1 g
        if (n.equals("LITERS")) return amount * 1000.0;      // 1 L ~ 1000 g
        if (n.equals("TEASPOON")) return amount * 5.0;       // 1 tsp ~ 5 g
        if (n.equals("TABLESPOON")) return amount * 15.0;    // 1 tbsp ~ 15 g
        if (n.equals("CUP")) return amount * 240.0;          // 1 cup ~ 240 g

        // If you have other “count” units (PIECE, etc.), you can decide to ignore them:
        // return Double.NaN;

        return Double.NaN;
    }

    /**
     * Round logic method
     * @param v value to be rounded
     * @return rounded value
     */
    private double round(double v) {
        return Math.round(v * 10.0) / 10.0;
    }




    /**
     * Handle clone button click
     * Opens a dialog to ask for new name, then creates a cloned recipe
     */
    @FXML
    public void onCloneClick() {
        if (currentRecipe == null) {
            System.err.println("No recipe loaded to clone");
            return;
        }

        // Show dialog to get new name
        TextInputDialog dialog = new TextInputDialog(currentRecipe.getName() + " (Copy)");
        dialog.setTitle("Clone Recipe");
        dialog.setHeaderText("Clone: " + currentRecipe.getName());
        dialog.setContentText("Enter a new name for the cloned recipe:");

        Optional<String> result = dialog.showAndWait();

        result.ifPresent(newName -> {
            try {
                // Create a new recipe DTO with the same data but new name
                RecipeDTO clonedRecipe = new RecipeDTO(
                        0, // ID will be generated by server
                        newName,
                        new ArrayList<>(currentRecipe.getIngredients()),
                        new ArrayList<>(currentRecipe.getSteps()),
                        currentRecipe.getNumberOfServings()
                );

                // Send to server
                RecipeDTO savedRecipe = api.createRecipe(clonedRecipe);

                // Navigate to the new recipe
                setRecipeId(savedRecipe.getId());

                System.out.println("Recipe cloned successfully with ID: " + savedRecipe.getId());

            } catch (Exception e) {
                System.err.println("Failed to clone recipe: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }

    /**
     * Opens a dialog that lets the user change the title (name) of the currently displayed recipe.
     * <p>
     * If the user confirms a non-empty new title,
     * the method updates the {@code currentRecipe} locally,
     * sends the update to the server via {@code api.updateRecipe(currentRecipe)}, and refreshes the
     * {@code titleLabel} with the server-returned value.
     * If the user cancels the dialog or enters an
     * unchanged title, no update is performed.
     * <p>
     * If the server update fails, the method restores
     * the previous title in both the local model and
     * the UI and shows an error alert.
     */
    @FXML
    public void onEditTitleClick() {
        if (currentRecipe == null) return;

        String oldTitle = currentRecipe.getName();

        TextInputDialog dialog =  new TextInputDialog(oldTitle);
        dialog.setTitle("Edit Recipe Title");
        dialog.setHeaderText("Change recipe title");
        dialog.setContentText("New title:");

        Optional<String> result = dialog.showAndWait();
        if (result.isEmpty()) return;

        String newTitle = result.get().trim();

        if (newTitle.isEmpty()) {
            new Alert(Alert.AlertType.ERROR, "Title cannot be empty.").showAndWait();
            return;
        }

        if (newTitle.equals(oldTitle)) {
            return; // No change
        }
        try {
            // update locally
            currentRecipe.setName(newTitle);

            // persist to server
            RecipeDTO updated = api.updateRecipe(currentRecipe);

            // update view + keep local model in sync with server response
            currentRecipe = updated;
            titleLabel.setText(updated.getName());
        }
        catch (Exception e) {
            //revert if server update fails
            currentRecipe.setName(oldTitle);
            titleLabel.setText(oldTitle);

            new Alert(Alert.AlertType.ERROR,
                    "Failed to update recipe title: " + e.getMessage()).showAndWait();
        }

    }

    /**
     * Open a dialog to edit amount and unit of a RecipeIngredientDTO
     */
    private void openEditDialog(RecipeIngredientDTO recipeIngredient) {
        if (recipeIngredient == null || currentRecipe == null) return;

        List<Unit> units = List.of(Unit.values());
        ChoiceDialog<Unit> unitDialog = new ChoiceDialog<>(recipeIngredient.getUnit(), units);
        unitDialog.setHeaderText("Select unit for " + recipeIngredient.getIngredient().getName());

        Optional<Unit> chosenUnitOpt = unitDialog.showAndWait();
        if (chosenUnitOpt.isEmpty()) return;

        Unit chosenUnit = chosenUnitOpt.get();

        double newAmount;

        if (chosenUnit == Unit.TO_TASTE) {
            newAmount = 0.0;
        } else {
            String initial = String.valueOf(recipeIngredient.getAmount());
            if ((chosenUnit == Unit.PINCH || chosenUnit == Unit.DASH)
                    && recipeIngredient.getAmount() <= 0.0) {
                initial = "1";
            }

            TextInputDialog amountDialog = new TextInputDialog(initial);
            amountDialog.setHeaderText("Edit amount for " +
                    recipeIngredient.getIngredient().getName());
            Optional<String> newAmountText = amountDialog.showAndWait();
            if (newAmountText.isEmpty()) return;

            try {
                newAmount = Double.parseDouble(newAmountText.get().trim());
            } catch (NumberFormatException ex) {
                new Alert(Alert.AlertType.ERROR, "Amount must be a number").showAndWait();
                return;
            }

            if ((chosenUnit == Unit.PINCH || chosenUnit == Unit.DASH) && newAmount <= 0.0) {
                newAmount = 1.0;
            }
        }

        try {
            recipeIngredient.setUnit(chosenUnit);
            recipeIngredient.setAmount(newAmount);

            api.editRecipeIngredient(currentRecipe.getId(),
                    recipeIngredient.getId(), recipeIngredient);
            setRecipeId(currentRecipe.getId()); // refresh UI
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, "Failed to update ingredient: " +
                    ex.getMessage()).showAndWait();
        }
    }

    /**
     * Deletes the ingredient from a recipe
     * @param recipeIngredient the recipeIngredient to be deleted
     */
    private void deleteIngredient(RecipeIngredientDTO recipeIngredient) {
        if (recipeIngredient == null || currentRecipe == null) return;

//        Asks if we are sure if we want to delete the ingredient
        Alert confirm = new Alert(
                Alert.AlertType.CONFIRMATION,
                "Delete ingredient \"" +
                        recipeIngredient.getIngredient().getName() +
                        "\"?",
                ButtonType.YES,
                ButtonType.NO
        );

        confirm.showAndWait().ifPresent(button -> {
            if (button == ButtonType.YES) {
                try {
                    api.deleteRecipeIngredient(
                            currentRecipe.getId(),
                            recipeIngredient.getId()
                    );

                    setRecipeId(currentRecipe.getId());
                } catch (Exception e) {
                    new Alert(
                            Alert.AlertType.ERROR,
                            "Failed to delete ingredient: " + e.getMessage()
                    ).showAndWait();
                }
            }
        });
    }

    /**
     * Addition of an ingredient if the button is clicked
     */
    @FXML
    private void onAddIngredient() {
        try {
            List<IngredientDTO> ingredients = new ArrayList<>(api.getAllIngredients());
            IngredientDTO createNew = new IngredientDTO(-1, "➕ Create new ingredient...", 0, 0, 0);
            ingredients.add(0, createNew);

            ChoiceDialog<IngredientDTO> ingredientDialog = new ChoiceDialog<>(null, ingredients);
            ingredientDialog.setTitle("Add Ingredient");
            ingredientDialog.setHeaderText("Select an ingredient to add");
            ingredientDialog.setContentText("Ingredient:");

            Optional<IngredientDTO> selectedOpt = ingredientDialog.showAndWait();
            if (selectedOpt.isEmpty()) return;

            IngredientDTO selected = selectedOpt.get();
            IngredientDTO chosenIngredient = selected;

            // Create new ingredient flow
            if (selected.getId() == -1) {
                IngredientDTO newIngredient = promptNewIngredient();
                if (newIngredient == null) return;

                chosenIngredient = api.createIngredient(newIngredient);
            }

            // Amount
            TextInputDialog amountDialog = new TextInputDialog();
            amountDialog.setTitle("Add Ingredient");
            amountDialog.setHeaderText("Enter amount for " + chosenIngredient.getName());
            amountDialog.setContentText("Amount:");

            Optional<String> amountStrOpt = amountDialog.showAndWait();
            if (amountStrOpt.isEmpty()) return;

            double amount;
            try {
                amount = Double.parseDouble(amountStrOpt.get().trim());
            } catch (NumberFormatException ex) {
                new Alert(Alert.AlertType.ERROR, "Amount must be a number!").showAndWait();
                return;
            }

            // Unit
            ChoiceDialog<Unit> unitDialog = new ChoiceDialog<>(Unit.GRAMS, Unit.values());
            unitDialog.setTitle("Add Ingredient");
            unitDialog.setHeaderText("Select unit for " + chosenIngredient.getName());
            unitDialog.setContentText("Unit:");

            Optional<Unit> unitOpt = unitDialog.showAndWait();
            if (unitOpt.isEmpty()) return;

            Unit unit = unitOpt.get();

            // Add to recipe
            RecipeIngredientDTO dto = new RecipeIngredientDTO();
            dto.setIngredient(chosenIngredient);
            dto.setAmount(amount);
            dto.setUnit(unit);

            api.addIngredientToRecipe(currentRecipe.getId(), dto);

// Refresh the recipe fully
            setRecipeId(currentRecipe.getId());


        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Failed to add ingredient: "
                    + e.getMessage()).showAndWait();
        }
    }


    /**
     *  Prompts the user (via dialogs) to create a new ingredient by entering a name and
     *  macro nutrients per 100g (protein, fat, carbs).
     *
     * @return a new link ingredient DTO (with id 0) populated with the entered values,
     *  or null if creation was cancelled or invalid.
     */
    private IngredientDTO promptNewIngredient() {
        TextInputDialog nameDialog = new TextInputDialog();
        nameDialog.setTitle("Create Ingredient");
        nameDialog.setHeaderText("Enter ingredient name");
        nameDialog.setContentText("Name:");

        Optional<String> nameOpt = nameDialog.showAndWait();
        if (nameOpt.isEmpty()) return null;

        String name = nameOpt.get().trim();
        if (name.isEmpty()) {
            new Alert(Alert.AlertType.ERROR, "Name cannot be empty.").showAndWait();
            return null;
        }

        Double protein = promptDouble("Protein per 100g (g):");
        if (protein == null) return null;

        Double fat = promptDouble("Fat per 100g (g):");
        if (fat == null) return null;

        Double carbs = promptDouble("Carbs per 100g (g):");
        if (carbs == null) return null;

        return new IngredientDTO(0, name, protein, fat, carbs);
    }

    /**
     * Shows an input dialog asking the user for a non-negative double value.
     * The dialog header is set to the provided
     * @param label header text for the dialog prompt
     * @return a non-negative value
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
                new Alert(Alert.AlertType.ERROR, "Value cannot be negative.").showAndWait();
                return null;
            }
            return val;
        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.ERROR, "Value must be a number.").showAndWait();
            return null;
        }
    }

    /**
     * Opens a dialog to add a new preparation step to the current recipe.
     * Updates the UI if the step is successfully added.
     */


    @FXML
    public void onAddStep() {
        if (currentRecipe == null) return;

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Add Step");
        dialog.setHeaderText("Add a preparation step");
        dialog.setContentText("Step:");

        dialog.showAndWait().ifPresent(step -> {
            try {
                api.addStep(currentRecipe.getId(), step);
                setRecipeId(currentRecipe.getId()); // refresh view
            } catch (Exception e) {
                new Alert(Alert.AlertType.ERROR,
                        "Failed to add step: " + e.getMessage())
                        .showAndWait();
            }
        });
    }
    /**
     * Deletes the currently selected preparation step of the current recipe
     * after confirming with the user. Updates the UI after deletion.
     */

    @FXML
    public void onDeleteStep() {
        if (currentRecipe == null) return;

        int index = stepList.getSelectionModel().getSelectedIndex();
        if (index < 0) return;

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete this step?", ButtonType.YES, ButtonType.NO);

        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {
                try {
                    api.deleteStep(currentRecipe.getId(), index);
                    setRecipeId(currentRecipe.getId()); // refresh
                } catch (Exception e) {
                    new Alert(Alert.AlertType.ERROR,
                            "Failed to delete step: " + e.getMessage())
                            .showAndWait();
                }
            }
        });
    }
    /**
     * Opens a dialog to edit the currently selected preparation step
     * of the current recipe. Updates the step via the API and refreshes
     * the UI if the edit is confirmed.
     */

    @FXML
    public void onEditStep() {
        if (currentRecipe == null) return;

        int index = stepList.getSelectionModel().getSelectedIndex();
        if (index < 0) return;

        String currentStep = stepList.getItems().get(index);

        TextInputDialog dialog = new TextInputDialog(currentStep);
        dialog.setTitle("Edit Step");
        dialog.setHeaderText("Edit preparation step");
        dialog.setContentText("Step:");

        dialog.showAndWait().ifPresent(newStep -> {
            try {
                api.updateStep(currentRecipe.getId(), index, newStep);
                setRecipeId(currentRecipe.getId()); // refresh UI
            } catch (Exception e) {
                new Alert(Alert.AlertType.ERROR,
                        "Failed to update step: " + e.getMessage())
                        .showAndWait();
            }
        });
    }

    /**
     * This method is the first method that runs when the download button is pressed.
     * It checks that the current recipe is not null and then calls the actual download method.
     * A separate method was made for the actual download to separate the complex actual download
     * file part and the simple NULL check and changing the button's text.
     * @param actionEvent the action event of the button
     */
    public void downloadTextfile(ActionEvent actionEvent) {
        if (currentRecipe == null) {
            System.out.println("No recipe loaded");
            return;
        }
        try {
            downloadRecipe(currentRecipe.getId());

            downloadButton.setText(" ✓ Downloaded");
            downloadButton.setDisable(true);

            PauseTransition pause = new PauseTransition(Duration.seconds(1.5));
            pause.setOnFinished(event -> {
                downloadButton.setText(" \uD83D\uDCC2 Download");
                downloadButton.setDisable(false);
            });
            pause.play();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    /**
     * Downloads the given recipe in printable form and lets the user
     * choose where to save it as a text file.
     *
     * @param id the ID of the recipe to download
     * @throws IOException if an I/O error occurs during download or saving
     */

    private void downloadRecipe(long id) throws IOException {
        String url = "http://localhost:8080/recipes/" + id + "/printed";

        // Let user choose where to save the file
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Recipe");
        fileChooser.setInitialFileName("recipe_" + id + ".txt");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Text Files", "*.txt")
        );

        File targetFile = fileChooser.showSaveDialog(downloadButton.getScene().getWindow());
        if (targetFile == null) {
            // User cancelled the dialog
            return;
        }

        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setRequestMethod("GET");

        try (InputStream in = connection.getInputStream()) {
            Files.copy(in, targetFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
    }

    /**
     * Toggles the favorite status of the currently selected recipe
     * and updates the favorite button state.
     *
     * @param actionEvent the action event triggered by the UI
     */

    public void favoriteRecipe(ActionEvent actionEvent) {
        if (currentRecipe == null) return;

        favoritesConfig.toggleFavorite(currentRecipe.getId());
        updateFavoriteButton();
    }

    /**
     * This runs anytime the page is refreshed and checks the status of if its favorited or not
     */
    public void updateFavoriteButton() {
        if (currentRecipe == null) return;
        if (favoritesConfig.isFavorite(currentRecipe.getId())) {
            favoriteButton.setText("★ Unfavorite");
            favoriteButton.setStyle(
                    "-fx-background-color: #D1C300; " +
                            "-fx-text-fill: black;"
            );
        } else {
            favoriteButton.setText("☆ Favorite");
            favoriteButton.setStyle(
                    "-fx-background-color: #FFF12E; " +
                            "-fx-text-fill: black;"
            );
        }
    }

    /**
     * private method here to set scaling but in reality uses Helper class
     * I made as much of the logic as possible in the helper class so I can test more of it
     */
    void applyScaleToUI() {
        double factor = client.utils.PortionSizingHelper.combinedFactor(scaleFactor, portionFactor);
        if (currentRecipe == null) {
            numberOfServingsLabel.setText("Number of Servings: -");
            if (portionLabel != null) portionLabel.setText("Portion factor: -");
            return;
        }

        numberOfServingsLabel.setText(
                RecipeScalingHelper.formatServingsLine(
                        currentRecipe.getNumberOfServings(), factor)
        );

        if (portionLabel != null) {
            portionLabel.setText(client.utils.PortionSizingHelper.formatPortionLine(portionFactor));
        }

        if (currentRecipe != null && currentRecipe.getIngredients() != null) {
            populateNutritionTotals(currentRecipe.getIngredients());
        }

        recipeIngredientList.refresh();
    }

    /**
     * Runs when scale button is pressed, creates a TextInputDialog for user to change scale factor
     */
    @FXML
    private void onScaleRecipe() {
        if (currentRecipe == null) return;

        TextInputDialog dialog = new TextInputDialog(String.valueOf(scaleFactor));
        dialog.setTitle("Scale Recipe");
        dialog.setHeaderText("Scale displayed amounts (client-only)");
        dialog.setContentText("Enter scale factor (e.g. 0.5, 2, 1.25):");

        dialog.showAndWait().ifPresent(input -> {
            try {
                scaleFactor = RecipeScalingHelper.parseScaleFactorOrThrow(input);
                applyScaleToUI();
            } catch (NumberFormatException ex) {
                new Alert(Alert.AlertType.ERROR, "Scale factor must be a number.").showAndWait();
            } catch (IllegalArgumentException ex) {
                new Alert(Alert.AlertType.ERROR, ex.getMessage()).showAndWait();
            }
        });
    }

    /**
     * Reset scale factor
     */
    public void resetScaleFactor() {
        scaleFactor = 1.0;
    }

    /**
     * Resets the portion factor
     */
    void resetPortionFactor() {
        portionFactor = 1.0;
    }

    /**
     * Runs when the scale portion size button is pressed and opens a TextInputDialog
     */
    @FXML
    private void onChangePortionSize(){
        if (currentRecipe == null) return;

        TextInputDialog dialog = new TextInputDialog(String.valueOf(portionFactor));
        dialog.setTitle("Portion Size");
        dialog.setHeaderText("Scale portion size (client-only)");
        dialog.setContentText("Enter portion factor (e.g. 0.5, 2, 1.25):");

        dialog.showAndWait().ifPresent(input -> {
            try {
                portionFactor = client.utils.PortionSizingHelper.parsePortionFactorOrThrow(input);
                applyScaleToUI();
            } catch (NumberFormatException ex) {
                new Alert(Alert.AlertType.ERROR, "Portion factor must be a number.").showAndWait();
            } catch (IllegalArgumentException ex) {
                new Alert(Alert.AlertType.ERROR, ex.getMessage()).showAndWait();
            }
        });
    }

    @FXML
    public void onEditServingsClick() {
        if (currentRecipe == null) return;

        int oldServings = currentRecipe.getNumberOfServings();

        TextInputDialog dialog = new TextInputDialog(String.valueOf(oldServings));
        dialog.setTitle("Edit Servings");
        dialog.setHeaderText("Change number of servings");
        dialog.setContentText("Number of servings:");

        Optional<String> result = dialog.showAndWait();
        if (result.isEmpty()) return;

        int newServings;
        try {
            newServings = Integer.parseInt(result.get().trim());
            if (newServings <= 0) {
                new Alert(Alert.AlertType.ERROR, "Number of servings must be at least 1.").showAndWait();
                return;
            }
        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.ERROR, "Number of servings must be a whole number.").showAndWait();
            return;
        }

        if (newServings == oldServings) return;

        try {
            // update locally
            currentRecipe.setNumberOfServings(newServings);

            // to server
            RecipeDTO updated = api.updateRecipe(currentRecipe);

            // keep local model in sync + refresh UI
            currentRecipe = updated;
            applyScaleToUI(); // updates numberOfServingsLabel correctly using your helper
        } catch (Exception e) {
            // revert on failure
            currentRecipe.setNumberOfServings(oldServings);
            applyScaleToUI();

            new Alert(Alert.AlertType.ERROR, "Failed to update servings: " + e.getMessage()).showAndWait();
        }
    }
}
