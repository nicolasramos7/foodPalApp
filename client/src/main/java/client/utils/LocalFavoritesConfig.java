package client.utils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * This helper class will handle everything that has to do with
 * storing the favorite recipes in favorites_config.json (repo root)
 *
 * The storage format is:
 * {
 *  "favorites": [1, 5, 9]
 *  }
 *
 * This is to NOT depend on the server for favorite recipes
 * This implementation avoids adding JSON libraries btw just to keep it simple
 */
public class LocalFavoritesConfig {
    private static final Pattern FAVORITES_ARRAY =
            Pattern.compile("\"favorites\"\\s*:\\s*\\[(.*?)\\]", Pattern.DOTALL);

    private final Path configPath;
    /**
     * Constructs a LocalFavoritesConfig using the given configuration file path.
     *
     * @param configPath the path to the favorites_config.json file
     */
    public LocalFavoritesConfig(Path configPath) {
        this.configPath = Objects.requireNonNull(configPath);
    }

    /**
     * Reads favorites from favorites_config.json.
     * @return If missing/invalid, returns empty set.
     */
    public Set<Long> loadFavorites() {
        String json = readFileOrEmpty();
        Matcher m = FAVORITES_ARRAY.matcher(json);
        if (!m.find()) return new HashSet<>();

        String inside = m.group(1).trim();
        if (inside.isEmpty()) return new HashSet<>();

        Set<Long> out = new HashSet<>();
        for (String part : inside.split(",")) {
            String t = part.trim();
            if (t.isEmpty()) continue;
            try {
                out.add(Long.parseLong(t));
            } catch (NumberFormatException ignored) {
                //skip invalid entries
            }
        }
        return out;
    }
    /**
     * Saves the given set of favorite recipe IDs to the configuration file.
     *
     * @param favorites the set of favorite recipe IDs to save
     * @throws IllegalStateException if the configuration file is empty
     */
    public void saveFavorites(Set<Long> favorites) {
        Objects.requireNonNull(favorites);

        String json = readFileOrEmpty();
        String newArray = buildArray(favorites);

        if (json.isBlank()) {
            throw new IllegalStateException(
                    "favorites_config.json is empty: " + configPath.toAbsolutePath());
        }

        Matcher m = FAVORITES_ARRAY.matcher(json);
        if (m.find()) {
            String replaced = m.replaceFirst("\"favorites\": " +
                    Matcher.quoteReplacement(newArray));
            writeFile(replaced);
        } else {
            // insert favorites before last }
            int idx = json.lastIndexOf('}');
            if (idx == -1) {
                String minimal = "{\n  \"favorites\": " + newArray + "\n}\n";
                writeFile(minimal);
                return;
            }

            String before = json.substring(0, idx).trim();
            String after = json.substring(idx);

            //adds comma if needed
            if (!before.endsWith("{")) {
                before = before + ",";
            }

            String updated = before + "\n  \"favorites\": " + newArray + "\n" + after;
            writeFile(updated);
        }
    }

    /**
     * ensures the recipe id is found in the array in the config
     * @param recipeId recipe in question
     * @return true if found, false if not
     */
    public boolean isFavorite(long recipeId) {
        return loadFavorites().contains(recipeId);
    }

    /**
     * toggles favorite for a recipeID
     * @param recipeId recipe in question
     * @return boolean regarding if the recipe is now a favorite or not
     */
    public boolean toggleFavorite(long recipeId) {
        Set<Long> favs = loadFavorites();
        boolean nowFav;
        if (favs.contains(recipeId)) {
            favs.remove(recipeId);
            nowFav = false;
        } else {
            favs.add(recipeId);
            nowFav = true;
        }
        saveFavorites(favs);
        return nowFav;
    }

    /**
     * Helper method to construct the array that will be placed in the config file
     * @param favorites set of recipe ids that will be in the array
     * @return array in the form of a string
     */
    private String buildArray(Set<Long> favorites) {
        List<Long> sorted = new ArrayList<>(favorites);
        Collections.sort(sorted);
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < sorted.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(sorted.get(i));
        }
        sb.append("]");
        return sb.toString();
    }

    /**
     * helper method to read file
     * @return string version of file, if it doesn't exist (or a exception is thrown) "" is returned
     */
    private String readFileOrEmpty() {
        try {
            if (!Files.exists(configPath)) throw new RuntimeException("Config path not found");
            return Files.readString(configPath, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read config: " + configPath.toAbsolutePath(), e);
        }
    }

    /**
     * helper method to write to file
     * @param content content what will be written into the file
     */
    private void writeFile(String content) {
        try {
            if (configPath.getParent() != null) {
                Files.createDirectories(configPath.getParent());
            }
            Files.writeString(
                    configPath,
                    content,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING
            );
        } catch (IOException e) {
            throw new RuntimeException("Failed to write config: " + configPath, e);
        }
    }

    /**
     * Removes a recipeId from favorites (no-op if not present).
     */
    public void removeFavorite(long recipeId) {
        Set<Long> favs = loadFavorites();
        if (favs.remove(recipeId)) {
            saveFavorites(favs);
        }
    }

}
