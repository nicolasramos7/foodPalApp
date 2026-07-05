package client.util;

import client.utils.RecipeScalingHelper;
import commons.Unit;
import commons.dto.IngredientDTO;
import commons.dto.RecipeIngredientDTO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class RecipeScalingHelperTests {
    @Test
    void parseScaleFactorAcceptsDotDecimal() {
        double f = RecipeScalingHelper.parseScaleFactorOrThrow("1.25");
        assertEquals(1.25, f, 1e-9);
    }

    @Test
    void parseScaleFactorAcceptsCommaDecimal() {
        double f = RecipeScalingHelper.parseScaleFactorOrThrow("1,25");
        assertEquals(1.25, f, 1e-9);
    }

    @Test
    void parseScaleFactorRejectsZeroAndNegative() {
        assertThrows(IllegalArgumentException.class,
                () -> RecipeScalingHelper.parseScaleFactorOrThrow("0"));
        assertThrows(IllegalArgumentException.class,
                () -> RecipeScalingHelper.parseScaleFactorOrThrow("-2"));
    }

    @Test
    void scaleAmountMultipliesCorrectly() {
        assertEquals(10.0, RecipeScalingHelper.scaleAmount(5.0, 2.0), 1e-9);
        assertEquals(2.5, RecipeScalingHelper.scaleAmount(5.0, 0.5), 1e-9);
    }

    @Test
    void formatServingsLineScalesAndFormats() {
        String s = RecipeScalingHelper.formatServingsLine(4, 1.5);
        assertEquals("Number of Servings: 6", s);
    }

    @Test
    void formatIngredientLineScalesAndFormats() {
        IngredientDTO flour = new IngredientDTO(1, "Flour", 0, 0, 0);

        RecipeIngredientDTO ri = new RecipeIngredientDTO();
        ri.setIngredient(flour);
        ri.setAmount(200);
        ri.setUnit(Unit.GRAMS);

        String line = RecipeScalingHelper.formatIngredientLine(ri, 0.5);
        // 200 * 0.5 = 100
        assertEquals("100 g Flour", line);
    }

    @Test
    void formatIngredientLineKeepsTwoDecimalMax() {
        IngredientDTO milk = new IngredientDTO(2, "Milk", 0, 0, 0);

        RecipeIngredientDTO ri = new RecipeIngredientDTO();
        ri.setIngredient(milk);
        ri.setAmount(1);
        ri.setUnit(Unit.LITERS);

        String line = RecipeScalingHelper.formatIngredientLine(ri, 1.2345);
        // 1 * 1.2345 -> formatted 0.## => 1.23
        assertEquals("1.23 L Milk", line);
    }

}
