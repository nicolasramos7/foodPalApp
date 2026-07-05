package server.controller;

import commons.dto.IngredientDTO;
import commons.dto.IngredientUsageDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import server.service.IngredientService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.List;

@RestController
@RequestMapping("/ingredients")
public class IngredientController {
    @Autowired
    private IngredientService ingredientService;
    /**
     * Retrieves all ingredients.
     *
     * @return a list of all ingredients
     */
    @GetMapping
    public List<IngredientDTO> getAllIngredients() {
        return ingredientService.getAll();
    }
    /**
     * Creates a new ingredient.
     *
     * @param dto the ingredient data
     * @return the created ingredient
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public IngredientDTO createIngredient(@RequestBody IngredientDTO dto) {
        return ingredientService.create(dto);
    }

    /**
     * Get ingredient based on name
     * @param id id to be checked
     * @return the IngredientDTO matching name
     */
    @GetMapping("/{id}")
    public IngredientDTO getIngredient(@PathVariable long id) {
        return ingredientService.getIngredientById(id);
    }
    /**
     * Updates an existing ingredient.
     *
     * @param id  the id of the ingredient to update
     * @param dto the updated ingredient data
     * @return the updated ingredient
     */
    @PutMapping("/{id}")
    public IngredientDTO updateIngredient(@PathVariable long id, @RequestBody IngredientDTO dto) {
        return ingredientService.update(id, dto);
    }

    /**
     * Get usage statistics for an ingredient
     * @param id ingredient ID
     * @return usage information (count and recipe names)
     */
    @GetMapping("/{id}/usage")
    public IngredientUsageDTO getIngredientUsage(@PathVariable long id) {
        return ingredientService.getIngredientUsage(id);
    }

    /**
     * Delete an ingredient and remove it from all recipes
     * @param id ingredient ID to delete
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteIngredient(@PathVariable long id) {
        ingredientService.deleteIngredient(id);
    }
}