package commons;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class RecipeIngredientTest {

    @Test
    void checkConstructor() {
        var ingredient = new Ingredient("Sugar", 0, 0, 100);
        var recipe = new Recipe("Cake");
        var ri = new RecipeIngredient(ingredient, recipe, 50, Unit.GRAMS);

        assertEquals(ingredient, ri.ingredient);
        assertEquals(recipe, ri.recipe);
        assertEquals(50, ri.amount);
        assertEquals(Unit.GRAMS, ri.unit);
    }

    @Test
    void equalsHashCode() {
        var ing = new Ingredient("Butter", 1, 10, 1);
        var rec = new Recipe("Cookie");

        var a = new RecipeIngredient(ing, rec, 100, Unit.GRAMS);
        var b = new RecipeIngredient(ing, rec, 100, Unit.GRAMS);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void notEqualsHashCode() {
        var ing = new Ingredient("Butter", 1, 10, 1);
        var rec = new Recipe("Cookie");

        var a = new RecipeIngredient(ing, rec, 100, Unit.GRAMS);
        var b = new RecipeIngredient(ing, rec, 200, Unit.GRAMS);

        assertNotEquals(a, b);
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void hasToString() {
        var ri = new RecipeIngredient(
                new Ingredient("Salt", 0, 0, 0),
                new Recipe("Soup"),
                5,
                Unit.TABLESPOON
        );

        var actual = ri.toString();

        assertTrue(actual.contains(RecipeIngredient.class.getSimpleName()));
        assertTrue(actual.contains("ingredient"));
        assertTrue(actual.contains("recipe"));
        assertTrue(actual.contains("amount"));
        assertTrue(actual.contains("unit"));
    }
}
