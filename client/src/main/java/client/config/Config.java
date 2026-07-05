package client.config;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Client configuration class for storing application settings.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Config {

    /** The URL of the backend server. */
    public String serverUrl = "http://localhost:8080";

    /** The ID of the last opened recipe. */
    public String lastOpenedRecipe;

    /** Theme setting: "light" or "dark". Default is "light". */
    public String theme = "light";

    /** Path where the configuration JSON is stored. */
    private static final Path CONFIG_PATH = Paths.get("config.json");

    /**
     * Default constructor for Config.
     */
    public Config() {}

    /**
     * Loads the configuration from disk, or creates a default one if it doesn't exist.
     *
     * @return the loaded or newly created configuration
     */
    public static Config load() {
        ObjectMapper mapper = new ObjectMapper();
        File file = CONFIG_PATH.toFile();

        if (file.exists()) {
            try {
                return mapper.readValue(file, Config.class);
            } catch (IOException e) {
                System.err.println("Could not read config.json, using defaults");
                e.printStackTrace();
            }
        }

        // If the file doesn't exist or reading failed: use defaults
        Config cfg = new Config();
        cfg.save(); // write a fresh config.json
        return cfg;
    }

    /**
     * Saves the current configuration to disk.
     */
    public void save() {
        ObjectMapper mapper = new ObjectMapper();
        try {
            mapper.writerWithDefaultPrettyPrinter()
                    .writeValue(CONFIG_PATH.toFile(), this);
        } catch (IOException e) {
            System.err.println("Could not save config.json");
            e.printStackTrace();
        }
    }

    /**
     * Checks if the current theme is dark.
     *
     * @return true if the theme is "dark" (case-insensitive), false otherwise
     */
    public boolean isDarkTheme() {
        return "dark".equalsIgnoreCase(theme);
    }

    /**
     * Switches the theme to dark and persists the configuration.
     */
    public void setDarkThemeAndSave() {
        this.theme = "dark";
        save();
    }

    /**
     * Switches the theme to light and persists the configuration.
     */
    public void setLightThemeAndSave() {
        this.theme = "light";
        save();
    }

    /**
     * Updates the ID of the last opened recipe.
     *
     * @param recipeId ID of the recipe to remember
     * @param autoSave if true, the configuration is saved immediately
     */
    public void updateLastOpenedRecipe(String recipeId, boolean autoSave) {
        this.lastOpenedRecipe = recipeId;
        if (autoSave) {
            save();
        }
    }

}
