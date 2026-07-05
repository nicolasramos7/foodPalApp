package commons;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class IngredientTest {

    @Test
    void checkConstructor() {
        var i = new Ingredient("Salt", 0, 0, 100);

        assertEquals("Salt", i.name);
        assertEquals(0, i.protein);
        assertEquals(0, i.fat);
        assertEquals(100, i.carbs);
    }

    @Test
    void equalsHashCode() {
        var a = new Ingredient("Flour", 10, 1, 75);
        var b = new Ingredient("Flour", 10, 1, 75);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void notEqualsHashCode() {
        var a = new Ingredient("Flour", 10, 1, 75);
        var b = new Ingredient("Flour", 10, 1, 80);

        assertNotEquals(a, b);
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void caloriesCalculation() {
        var i = new Ingredient("Butter", 1, 10, 1);

        // calories = 4 * protein + 4 * carbs + 9 * fat
        assertEquals(98, i.getCalories());
    }

    @Test
    void hasToString() {
        var actual = new Ingredient("Salt", 0, 0, 0).toString();

        assertTrue(actual.contains(Ingredient.class.getSimpleName()));
        assertTrue(actual.contains("name"));
        assertTrue(actual.contains("protein"));
    }
}
