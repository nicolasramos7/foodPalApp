package client.api;

import client.config.Config;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import commons.dto.IngredientDTO;
import commons.dto.IngredientUsageDTO;
import commons.dto.RecipeDTO;
import commons.dto.RecipeIngredientDTO;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

public class ServerApi {

    private final Config config;
    private final HttpClient client;
    private final ObjectMapper objectMapper;

    /**
     * Constructs a ServerApi instance with the provided configuration.
     *
     * @param config configuration containing server URL and settings
     */
    @Inject
    public ServerApi(Config config) {
        this.config = config;
        this.client = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Retrieves all recipes from the server.
     *
     * @return a list of RecipeDTO objects
     * @throws Exception if an error occurs during the HTTP request or response parsing
     */
    public List<RecipeDTO> getRecipes() throws Exception {
        String url = config.serverUrl + "/recipes";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());

        return objectMapper.readValue(
                response.body(),
                new TypeReference<List<RecipeDTO>>() {}
        );
    }

    /**
     * Builds a URL for a recipe with the given ID.
     *
     * @param id recipe ID
     * @return URL string for the recipe
     */
    String buildRecipeUrl(long id) {
        return config.serverUrl + "/recipes/" + id;
    }

    /**
     * Retrieves a recipe by its ID from the server.
     *
     * @param id recipe ID
     * @return the RecipeDTO for the specified ID
     * @throws Exception if an error occurs during the HTTP request or response parsing
     */
    public RecipeDTO getRecipe(long id) throws Exception {
        String url = config.serverUrl + "/recipes/" + id;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());

