package server.database;

import commons.Ingredient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface IngredientRepository extends JpaRepository<Ingredient, Long> {

    /**
     * Count how many recipes use this ingredient
     * @param ingredientId the ingredient ID
     * @return number of recipes
     */
    @Query("SELECT COUNT(DISTINCT ri.recipe.id) FROM RecipeIngredient ri WHERE ri.ingredient.id = :ingredientId")
    long countRecipesUsingIngredient(@Param("ingredientId") long ingredientId);
}