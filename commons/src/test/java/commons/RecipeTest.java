package commons;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class RecipeTest {

    @Test
    void checkConstructor() {
        var r = new Recipe("Pasta");

        assertEquals("Pasta", r.name);
        assertNull(r.steps);
        assertNull(r.ingredients);
    }

    @Test
    void equalsHashCode() {
        var a = new Recipe("Cake");
        var b = new Recipe("Cake");

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void notEqualsHashCode() {
        var a = new Recipe("Mazna");
        var b = new Recipe("Hapvanka");

        assertNotEquals(a, b);
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void hasToString() {
        var actual = new Recipe("Bread").toString();

        assertTrue(actual.contains(Recipe.class.getSimpleName()));
        assertTrue(actual.contains("name"));
    }
}
