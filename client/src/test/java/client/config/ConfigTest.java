package client.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests for the Config Class
 */
public class ConfigTest {
    private static final Path CONFIG_PATH = Paths.get("config.json");

    //Ensures that each test starts with a known state
    @BeforeEach
    void cleanUpConfigFile() throws IOException {
        Files.deleteIfExists(CONFIG_PATH);
    }

    // If no Config File given
    @Test
    void loadCreatesDefaultConfigWhenFileMissing() throws IOException {
        Files.deleteIfExists(CONFIG_PATH);

        //After we load the config
        Config config = Config.load();

        // if not, we use the defaults
        assertEquals("http://localhost:8080", config.serverUrl);
        assertEquals("light", config.theme);
        // And a file is created
        assertTrue(Files.exists(CONFIG_PATH));
    }

    // If the config is loaded with defaults
    @Test
    void savePersistsChanges() throws IOException {
        Config config = Config.load();

        config.theme = "dark";
        config.lastOpenedRecipe = "42";

        // After we save and load again
        config.save();
        Config config2 = Config.load();

        // Then, changes are persisted
        assertEquals("dark", config2.theme);
        assertEquals("42", config2.lastOpenedRecipe);
    }
}
