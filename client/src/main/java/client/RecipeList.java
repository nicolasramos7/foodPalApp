package client;
import static com.google.inject.Guice.createInjector;
import java.io.IOException;
import java.net.URISyntaxException;
import client.scenes.*;
import com.google.inject.Injector;

import javafx.application.Application;
import javafx.stage.Stage;


public class RecipeList extends Application {

    private static final Injector INJECTOR = createInjector(new MyModule());
    private static final MyFXML FXML = new MyFXML(INJECTOR);

    /**
     *  main method for recipeList in Clients
     *
     * @param args String array for main method arguments
     * @throws URISyntaxException indicates that a string could not be parsed as a URI reference.
     * @throws IOException        throws Input/Output exception
     */
    public static void main(String[] args) throws URISyntaxException, IOException {
        launch();
    }

    @Override
    public void start(Stage primaryStage) throws Exception {

//        var overview = FXML.load(RecipeListController.class, "ui", "recipe_list.fxml");
        var add = FXML.load(AddRecipeCtrl2.class, "client", "scenes", "add_recipe2.fxml");
//        var detail = FXML.load(RecipeDetailController.class, "ui", "recipe_detail.fxml");


        var mainCtrl = INJECTOR.getInstance(TempCtrl.class);
        mainCtrl.initialize(primaryStage, add);
    }
}