package client;
import static com.google.inject.Guice.createInjector;
import java.io.IOException;
import java.net.URISyntaxException;
import client.config.Config;
import client.scenes.*;
import com.google.inject.Injector;
import client.utils.ServerUtils;
import javafx.application.Application;
import javafx.stage.Stage;


public class Main extends Application {

    private static final Injector INJECTOR = createInjector(new MyModule());
    private static final MyFXML FXML = new MyFXML(INJECTOR);

    /**
     * Main method for Main in Clients
     * @param args String array for main method arguments
     * @throws URISyntaxException indicates that a string could not be parsed as a URI reference.
     * @throws IOException throws Input/Output exception
     */
    public static void main(String[] args) throws URISyntaxException, IOException {
        launch();
    }

    @Override
    public void start(Stage primaryStage) throws Exception {

        var serverUtils = INJECTOR.getInstance(ServerUtils.class);
        if (!serverUtils.isServerAvailable()) {
            var msg = "Server needs to be started before the client, " +
                    "but it does not seem to be available. Shutting down.";
            System.err.println(msg);
            return;
        }

        // TEMPORARY!! To test code written in Config: Kerim
        Config cfg = INJECTOR.getInstance(Config.class);
        cfg.theme = "dark";
        cfg.save();


        var api = INJECTOR.getInstance(client.api.ServerApi.class);

        var overview = FXML.load(RecipeListController.class, "ui", "recipe_list.fxml");

        var add = FXML.load(AddRecipeController.class, "client", "scenes", "add_recipe2.fxml");

        var detail = FXML.load(RecipeDetailController.class, "ui", "recipe_detail.fxml");

        var ingredients = FXML.load(IngredientsListController.class, "ui", "ingredients_list.fxml");

        var ingredientDetail = FXML.load(IngredientDetailController.class,
                "ui", "ingredient_detail.fxml");


        var mainCtrl = INJECTOR.getInstance(MainCtrl.class);
        mainCtrl.initialize(primaryStage, overview, add, detail, ingredients, ingredientDetail);

        var screenManager = INJECTOR.getInstance(client.ui.ScreenManager.class);
        screenManager.show(client.ui.Screens.LIST);
    }
}