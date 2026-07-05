package client.utils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

//I thought I would add this as a separate class
// because LocalFavoritesConfig already had a lot going on
public class ConfigPathLocator {
    /**
     * Utility for finding or creating the favorites_config.json file.
     */
    private ConfigPathLocator() {}
    /**
     * Finds or creates "favorites_config.json" in the repo root.
     *
     * @return the path to the config file
     */
    public static Path findFavoritesConfigOrCreate() {
        Path dir = Paths.get(System.getProperty("user.dir")).toAbsolutePath();

        while (dir != null) {
            Path candidate = dir.resolve("favorites_config.json");

            if (Files.exists(candidate) && Files.isRegularFile(candidate)) {
                return candidate;
            }

            // If we are at the repo root (where pom.xml exists), create it there
            Path pom = dir.resolve("pom.xml");
            if (Files.exists(pom) && Files.isRegularFile(pom)) {
                try {
                    if (!Files.exists(candidate)) {
                        Files.writeString(candidate, "{ \"favorites\": [] }\n",
                                StandardCharsets.UTF_8,
                                StandardOpenOption.CREATE_NEW);
                    }
                } catch (IOException e) {
                    throw new RuntimeException(
                            "Failed to create favorites_config.json at: " + candidate, e);
                }
                return candidate;
            }

            dir = dir.getParent();
        }

        throw new IllegalStateException(
                "Could not find repo root (pom.xml) to create favorites_config.json.");
    }

}
