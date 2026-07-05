package client.ui;

import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ScreensTest {

    @Test
    void values_containsExactlyTheExpectedScreens_inOrder() {
        assertEquals(List.of(Screens.LIST, Screens.DETAIL), List.of(Screens.values()));
    }

    @Test
    void valueOf_parsesValidNames() {
        assertSame(Screens.LIST, Screens.valueOf("LIST"));
        assertSame(Screens.DETAIL, Screens.valueOf("DETAIL"));
    }

    @Test
    void valueOf_rejectsInvalidNames() {
        assertThrows(IllegalArgumentException.class, () -> Screens.valueOf("UNKNOWN"));
        assertThrows(IllegalArgumentException.class, () -> Screens.valueOf("list")); // enums are case-sensitive
    }

    @Test
    void enumSet_allOf_containsBothValues() {
        EnumSet<Screens> all = EnumSet.allOf(Screens.class);
        assertEquals(2, all.size());
        assertTrue(all.contains(Screens.LIST));
        assertTrue(all.contains(Screens.DETAIL));
    }

    @Test
    void names_matchEnumIdentifiers() {
        assertEquals("LIST", Screens.LIST.name());
        assertEquals("DETAIL", Screens.DETAIL.name());
    }

    private static class FakeHost implements ScreenManager.ScreenHost {
        boolean overviewCalled;
        boolean addCalled;
        boolean recipeDetailCalled;
        boolean editCalled;
        long passedId = -1;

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



}
