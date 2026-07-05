package server.service;

import commons.Ingredient;
import commons.Recipe;
import commons.RecipeIngredient;
import commons.dto.IngredientDTO;
import commons.dto.RecipeIngredientDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import server.database.IngredientRepository;
import server.database.RecipeIngredientRepository;
import server.database.RecipeRepository;

import java.util.List;

@Service
public class RecipeIngredientService {

    @Autowired
    private RecipeIngredientRepository recipeIngredientRepository;

    @Autowired
    private RecipeRepository recipeRepository;

    @Autowired
    private IngredientRepository ingredientRepository;

    /**
     * Return full list of RecipeIngredients as DTO objects
     * @return full list of RecipeIngredients as DTO objects
     */
    public List<RecipeIngredientDTO> getAll() {
        //get list of recipe ingredients from repository
        List<RecipeIngredient> recipes = recipeIngredientRepository.findAll();
        return recipes.stream()
                .map(recipeIngredient -> convertRecipeIngredient(recipeIngredient))
                .toList();
    }

    /**
     * Convert a normal recipe ingredient object to a DTO object
     * @param recipeIngredient object to be converted
     * @return converted object
     */
    private RecipeIngredientDTO convertRecipeIngredient(RecipeIngredient recipeIngredient) {
        RecipeIngredientDTO recipeIngredientDTO = new RecipeIngredientDTO();
        recipeIngredientDTO.setId(recipeIngredient.id);
        recipeIngredientDTO.setIngredient(convertIngredientToDTO(recipeIngredient.ingredient));
        recipeIngredientDTO.setAmount(recipeIngredient.amount);
        recipeIngredientDTO.setUnit(recipeIngredient.unit);
        return recipeIngredientDTO;
    }

    /**
     * Convert a normal ingredient into a DTO ingredient
     * @param ingredient ingredient to be converted to DTO
     * @return DTO ingredient
     */
    private IngredientDTO convertIngredientToDTO(Ingredient ingredient) {
        IngredientDTO ingredientDTO = new IngredientDTO();
        ingredientDTO.setId(ingredient.id);
        ingredientDTO.setName(ingredient.name);
        ingredientDTO.setProtein(ingredient.protein);
        ingredientDTO.setFat(ingredient.fat);
        ingredientDTO.setCarbs(ingredient.carbs);
        return ingredientDTO;
    }

    /**
     * Return specific RecipeIngredient based on ID
     * @return specific RecipeIngredient based on ID
     */
    public RecipeIngredientDTO getById(long id) {
        List<RecipeIngredient> recipes = recipeIngredientRepository.findAll();
        List<RecipeIngredientDTO> recipeIngredientDTOs = recipes.stream()
                .map(recipeIngredient -> convertRecipeIngredient(recipeIngredient))
                .toList();
        for (RecipeIngredientDTO r : recipeIngredientDTOs) {
            if (r.getId() == id) {
                return r;
            }
        }
        /*
        For now, if RecipeIngredient is not found, an exception is thrown.
        This WILL (probably) have to change to a different output
        as the UI has to display that it has not been found.
         */
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "RecipeIngredient not found");
    }

    /**
     * Edits the recipe ingredient
     * @param recipeId id of the recipe
     * @param recipeIngredientId id of the recipe ingredient to be changed
     * @param recipeIngredientDTO the dto of the recipe ingredient
     * @return the changed recipe ingredient dto
     */
    public RecipeIngredientDTO editRecipeIngredient(
            long recipeId, long recipeIngredientId, RecipeIngredientDTO recipeIngredientDTO) {
        RecipeIngredient recipeIngredient = recipeIngredientRepository.findById(recipeIngredientId)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND,
                                "RecipeIngredient not found"));

        if (recipeIngredient.recipe.id != recipeId) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Ingredient does not belong to recipe");
        }

        recipeIngredient.amount = recipeIngredientDTO.getAmount();
        recipeIngredient.unit = recipeIngredientDTO.getUnit();

        recipeIngredientRepository.save(recipeIngredient);
        return convertRecipeIngredient(recipeIngredient);
    }

    /**
     *Deletes an ingredient from a recipe
     * @param recipeId the id of the recipe
     * @param recipeIngredientId id of the recipe ingredient
     */
    public void deleteRecipeIngredient(long recipeId, long recipeIngredientId) {
        RecipeIngredient recipeIngredient = recipeIngredientRepository.findById(recipeIngredientId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "RecipeIngredient not found"));

        /*This checks if the ingredient actually belongs to that recipe
         */
        if (recipeIngredient.recipe == null || recipeIngredient.recipe.id != recipeId) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Ingredient does not belong to this recipe");
        }

        recipeIngredientRepository.delete(recipeIngredient);
    }

    /**
     * adds an ingredient to a recipe
     * @param recipeId id of the recipe
     * @param recipeIngredientDTO the ingredient to be added
     * @return the newly added recipe ingredient
     */
    public RecipeIngredientDTO addIngredientToRecipe(
            long recipeId, RecipeIngredientDTO recipeIngredientDTO
    ) {
        Recipe recipe = recipeRepository.findById(recipeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Recipe not found"
                ));

        if (recipeIngredientDTO.getIngredient() == null){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "An ingredient is required");
        }

        long ingredientId = recipeIngredientDTO.getIngredient().getId();

        Ingredient ingredient = ingredientRepository.findById(ingredientId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Ingredient not found"
                ));

        RecipeIngredient recipeIngredient = new RecipeIngredient();
        recipeIngredient.recipe = recipe;
        recipeIngredient.ingredient = ingredient;
        recipeIngredient.amount = recipeIngredientDTO.getAmount();
        recipeIngredient.unit = recipeIngredientDTO.getUnit();

        recipeIngredientRepository.save(recipeIngredient);
        return convertRecipeIngredient(recipeIngredient);
    }

}
