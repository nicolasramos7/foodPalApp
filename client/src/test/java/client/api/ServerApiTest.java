package client.api;

import client.config.Config;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ServerApiTest {
    @Test
    void testServerApiConstruction() {
        //a minimal configuration for constructing the API
        Config config = new Config();
        config.serverUrl = "http://localhost:8080";
        //checks if the server api initialises correctly with the given config
        ServerApi api = new ServerApi(config);
        assertNotNull(api);
    }
    @Test
    void testRecipeUrlFormat() throws Exception {
        //set up a URL to verify it is retained for request building
        Config config = new Config();
        config.serverUrl = "http://localhost:8080";
        //creates the API instance using the test config
        ServerApi api = new ServerApi(config);
        assertEquals("http://localhost:8080", config.serverUrl);
    }
    @Test
    //bad weather testing
    void testGetRecipesFailsWhenServerUnavailable() {
        Config config = new Config();
        config.serverUrl = "http://localhost:9999";

        ServerApi api = new ServerApi(config);

        // Expect an exception because no server exists on this port.
        assertThrows(Exception.class, api::getRecipes);
    }
    @Test
    void testConstructorAcceptsConfigButUrlCannotBeNull() {
        Config config = new Config();
        config.serverUrl = null;

        ServerApi api = new ServerApi(config);

        // Calling any API method with a null URL must fail.
        assertThrows(Exception.class, api::getRecipes);
    }
    @Test
    void testRecipeUrlBuilding() {
        Config config = new Config();
        config.serverUrl = "http://localhost:8080";

        ServerApi api = new ServerApi(config);

        String url = api.buildRecipeUrl(5);

        assertEquals("http://localhost:8080/recipes/5", url);
    }
}
