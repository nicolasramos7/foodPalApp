package server.controller;

import commons.dto.RecipeDTO;
import commons.dto.RecipeIngredientDTO;
import org.springframework.core.io.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import server.service.PrintedRecipeService;
import server.service.RecipeIngredientService;
import server.service.RecipeService;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

@RestController
@RequestMapping("/recipes")
public class RecipeController {
    @Autowired
    private final RecipeService recipeService;

    @Autowired
    private final RecipeIngredientService recipeIngredientService;

    @Autowired
    private final PrintedRecipeService printedRecipeService;
    /**
     * Creates a new RecipeController with required services.
     *
     * @param recipeService service for recipe operations
     * @param recipeIngredientService service for recipe ingredient operations
     * @param printedRecipeService service for printable recipes
     */
    @Autowired
    public RecipeController(RecipeService recipeService, RecipeIngredientService recipeIngredientService,
                            PrintedRecipeService printedRecipeService) {
        this.recipeService = recipeService;
        this.recipeIngredientService = recipeIngredientService;
        this.printedRecipeService = printedRecipeService;
    }
    /**
     * Retrieves all recipes.
     *
     * @return a list of all recipes
     */
    @GetMapping
    public List<RecipeDTO> getAllRecipes() {
        return recipeService.getAll();
    }
    /**
     * Retrieves a recipe by its id.
     *
     * @param id the id of the recipe
     * @return the requested recipe
     */
    @GetMapping("/{id}")
    public RecipeDTO getRecipe(@PathVariable long id) {
        return recipeService.getById(id);
    }
    /**
     * Generates and returns a printable version of a recipe.
     *
     * @param id the id of the recipe
     * @return the printable recipe file
     * @throws IOException if file generation fails
     */
    @GetMapping("/{id}/printed")
    public ResponseEntity<Resource> getPrintableRecipe(@PathVariable Long id) throws IOException {
        Path filePath = printedRecipeService.generatePrintable(id);
        Resource fileObject = new FileSystemResource(filePath);

        ResponseEntity<Resource> output = ResponseEntity
                .ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "filename=" + filePath.getFileName())
                .contentType(MediaType.TEXT_PLAIN)
                .body(fileObject);
        return output;
    }

    /**
     * Create a new recipe (used for cloning)
     */
    @PostMapping
    public RecipeDTO createRecipe(@RequestBody RecipeDTO recipeDTO) {
        return recipeService.create(recipeDTO);
    }

    /**
     * Update an existing recipe
     */
    @PutMapping("/{id}")
    public RecipeDTO updateRecipe(@PathVariable long id, @RequestBody RecipeDTO recipeDTO) {
        return recipeService.updateRecipe(id, recipeDTO);
    }

    /**
     * Delete a recipe by id
     */
    @DeleteMapping("/{id}")
    public void deleteRecipe(@PathVariable long id) {
        recipeService.deleteRecipe(id);
    }

    /**
     * Updates the amount and unit of a specific ingredient in a recipe.
     * @param recipeId the id of the recipe
     * @param recipeIngredientId the id of the recipe ingredient
     * @param recipeIngredientDTO the dto containing new amount and unit
     * @return the updated RecipeIngredientDTO
     */
    @PutMapping("/{recipeId}/ingredients/{recipeIngredientId}")
    public RecipeIngredientDTO editRecipeIngredient(
            @PathVariable long recipeId,
            @PathVariable long recipeIngredientId,
            @RequestBody RecipeIngredientDTO recipeIngredientDTO) {
        return recipeIngredientService.editRecipeIngredient(
                recipeId,
                recipeIngredientId,
                recipeIngredientDTO);
    }

    /**
     * Deletes an ingredient from a specific recipe
     * @param recipeId id of the recipe to be deleted from
     * @param recipeIngredientId id of the ingredient in that certain recipe
     */
    @DeleteMapping("/{recipeId}/ingredients/{recipeIngredientId}")
    public void deleteRecipeIngredient(
            @PathVariable long recipeId,
            @PathVariable long recipeIngredientId) {

        recipeIngredientService.deleteRecipeIngredient(recipeId, recipeIngredientId);
    }
    /**
     * Searches for recipes matching a query string.
     *
     * @param q the search query
     * @return a list of matching recipes
     */
   @GetMapping("/search")
   public List<RecipeDTO> search(@RequestParam("q") String q) {
        return recipeService.search(q);
   }

    /**
     * get list of recipes base on name
     * @param query recipe name
     * @return list of recipe
     */
    @GetMapping("/search/{query}")
    public List<RecipeDTO> getMatchedRecipe(@PathVariable String query){
        return recipeService.searchByName(query);
    }
    /**
     * Adds a step to a recipe.
     *
     * @param id the id of the recipe
     * @param step the step to add
     * @return the updated recipe
     */
    @PostMapping("/{id}/steps")
    public RecipeDTO addStep(
            @PathVariable long id,
            @RequestBody String step) {
        return recipeService.addStep(id, step);
    }
    /**
     * Deletes a step from a recipe.
     *
     * @param id the id of the recipe
     * @param index the index of the step to delete
     * @return the updated recipe
     */
    @DeleteMapping("/{id}/steps/{index}")
    public RecipeDTO deleteStep(
            @PathVariable long id,
            @PathVariable int index) {
        return recipeService.deleteStep(id, index);
    }
    /**
     * Updates a step in a recipe.
     *
     * @param id the id of the recipe
     * @param index the index of the step to update
     * @param step the new step content
     * @return the updated recipe
     */
    @PutMapping("/{id}/steps/{index}")
    public RecipeDTO updateStep(
            @PathVariable long id,
            @PathVariable int index,
            @RequestBody String step) {
        return recipeService.updateStep(id, index, step);
    }

    /**
     * POST used for adding a new ingredient
     * @param recipeId recipe id
     * @param recipeIngredientDTO recipe ingredient
     * @return the newly added ingredient
     */
    @PostMapping("/{recipeId}/ingredients")
    public RecipeIngredientDTO addIngredientToRecipe(
            @PathVariable long recipeId,
            @RequestBody RecipeIngredientDTO recipeIngredientDTO) {

        return recipeIngredientService.addIngredientToRecipe(recipeId, recipeIngredientDTO);
    }


}