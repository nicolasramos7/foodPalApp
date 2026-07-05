package server.service;

import commons.Recipe;
import commons.RecipeIngredient;
import commons.Ingredient;
import commons.dto.IngredientDTO;
import commons.dto.RecipeDTO;
import commons.dto.RecipeIngredientDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import server.database.RecipeRepository;
import server.database.IngredientRepository;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.ArrayList;
import java.util.List;

@Service
public class RecipeService {

    @Autowired
    private RecipeRepository recipeRepository;

    @Autowired
    private IngredientRepository ingredientRepository;
    /**
     * Retrieves all recipes.
     *
     * @return a list of all recipes
     */
    public List<RecipeDTO> getAll() {
        List<Recipe> recipes = recipeRepository.findAll();
        return recipes.stream()
                .map(recipe -> convertRecipe(recipe))
                .toList();
    }
    /**
     * Converts a Recipe entity to a RecipeDTO.
     *
     * @param recipe the recipe entity
     * @return the converted RecipeDTO
     */
    private RecipeDTO convertRecipe(Recipe recipe) {
        RecipeDTO recipeDTO = new RecipeDTO();
        recipeDTO.setId(recipe.id);
        recipeDTO.setName(recipe.name);
        recipeDTO.setSteps(recipe.steps);
        recipeDTO.setNumberOfServings(recipe.numberOfServings);

        List<RecipeIngredientDTO> recipeIngredientDTOList = new ArrayList<>();
        for (RecipeIngredient r:recipe.ingredients) {
            RecipeIngredientDTO toAdd = convertRecipeIngredient(r);
            recipeIngredientDTOList.add(toAdd);
        }
        recipeDTO.setIngredients(recipeIngredientDTOList);
        recipeDTO.setSteps(recipe.steps);
        return recipeDTO;
    }
    /**
     * Converts a RecipeIngredient entity to a RecipeIngredientDTO.
     *
     * @param ingredient the recipe ingredient entity
     * @return the converted RecipeIngredientDTO
     */
    private RecipeIngredientDTO convertRecipeIngredient(RecipeIngredient ingredient) {
        RecipeIngredientDTO recipeIngredientDTO = new RecipeIngredientDTO();
        recipeIngredientDTO.setId(ingredient.id);

        IngredientDTO ingredientDTO = new IngredientDTO();
        ingredientDTO.setName(ingredient.ingredient.name);
        ingredientDTO.setProtein(ingredient.ingredient.protein);
        ingredientDTO.setFat(ingredient.ingredient.fat);
        ingredientDTO.setCarbs(ingredient.ingredient.carbs);
        recipeIngredientDTO.setIngredient(ingredientDTO);

        recipeIngredientDTO.setAmount(ingredient.amount);
        recipeIngredientDTO.setUnit(ingredient.unit);
        return recipeIngredientDTO;
    }
    /**
     * Retrieves a recipe by its id.
     *
     * @param id the id of the recipe
     * @return the matching recipe
     */
    public RecipeDTO getById(Long id) {
        List<Recipe> recipes = recipeRepository.findAll();
        List<RecipeDTO> recipeDTOList = recipes.stream()
                .map(recipe -> convertRecipe(recipe))
                .toList();
        for (RecipeDTO r : recipeDTOList) {
            if (r.getId() == id) {
                return r;
            }
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipe not found");
    }

    /**
     * Create a new recipe from a DTO (used for cloning with full ingredients)
     */
    @Transactional
    public RecipeDTO create(RecipeDTO recipeDTO) {
        Recipe recipe = new Recipe(recipeDTO.getName());

        List<RecipeIngredient> recipeIngredients = new ArrayList<>();
        for (RecipeIngredientDTO dto : recipeDTO.getIngredients()) {
            Ingredient ingredient = findOrCreateIngredient(dto.getIngredient());

            RecipeIngredient recipeIngredient = new RecipeIngredient(
                    ingredient,
                    recipe,
                    dto.getAmount(),
                    dto.getUnit()
            );
            recipeIngredients.add(recipeIngredient);
        }
        recipe.ingredients = recipeIngredients;
        recipe.steps = new ArrayList<>(recipeDTO.getSteps());

        recipe.numberOfServings = recipeDTO.getNumberOfServings();

        Recipe savedRecipe = recipeRepository.save(recipe);
        return convertRecipe(savedRecipe);
    }
    /**
     * Finds an existing ingredient by name or creates a new one.
     *
     * @param ingredientDTO the ingredient data
     * @return the found or created ingredient
     */
    private Ingredient findOrCreateIngredient(IngredientDTO ingredientDTO) {
        List<Ingredient> existingIngredients = ingredientRepository.findAll();
        for (Ingredient ing : existingIngredients) {
            if (ing.name.equalsIgnoreCase(ingredientDTO.getName())) {
                ing.protein = ingredientDTO.getProtein();
                ing.fat = ingredientDTO.getFat();
                ing.carbs = ingredientDTO.getCarbs();
                return ingredientRepository.save(ing);
            }
        }

        Ingredient newIngredient = new Ingredient(
                ingredientDTO.getName(),
                ingredientDTO.getProtein(),
                ingredientDTO.getFat(),
                ingredientDTO.getCarbs()
        );
        return ingredientRepository.save(newIngredient);
    }

    /**
     * return list of recipes base on the name given by user
     * @param query recipe name
     * @return list of recipe
     */
    public List<RecipeDTO> searchByName(String query) {
        return recipeRepository.findByNameContainingIgnoreCase(query)
                .stream()
                .map(recipe -> convertRecipe(recipe))
                .toList();
    }


    /**
     * Searches recipes using a simple full-text query.
     * <p>
     * The query is split into whitespace-separated tokens and treated as an AND query:
     * a recipe must match every token to be included in the result.
     *
     * @param query the user search input; if null or blank, all recipes are returned
     * @return list of matching recipes as DTOs (possibly empty)
     */
    public List<RecipeDTO> search(String query) {
        if (query == null || query.isBlank()) {
            return getAll();
        }

        List<String> tokens = Arrays.stream(query.trim().split("\\s+"))
                .filter(t -> !t.isBlank())
                .toList();

        List<Recipe> current = null;

        for (String token : tokens) {
            List<Recipe> matches = recipeRepository.searchToken(token);

            if(current == null) {
                current = matches;
            }
            else {
                Set<Long> matchIds = matches.stream()
                        .map(r -> r.id)
                        .collect(Collectors.toCollection(HashSet::new));

                current = current.stream()
                        .filter(r -> matchIds.contains(r.id))
                        .toList();
            }

            if(current.isEmpty()) break;
        }

        if(current == null) {
            return List.of();
        }

        return current.stream()
                .map(this::convertRecipe)
                .toList();
    }


    /**
     * Adds a new recipe (simplified version)
     */
    public RecipeDTO addRecipe(RecipeDTO recipeDTO) {
        if(recipeDTO == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "RecipeDTO can not be null");
        }
        if(recipeDTO.getName() == null || recipeDTO.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "RecipeDTO name can not be null");
        }
        Recipe recipe = new Recipe();
        recipe.name = recipeDTO.getName();
        recipe.steps = recipeDTO.getSteps();
        recipe.ingredients = new ArrayList<>();
        recipe.numberOfServings = recipeDTO.getNumberOfServings();

