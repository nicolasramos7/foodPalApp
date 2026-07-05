package client.ui;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

/**
 * Tests for the ScreenManager navigation.
 */
class ScreenManagerTest {

    private static class FakeHost implements ScreenManager.ScreenHost {
        boolean overviewCalled;
        boolean addCalled;
        boolean recipeDetailCalled;
        boolean editCalled;      // <- new flag
        long passedId;

        @Override
        public void showOverview() {
            overviewCalled = true;
        }

        @Override
        public void showAdd() {
            addCalled = true;
        }

        @Override
        public void showRecipeDetail(long id) {
            recipeDetailCalled = true;
            passedId = id;
        }



        @Override
        public void showIngredients() {

        }

        @Override
        public void showIngredientDetail(long id) {

        }
    }



    @Test
    void showListDelegatesToOverview() {
        FakeHost host = new FakeHost();
        ScreenManager screenManager = new ScreenManager(host);

        screenManager.show(Screens.LIST);

        assertTrue(host.overviewCalled);
        assertFalse(host.addCalled);
        assertFalse(host.recipeDetailCalled);
        assertFalse(host.editCalled);
    }

    @Test
    void showDetailEnumThrowsIllegalArgumentException() {
        FakeHost host = new FakeHost();
        ScreenManager screenManager = new ScreenManager(host);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> screenManager.show(Screens.DETAIL));

        assertTrue(ex.getMessage().contains("Unknown screen"));
        // Ensure no delegation happened
        assertFalse(host.overviewCalled);
        assertFalse(host.addCalled);
        assertFalse(host.recipeDetailCalled);
        assertFalse(host.editCalled);
    }

    @Test
    void showListMethodDelegatesToOverview() {
        FakeHost host = new FakeHost();
        ScreenManager screenManager = new ScreenManager(host);

        screenManager.showList();

        assertTrue(host.overviewCalled);
        assertFalse(host.addCalled);
        assertFalse(host.recipeDetailCalled);
        assertFalse(host.editCalled);
    }





    @Test
    void showDetailWithIdDelegatesAndPassesId() {
        FakeHost host = new FakeHost();
        ScreenManager screenManager = new ScreenManager(host);

        screenManager.showDetail(99L);

        assertTrue(host.recipeDetailCalled);
        assertEquals(99L, host.passedId);
        assertFalse(host.overviewCalled);
        assertFalse(host.addCalled);
        assertFalse(host.editCalled);
    }

    @Test
    void showIngredientsDelegatesToHost() {
        FakeHost host = new FakeHost();
        ScreenManager screenManager = new ScreenManager(host);

        screenManager.showIngredients();

        assertFalse(host.overviewCalled);
        assertFalse(host.addCalled);
        assertFalse(host.recipeDetailCalled);
        assertFalse(host.editCalled);
    }



}
