package server.service;

import commons.Ingredient;
import commons.dto.IngredientDTO;
import commons.dto.IngredientUsageDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import server.database.IngredientRepository;
import server.database.RecipeIngredientRepository;

import java.util.List;

@Service
public class IngredientService {

    @Autowired
    private IngredientRepository ingredientRepository;

    @Autowired
    private RecipeIngredientRepository recipeIngredientRepository;

    /**
     * Convert full list of ingredients to a list of DTO ingredients
     * @return list of DTO ingredients
     */
    public List<IngredientDTO> getAll() {
        //get list of ingredients from repository
        List<Ingredient> ingredients = ingredientRepository.findAll();
        return ingredients.stream()
                .map(ingredient -> convertIngredient(ingredient))
                .toList();
    }

    /**
     * Convert a Ingredient object into a DTO object
     * @param ingredient original ingredient
     * @return object converted to DTO
     */
    private IngredientDTO convertIngredient(Ingredient ingredient) {
        IngredientDTO ingredientDTO = new IngredientDTO();
        ingredientDTO.setId(ingredient.id);
        ingredientDTO.setName(ingredient.name);
        ingredientDTO.setProtein(ingredient.protein);
        ingredientDTO.setFat(ingredient.fat);
        ingredientDTO.setCarbs(ingredient.carbs);
        return ingredientDTO;
    }

    /**
     * Creates a new ingredient based on the given DTO.
     *
     * @param dto the ingredient data transfer object containing name and nutritional values
     * @return the created ingredient with its generated id
     */
    public IngredientDTO create(IngredientDTO dto) {
        if (dto == null || dto.getName() == null || dto.getName().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ingredient name is required");
        }

        Ingredient ingredient = new Ingredient(
                dto.getName().trim(),
                nonNegative(dto.getProtein()),
                nonNegative(dto.getFat()),
                nonNegative(dto.getCarbs())
        );

        ingredientRepository.save(ingredient);
        return convertIngredient(ingredient);
    }
    /**
     * Ensures a non-negative finite value.
     *
     * @param v the value to check
     * @return the value if valid, otherwise 0.0
     */
    private double nonNegative(double v) {
        return (Double.isFinite(v) && v >= 0) ? v : 0.0;
    }

    /**
     * Fetch a specific Ingredient (as a DTO object)
     * @param id id to search ingredient by
     * @return Ingredient (as a DTO object)
     */
    public IngredientDTO getIngredientById(long id) {
        List<Ingredient> ingredients = ingredientRepository.findAll();
        List<IngredientDTO> ingredientsDTO = ingredients.stream()
                .map(ingredient -> convertIngredient(ingredient))
                .toList();

        for (IngredientDTO i : ingredientsDTO) {
            if (i.getId() == id) {
                return i;
            }
        }

        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Ingredient not found");
    }
    /**
     * Updates an existing ingredient with new values.
     *
     * @param id  the id of the ingredient to update
     * @param dto the updated ingredient data
     * @return the updated ingredient as a DTO
     */
    public IngredientDTO update(long id, IngredientDTO dto) {
        Ingredient ingredient = ingredientRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ingredient not found"));

        ingredient.name = dto.getName();
        ingredient.protein = dto.getProtein();
        ingredient.fat = dto.getFat();
        ingredient.carbs = dto.getCarbs();

        ingredientRepository.save(ingredient);
        return convertIngredient(ingredient);
    }

    /**
     * Get usage information for an ingredient
     * @param id ingredient ID
     * @return DTO with count and recipe names
     */
    public IngredientUsageDTO getIngredientUsage(long id) {
        // Check if ingredient exists
        Ingredient ingredient = ingredientRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ingredient not found"));

        // Count recipes using this ingredient
        long count = ingredientRepository.countRecipesUsingIngredient(id);

        // Get recipe names
        List<String> recipeNames = recipeIngredientRepository.findByIngredientId(id).stream()
                .map(ri -> ri.recipe.name)
                .distinct()
                .sorted()
                .toList();

        IngredientUsageDTO dto = new IngredientUsageDTO();
        dto.setIngredientId(id);
        dto.setIngredientName(ingredient.name);
        dto.setRecipeCount(count);
        dto.setRecipeNames(recipeNames);

        return dto;
    }

    /**
     * Delete an ingredient and all its recipe references
     * @param id ingredient ID to delete
     */
    public void deleteIngredient(long id) {
        // Check if ingredient exists
        Ingredient ingredient = ingredientRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ingredient not found"));

        // Delete all RecipeIngredient entries first (cascade)
        recipeIngredientRepository.deleteByIngredientId(id);

        // Now delete the ingredient itself
        ingredientRepository.deleteById(id);
    }
}