        Recipe saved = recipeRepository.save(recipe);
        return convertRecipe(saved);
    }
    /**
     * Updates an existing recipe.
     *
     * @param id the id of the recipe
     * @param dto the updated recipe data
     * @return the updated recipe
     */
    @Transactional
    public RecipeDTO updateRecipe(long id, RecipeDTO dto) {
        Recipe existing = recipeRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipe not found"));

        if (dto.getName() == null || dto.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Recipe name cannot be empty");
        }
        existing.name = dto.getName();
        existing.steps = dto.getSteps();

        existing.numberOfServings = dto.getNumberOfServings();

        existing.ingredients.clear();
        for (RecipeIngredientDTO ingredientDTO : dto.getIngredients()){
            Ingredient ingredient = findOrCreateIngredient(ingredientDTO.getIngredient());

            RecipeIngredient recipeIngredient = new RecipeIngredient(
                    ingredient,
                    existing,
                    ingredientDTO.getAmount(),
                    ingredientDTO.getUnit()
            );
            existing.ingredients.add(recipeIngredient);
        }

        Recipe saved = recipeRepository.save(existing);
        return convertRecipe(saved);
    }
    /**
     * Deletes a recipe by its id.
     *
     * @param id the id of the recipe to delete
     */
    public void deleteRecipe(long id) {
        if (!recipeRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Recipe not found");
        }
        recipeRepository.deleteById(id);
    }
    /**
     * Adds a step to a recipe.
     *
     * @param recipeId the id of the recipe
     * @param step the step to add
     * @return the updated recipe
     */
    public RecipeDTO addStep(long recipeId, String step) {
        Recipe recipe = recipeRepository.findById(recipeId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Recipe not found"));

        if (step == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Step cannot be null");
        }

        step = step.trim();

        // 🔧 FIX: remove accidental surrounding quotes
        if (step.startsWith("\"") && step.endsWith("\"") && step.length() > 1) {
            step = step.substring(1, step.length() - 1);
        }

        if (step.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Step cannot be empty");
        }

        if (recipe.steps == null) {
            recipe.steps = new ArrayList<>();
        }

        recipe.steps.add(step);
        Recipe saved = recipeRepository.save(recipe);
        return convertRecipe(saved);
    }
    /**
     * Deletes a step from a recipe.
     *
     * @param recipeId the id of the recipe
     * @param index the index of the step to delete
     * @return the updated recipe
     */
    public RecipeDTO deleteStep(long recipeId, int index) {
        Recipe recipe = recipeRepository.findById(recipeId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Recipe not found"));

        if (recipe.steps == null || index < 0 || index >= recipe.steps.size()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid step index");
        }

        recipe.steps.remove(index);
        Recipe saved = recipeRepository.save(recipe);
        return convertRecipe(saved);
    }
    /**
     * Updates a step in a recipe.
     *
     * @param recipeId the id of the recipe
     * @param index the index of the step
     * @param step the new step content
     * @return the updated recipe
     */
    public RecipeDTO updateStep(long recipeId, int index, String step) {
        Recipe recipe = recipeRepository.findById(recipeId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Recipe not found"));

        if (recipe.steps == null || index < 0 || index >= recipe.steps.size()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid step index");
        }

        if (step == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Step cannot be null");
        }

        step = step.trim();

        // 🔧 Same quote-safety fix as addStep
        if (step.startsWith("\"") && step.endsWith("\"") && step.length() > 1) {
            step = step.substring(1, step.length() - 1);
        }

        if (step.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Step cannot be empty");
        }

        recipe.steps.set(index, step);
        Recipe saved = recipeRepository.save(recipe);
        return convertRecipe(saved);
    }

}