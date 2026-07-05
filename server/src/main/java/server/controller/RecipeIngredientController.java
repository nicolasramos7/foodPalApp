package server.controller;

import commons.dto.RecipeIngredientDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import server.service.RecipeIngredientService;

import java.util.List;

//this class does the same as the recipe service class but handles HTTP things like URLs and JSON
@RestController
@RequestMapping("/recipeIngredients")
public class RecipeIngredientController {
    @Autowired
    private RecipeIngredientService recipeIngredientService;

    @GetMapping
    public List<RecipeIngredientDTO> getAllRecipeIngredients() {
        return recipeIngredientService.getAll();
    }

    /**
     * Get RecipeIngredient based on ID
     * @param id id to be checked
     * @return the Recipe Ingredient matching ID
     */
    @GetMapping("/{id}")
    public RecipeIngredientDTO getRecipeIngredient(@PathVariable long id) {
        return recipeIngredientService.getById(id);
    }
}
