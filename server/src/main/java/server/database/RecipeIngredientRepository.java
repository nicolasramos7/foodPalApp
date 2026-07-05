package server.database;

import commons.RecipeIngredient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface RecipeIngredientRepository extends JpaRepository<RecipeIngredient, Long> {

    /**
     * Find all recipe ingredients for a specific ingredient
     * @param ingredientId the ingredient ID
     * @return list of RecipeIngredient entries
     */
    List<RecipeIngredient> findByIngredientId(long ingredientId);

    /**
     * Delete all recipe ingredients for a specific ingredient
     * @param ingredientId the ingredient ID
     */
    @Modifying
    @Transactional
    @Query("DELETE FROM RecipeIngredient ri WHERE ri.ingredient.id = :ingredientId")
    void deleteByIngredientId(@Param("ingredientId") long ingredientId);
}