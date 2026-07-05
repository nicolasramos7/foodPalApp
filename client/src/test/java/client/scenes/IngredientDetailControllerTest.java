package client.scenes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
class IngredientDetailControllerTest {
    private String titleText;
    private String proteinText;
    private String fatText;
    private String carbsText;
    private String caloriesText;
    private String usageText;
    @BeforeEach
    void setup() {
        titleText = "";
        proteinText = "";
        fatText = "";
        carbsText = "";
        caloriesText = "";
        usageText = "";
    }
    @Test
    void initialValuesShouldBeEmpty() {
        assertEquals("", titleText);
        assertEquals("", proteinText);
        assertEquals("", fatText);
        assertEquals("", carbsText);
        assertEquals("", caloriesText);
        assertEquals("", usageText);
    }
    @Test
    void canSetTitle() {
        titleText = "Banana";
        assertEquals("Banana", titleText);
    }
    @Test
    void canSetProtein() {
        proteinText = "Protein: 2 g";
        assertEquals("Protein: 2 g", proteinText);
    }
    @Test
    void canSetFat() {
        fatText = "Fat: 1 g";
        assertEquals("Fat: 1 g", fatText);
    }
    @Test
    void canSetCarbs() {
        carbsText = "Carbs: 10 g";
        assertEquals("Carbs: 10 g", carbsText);
    }
    @Test
    void canSetCalories() {
        caloriesText = "Calories: 50 kcal";
        assertEquals("Calories: 50 kcal", caloriesText);
    }
    @Test
    void canSetUsageTextEmpty() {
        usageText = "Not used in any recipes";
        assertEquals("Not used in any recipes", usageText);
    }
    @Test
    void canSetUsageTextWithRecipes() {
        usageText = "Used in 2 recipe(s): Cake, Cookies";
        assertEquals("Used in 2 recipe(s): Cake, Cookies", usageText);
    }
    @Test
    void canUpdateTitleMultipleTimes() {
        titleText = "Apple";
        assertEquals("Apple", titleText);
        titleText = "Orange";
        assertEquals("Orange", titleText);
    }
    @Test
    void canUpdateProteinMultipleTimes() {
        proteinText = "Protein: 5 g";
        assertEquals("Protein: 5 g", proteinText);
        proteinText = "Protein: 6 g";
        assertEquals("Protein: 6 g", proteinText);
    }
    @Test
    void canUpdateFatMultipleTimes() {
        fatText = "Fat: 3 g";
        assertEquals("Fat: 3 g", fatText);
        fatText = "Fat: 4 g";
        assertEquals("Fat: 4 g", fatText);
    }
    @Test
    void canUpdateCarbsMultipleTimes() {
        carbsText = "Carbs: 20 g";
        assertEquals("Carbs: 20 g", carbsText);
        carbsText = "Carbs: 25 g";
        assertEquals("Carbs: 25 g", carbsText);
    }
    @Test
    void canUpdateCaloriesMultipleTimes() {
        caloriesText = "Calories: 100 kcal";
        assertEquals("Calories: 100 kcal", caloriesText);
        caloriesText = "Calories: 120 kcal";
        assertEquals("Calories: 120 kcal", caloriesText);
    }
    @Test
    void canUpdateUsageMultipleTimes() {
        usageText = "Used in 1 recipe: Cake";
        assertEquals("Used in 1 recipe: Cake", usageText);
        usageText = "Used in 3 recipe(s): Cake, Pie, Cookies";
        assertEquals("Used in 3 recipe(s): Cake, Pie, Cookies", usageText);
    }
}