        return objectMapper.readValue(
                response.body(),
                RecipeDTO.class
        );
    }

    /**
     * Creates a new recipe on the server (for cloning purposes).
     *
     * @param recipe the recipe to create
     * @return the created RecipeDTO with its new ID
     * @throws Exception if an error occurs during the HTTP request or response parsing
     */
    public RecipeDTO createRecipe(RecipeDTO recipe) throws Exception {
        String url = config.serverUrl + "/recipes";

        String jsonBody = objectMapper.writeValueAsString(recipe);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());

        return objectMapper.readValue(response.body(), RecipeDTO.class);
    }

    /**
     * Adds a new recipe to the server.
     *
     * @param recipe the recipe data to add
     * @return the created RecipeDTO returned by the server (with generated ID)
     * @throws Exception if an error occurs during the HTTP request or response parsing
     */
    public RecipeDTO addRecipe(RecipeDTO recipe) throws Exception {
        String url = config.serverUrl + "/recipes";
        String json = objectMapper.writeValueAsString(recipe);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("Failed to add recipe: " + response.body());
        }
        return objectMapper.readValue(response.body(), new TypeReference<RecipeDTO>() {});
    }

    /**
     * Retrieves recipes by their name.
     *
     * @param name recipe name
     * @return list of recipes matching the name
     * @throws Exception if the server request fails
     */
    public List<RecipeDTO> getRecipesByName(String name) throws Exception {
        String encoded = URLEncoder.encode(name, StandardCharsets.UTF_8)
                .replace("+", "%20");

        String url = config.serverUrl + "/recipes?name=" + encoded;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        return objectMapper.readValue(
                response.body(),
                new TypeReference<List<RecipeDTO>>() {}
        );
    }

    /**
     * Searches recipes by a query string.
     *
     * @param q search query
     * @return list of recipes matching the search
     * @throws Exception if the server request fails
     */
    public List<RecipeDTO> searchRecipes(String q) throws Exception {
        String encoded = URLEncoder.encode(q, StandardCharsets.UTF_8);
        String url = config.serverUrl + "/recipes/search?q=" + encoded;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        return objectMapper.readValue(response.body(), new TypeReference<List<RecipeDTO>>() {});
    }

    /**
     * Updates an existing recipe on the server.
     *
     * @param recipe the recipe to update
     * @return the updated RecipeDTO returned by the server
     * @throws Exception if the server request fails
     */
    public RecipeDTO updateRecipe(RecipeDTO recipe) throws Exception {
        String url = config.serverUrl + "/recipes/" + recipe.getId();
        String json = objectMapper.writeValueAsString(recipe);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("Failed to update recipe: " + response.body());
        }
        return objectMapper.readValue(response.body(), new TypeReference<RecipeDTO>() {});
    }

    /**
     * Deletes a recipe by its ID.
     *
     * @param id the recipe ID to delete
     * @throws Exception if the server request fails
     */
    public void deleteRecipe(long id) throws Exception {
        String url = config.serverUrl + "/recipes/" + id;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .DELETE()
                .build();

        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200 && response.statusCode() != 204) {
            throw new RuntimeException("Failed to delete recipe: " + response.body());
        }
    }

    /**
     * Updates the amount and unit of a specific ingredient in a recipe.
     *
     * @param recipeId id of the recipe containing the ingredient
     * @param recipeIngredientId id of the recipe ingredient to update
     * @param recipeIngredientDTO DTO containing the new amount and unit
     * @return the updated RecipeIngredientDTO returned by the server
     * @throws Exception if the HTTP request or response parsing fails
     */
    public RecipeIngredientDTO editRecipeIngredient(
            long recipeId,
            long recipeIngredientId,
            RecipeIngredientDTO recipeIngredientDTO) throws Exception {
        String url = config.serverUrl
                + "/recipes/" + recipeId
                + "/ingredients/" + recipeIngredientId;
        String jsonBody = objectMapper.writeValueAsString(recipeIngredientDTO);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());
        return objectMapper.readValue(response.body(), RecipeIngredientDTO.class);
    }

    /**
     * Deletes a specific ingredient from a recipe.
     *
     * @param recipeId id of the recipe
     * @param recipeIngredientId id of the recipe ingredient to delete
     * @throws Exception if the server request fails
     */
    public void deleteRecipeIngredient(long recipeId, long recipeIngredientId) throws Exception {
        String url = config.serverUrl
                + "/recipes/" + recipeId
                + "/ingredients/" + recipeIngredientId;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .DELETE()
                .build();

        client.send(request, HttpResponse.BodyHandlers.discarding());
    }

    /**
     * Adds a step to a recipe.
     *
     * @param recipeId recipe ID
     * @param step the step description
     * @return the updated RecipeDTO containing the new step
     * @throws Exception if the server request fails
     */
    public RecipeDTO addStep(long recipeId, String step) throws Exception {
        String url = config.serverUrl + "/recipes/" + recipeId + "/steps";

        String jsonBody = objectMapper.writeValueAsString(step);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("Failed to add step: " + response.body());
        }

        return objectMapper.readValue(response.body(), RecipeDTO.class);
    }

    /**
     * Deletes a step from a recipe by its index.
     *
     * @param recipeId recipe ID
     * @param index index of the step to delete
     * @return the updated RecipeDTO without the deleted step
     * @throws Exception if the server request fails
     */
    public RecipeDTO deleteStep(long recipeId, int index) throws Exception {
        String url = config.serverUrl
                + "/recipes/" + recipeId + "/steps/" + index;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .DELETE()
                .build();

        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("Failed to delete step: " + response.body());
        }

        return objectMapper.readValue(response.body(), RecipeDTO.class);
    }

    /**
     * Updates a step in a recipe.
     *
     * @param recipeId recipe ID
     * @param index index of the step to update
     * @param step new step description
     * @return the updated RecipeDTO containing the modified step
     * @throws Exception if the server request fails
     */
    public RecipeDTO updateStep(long recipeId, int index, String step) throws Exception {
        String url = config.serverUrl
                + "/recipes/" + recipeId + "/steps/" + index;

        String jsonBody = objectMapper.writeValueAsString(step);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("Failed to update step: " + response.body());
        }

        return objectMapper.readValue(response.body(), RecipeDTO.class);
    }

    /**
     * Retrieves all ingredients from the server.
     *
     * @return list of IngredientDTO objects
     * @throws Exception if the server request fails
     */
    public List<IngredientDTO> getAllIngredients() throws Exception {
        String url = config.serverUrl + "/ingredients";
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        return objectMapper.readValue(response.body(),
                objectMapper.getTypeFactory()
                        .constructCollectionType(List.class, IngredientDTO.class));
    }

    /**
     * Creates a new ingredient on the server.
     *
     * @param ingredientDTO the ingredient to create
     * @return the created IngredientDTO
     * @throws Exception if the server request fails
     */
    public IngredientDTO createIngredient(IngredientDTO ingredientDTO) throws Exception {
        String url = config.serverUrl + "/ingredients";
        String jsonBody = objectMapper.writeValueAsString(ingredientDTO);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 201 && response.statusCode() != 200) {
            throw new RuntimeException("Failed to create ingredient: " + response.body());
        }

        return objectMapper.readValue(response.body(), IngredientDTO.class);
    }

    /**
     * Adds a new ingredient to a recipe.
     *
     * @param recipeId recipe ID
     * @param recipeIngredientDTO ingredient to add
     * @return the added RecipeIngredientDTO
     * @throws Exception if the server request fails
     */
    public RecipeIngredientDTO addIngredientToRecipe(
            long recipeId, RecipeIngredientDTO recipeIngredientDTO) throws Exception {
        String url = config.serverUrl + "/recipes/" + recipeId + "/ingredients";

        String jsonBody = objectMapper.writeValueAsString(recipeIngredientDTO);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        return objectMapper.readValue(response.body(), RecipeIngredientDTO.class);
    }

    /**
     * Retrieves usage information for an ingredient.
     *
     * @param ingredientId ingredient ID
     * @return IngredientUsageDTO containing usage count and recipe names
     * @throws Exception if the server request fails
     */
    public IngredientUsageDTO getIngredientUsage(long ingredientId) throws Exception {
        String url = config.serverUrl + "/ingredients/" + ingredientId + "/usage";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        return objectMapper.readValue(response.body(), IngredientUsageDTO.class);
    }

    /**
     * Deletes an ingredient by its ID.
     *
     * @param ingredientId ingredient ID to delete
     * @throws Exception if the server request fails
     */
    public void deleteIngredient(long ingredientId) throws Exception {
        String url = config.serverUrl + "/ingredients/" + ingredientId;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .DELETE()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 204 && response.statusCode() != 200) {
            throw new RuntimeException("Failed to delete ingredient: " + response.body());
        }
    }

    /**
     * Retrieves a single ingredient by its ID.
     *
     * @param id ingredient ID
     * @return the IngredientDTO for the specified ID
     * @throws Exception if the server request fails
     */
    public IngredientDTO getIngredient(long id) throws Exception {
        String url = config.serverUrl + "/ingredients/" + id;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());

        return objectMapper.readValue(
                response.body(),
                IngredientDTO.class
        );
    }

    /**
     * Updates an existing ingredient on the server.
     *
     * @param ingredientDTO the ingredient to update (must have valid ID)
     * @return the updated IngredientDTO
     * @throws Exception if the server request fails
     */
    public IngredientDTO updateIngredient(IngredientDTO ingredientDTO) throws Exception {
        String url = config.serverUrl + "/ingredients/" + ingredientDTO.getId();
        String jsonBody = objectMapper.writeValueAsString(ingredientDTO);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("Failed to update ingredient: " + response.body());
        }

        return objectMapper.readValue(response.body(), IngredientDTO.class);
    }

}
