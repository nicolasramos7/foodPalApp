package client.scenes;

import client.scenes.RecipeDetailController;
import commons.Unit;
import commons.dto.IngredientDTO;
import commons.dto.RecipeIngredientDTO;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;

class RecipeDetailControllerTest {

    @Test
    void testResetScaleFactor() {
        RecipeDetailController controller = new RecipeDetailController(null, null);
        controller.scaleFactor = 5.0;
        controller.resetScaleFactor();
        assertEquals(1.0, controller.scaleFactor, "Scale factor should reset to 1.0");
    }

    @Test
    void testRoundMethod() throws Exception {
        RecipeDetailController controller = new RecipeDetailController(null, null);

        // Use reflection to access private round() method
        var roundMethod = RecipeDetailController.class.getDeclaredMethod("round", double.class);
        roundMethod.setAccessible(true);

        double result = (double) roundMethod.invoke(controller, 2.345);
        assertEquals(2.3, result, "round() should round to 1 decimal place");
    }
    @Test
    void testResetPortionFactor() {
        RecipeDetailController controller = new RecipeDetailController(null, null);
        controller.resetPortionFactor(); // should set portionFactor to 1
        // use reflection to access private field portionFactor
        try {
            var portionField = RecipeDetailController.class.getDeclaredField("portionFactor");
            portionField.setAccessible(true);
            double portion = (double) portionField.get(controller);
            assertEquals(1.0, portion, "Portion factor should reset to 1.0");
        } catch (Exception e) {
            fail("Reflection failed: " + e.getMessage());
        }
    }

    @Test
    void testScaleFactorInitialValue() {
        RecipeDetailController controller = new RecipeDetailController(null, null);
        assertEquals(1.0, controller.scaleFactor, "Initial scaleFactor should be 1.0");
    }

    @Test
    void testCurrentRecipeInitiallyNull() {
        RecipeDetailController controller = new RecipeDetailController(null, null);
        assertNull(controller.currentRecipe, "currentRecipe should be null initially");
    }
    void testFormatIngredient() throws Exception {
        RecipeDetailController controller = new RecipeDetailController(null, null);

        IngredientDTO ing = new IngredientDTO(1, "Flour", 0, 0, 0);
        RecipeIngredientDTO ri = new RecipeIngredientDTO();
        ri.setIngredient(ing);
        ri.setAmount(200);
        ri.setUnit(Unit.GRAMS);

        Method formatMethod = RecipeDetailController.class.getDeclaredMethod("formatIngredient", RecipeIngredientDTO.class);
        formatMethod.setAccessible(true);

        String formatted = (String) formatMethod.invoke(controller, ri);
        assertEquals("200.0 g Flour", formatted);
    }

}
