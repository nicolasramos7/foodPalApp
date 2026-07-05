package client.scenes;

import client.scenes.AddRecipeController;
import client.scenes.MainCtrl;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class AddRecipeCtrlTest {

    static class FakeMainCtrl extends MainCtrl {
        boolean overviewCalled = false;

        @Override
        public void showOverview() {
            overviewCalled = true;
        }
    }


}
