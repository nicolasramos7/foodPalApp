package client.scenes;

import client.api.ServerApi;
import com.google.inject.Inject;
import commons.Ingredient;
import commons.Recipe;
import commons.RecipeIngredient;
import commons.Unit;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.TextFieldListCell;
import javafx.scene.control.cell.ComboBoxListCell;
import javafx.util.StringConverter;
import javafx.util.converter.DefaultStringConverter;
import javafx.util.converter.DoubleStringConverter;
import javafx.event.ActionEvent;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controller for the "Add Recipe" scene using multiple editable ListViews.
 * <p>
 * This class allows users to create a recipe with ingredients, amounts, units, nutritional values,
 * and preparation steps. It provides methods to add rows dynamically
 * and submit the recipe to the server.
 */
public class AddRecipeCtrl2 implements Initializable {

    /** API utility to communicate with the server. */
    private final ServerApi serverApi;

    /** Main controller to manage scene switching. */
    private final MainCtrl mainCtrl;

    /** Button to go back to the overview scene. */
    @FXML
    private Button backButton;

    /** ListView for ingredient amounts. */
    @FXML
    private ListView<Double> amountViewList;

    /** Button to finalize and create the recipe. */
    @FXML
    private Button done;

    /** ListView for ingredient names. */
    @FXML
    private ListView<String> ingredientViewList;

    /** TextField for entering the recipe name. */
    @FXML
    private TextField recipeName;

    /** ListView for preparation steps. */
    @FXML
    private ListView<String> stepViewList;

    /** ListView for ingredient units. */
    @FXML
    private ListView<Unit> unitViewList;

    /** ListView for carbohydrate values of ingredients. */
    @FXML
    private ListView<Double> carbohydrateViewList;

    /** ListView for fat values of ingredients. */
    @FXML
    private ListView<Double> fatViewList;

    /** ListView for protein values of ingredients. */
    @FXML
    private ListView<Double> proteinViewList;

    /**
     * Constructor with dependency injection.
     *
     * @param serverApi API utility to handle server requests
     * @param mainCtrl  main controller for scene management
     */
    @Inject
    public AddRecipeCtrl2(ServerApi serverApi, MainCtrl mainCtrl) {
        this.serverApi = serverApi;
        this.mainCtrl = mainCtrl;
    }

    /**
     * Initializes the controller and configures the editable ListViews with converters.
     *
     * @param location  the location used to resolve relative paths for the root object
     * @param resources the resources used to localize the root object
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        StringConverter<String> strConverter = new DefaultStringConverter();
        DoubleStringConverter doubleConverter = new DoubleStringConverter();

        ingredientViewList.setEditable(true);
        stepViewList.setEditable(true);
        unitViewList.setEditable(true);
        amountViewList.setEditable(true);
        carbohydrateViewList.setEditable(true);
        fatViewList.setEditable(true);
        proteinViewList.setEditable(true);

        ingredientViewList.setCellFactory(param -> new TextFieldListCell<>(strConverter));
        unitViewList.setCellFactory(ComboBoxListCell.forListView(
                new StringConverter<>() {
                    @Override
                    public String toString(Unit unit) {
                        return unit == null ? "" : unit.getUnit();
                    }

                    @Override
                    public Unit fromString(String text) {
                        try {
                            return Unit.fromString(text);
                        } catch (Exception e) {
                            return Unit.GRAMS;
                        }
                    }
                },
                Unit.values()
        ));

        stepViewList.setCellFactory(param -> new TextFieldListCell<>(strConverter));
        amountViewList.setCellFactory(param -> new TextFieldListCell<>(doubleConverter));
        carbohydrateViewList.setCellFactory(param -> new TextFieldListCell<>(doubleConverter));
        fatViewList.setCellFactory(param -> new TextFieldListCell<>(doubleConverter));
        proteinViewList.setCellFactory(param -> new TextFieldListCell<>(doubleConverter));
    }

    /**
     * Optional method to refresh or reset UI fields.
     */
    public void refresh() {
        // Optional: clear fields or reset UI
    }

    /**
     * Goes back to the overview scene.
     */
    @FXML
    public void back() {
        mainCtrl.showOverview();
    }

    /**
     * Adds a new empty ingredient row to all relevant ListViews.
     *
     * @param event the action event triggered by clicking the add button
     */
    @FXML
    void addIngredientInfo(ActionEvent event) {
        ingredientViewList.getItems().add("");
        unitViewList.getItems().add(Unit.GRAMS);
        amountViewList.getItems().add(0.0);
        proteinViewList.getItems().add(0.0);
        fatViewList.getItems().add(0.0);
        carbohydrateViewList.getItems().add(0.0);

        if (!ingredientViewList.getItems().isEmpty()) {
            ingredientViewList.scrollTo(ingredientViewList.getItems().size() - 1);
        }
    }

    /**
     * Adds a new empty preparation step.
     *
     * @param event the action event triggered by clicking the add step button
     */
    @FXML
    void addstep(ActionEvent event) {
        stepViewList.getItems().add("");
    }

    /**
     * Creates a recipe object from the current form inputs and sends it to the server.
     *
     * @param event the action event triggered by clicking the "done" button
     */
    @FXML
    void createRecipe(ActionEvent event) {
        String name = recipeName.getText();
        if (name == null) return;

        Recipe newRecipe = new Recipe(name);

        ObservableList<String> ingredientNames = ingredientViewList.getItems();
        ObservableList<Unit> unitNames = unitViewList.getItems();
        ObservableList<Double> amounts = amountViewList.getItems();
        ObservableList<Double> proteins = proteinViewList.getItems();
        ObservableList<Double> fats = fatViewList.getItems();
        ObservableList<Double> carbs = carbohydrateViewList.getItems();

        int size = ingredientNames.size();
        if (size != unitNames.size() || size != amounts.size()) {
            System.out.println("Miss Input");
            return;
        }

        List<RecipeIngredient> recipeIngredients = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            String ingName = ingredientNames.get(i).trim();
            Unit unit = unitNames.get(i);
            Double amount = amounts.get(i);
            Double protein = proteins.get(i);
            Double fat = fats.get(i);
            Double carb = carbs.get(i);

            Ingredient ing = new Ingredient(ingName, protein, fat, carb);
            Unit safeUnit = (unit == null) ? Unit.GRAMS : unit;
            double safeAmount = normalizeAmountForUnit(amount, safeUnit);

            recipeIngredients.add(new RecipeIngredient(ing, newRecipe, safeAmount, safeUnit));
        }

        List<String> steps = new ArrayList<>();
        for (String description : stepViewList.getItems()) {
            if (!description.trim().isEmpty()) {
                steps.add(description);
            }
        }

        try {
            // serverApi.postRecipe(newRecipe);
            mainCtrl.showOverview();
        } catch (Exception e) {
            System.err.println("Failed to create recipe on server: " + e.getMessage());
        }
    }

    /**
     * Normalizes the amount for special units such as "TO_TASTE", "PINCH", and "DASH".
     *
     * @param amount the original amount entered
     * @param unit   the unit of measurement
     * @return a safe numeric amount
     */
    private double normalizeAmountForUnit(Double amount, Unit unit) {
        if (unit == null) return amount == null ? 0.0 : amount;

        if (unit == Unit.TO_TASTE) {
            return 0.0;
        }

        if (unit == Unit.PINCH || unit == Unit.DASH) {
            if (amount == null || amount <= 0.0) {
                return 1.0;
            }
        }

        return amount == null ? 0.0 : amount;
    }
}
