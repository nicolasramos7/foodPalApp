package server.database;

import commons.Recipe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

@Repository
public interface RecipeRepository extends JpaRepository<Recipe,Long>{
    /**
     * Searches for recipes matching a token in name, ingredients, or steps.
     *
     * @param token the search token
     * @return a list of matching recipes
     */
    @Query("""
        select distinct r
        from Recipe r
        left join r.ingredients ri
        left join ri.ingredient i
        left join r.steps s
        where lower(r.name) like lower(concat('%', :token, '%'))
           or lower(i.name) like lower(concat('%', :token, '%'))
           or lower(s) like lower(concat('%', :token, '%'))
    """)
    List<Recipe> searchToken(@Param("token") String token);
    /**
     * Finds recipes whose name contains the given string, ignoring case.
     *
     * @param name the name fragment to search for
     * @return a list of matching recipes
     */
    List<Recipe> findByNameContainingIgnoreCase(String name);
}
