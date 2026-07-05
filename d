[1mdiff --git a/server/src/main/java/server/controller/RecipeController.java b/server/src/main/java/server/controller/RecipeController.java[m
[1mindex a331071..4a99f20 100644[m
[1m--- a/server/src/main/java/server/controller/RecipeController.java[m
[1m+++ b/server/src/main/java/server/controller/RecipeController.java[m
[36m@@ -108,6 +108,11 @@[m [mpublic class RecipeController {[m
                 recipeIngredientDTO);[m
     }[m
 [m
[32m+[m[32m   @GetMapping("/search")[m
[32m+[m[32m   public List<RecipeDTO> search(@RequestParam("q") String q) {[m
[32m+[m[32m        return recipeService.search(q);[m
[32m+[m[32m   }[m
[32m+[m
     /**[m
      * get list of recipes base on name[m
      * @param query recipe name[m
[1mdiff --git a/server/src/main/java/server/database/RecipeRepository.java b/server/src/main/java/server/database/RecipeRepository.java[m
[1mindex 49229c9..c4ce7fd 100644[m
[1m--- a/server/src/main/java/server/database/RecipeRepository.java[m
[1m+++ b/server/src/main/java/server/database/RecipeRepository.java[m
[36m@@ -3,10 +3,24 @@[m [mpackage server.database;[m
 import commons.Recipe;[m
 import org.springframework.data.jpa.repository.JpaRepository;[m
 import org.springframework.stereotype.Repository;[m
[32m+[m[32mimport org.springframework.data.jpa.repository.Query;[m
[32m+[m[32mimport org.springframework.data.repository.query.Param;[m
 [m
 import java.util.List;[m
 [m
 @Repository[m
 public interface RecipeRepository extends JpaRepository<Recipe,Long>{[m
[32m+[m
[32m+[m[32m    @Query("""[m
[32m+[m[32m        select distinct r[m
[32m+[m[32m        from Recipe r[m
[32m+[m[32m        left join r.ingredients ri[m
[32m+[m[32m        left join ri.ingredient i[m
[32m+[m[32m        left join r.steps s[m
[32m+[m[32m        where lower(r.name) like lower(concat('%', :token, '%'))[m
[32m+[m[32m           or lower(i.name) like lower(concat('%', :token, '%'))[m
[32m+[m[32m           or lower(s) like lower(concat('%', :token, '%'))[m
[32m+[m[32m    """)[m
[32m+[m[32m    List<Recipe> searchToken(@Param("token") String token);[m
     List<Recipe> findByNameContainingIgnoreCase(String name);[m
 }[m
[1mdiff --git a/server/src/main/java/server/service/RecipeService.java b/server/src/main/java/server/service/RecipeService.java[m
[1mindex eb605ae..ac8518f 100644[m
[1m--- a/server/src/main/java/server/service/RecipeService.java[m
[1m+++ b/server/src/main/java/server/service/RecipeService.java[m
[36m@@ -13,6 +13,10 @@[m [mimport org.springframework.web.server.ResponseStatusException;[m
 import server.database.RecipeRepository;[m
 import server.database.IngredientRepository;[m
 [m
[32m+[m[32mimport java.util.Arrays;[m
[32m+[m[32mimport java.util.HashSet;[m
[32m+[m[32mimport java.util.Set;[m
[32m+[m[32mimport java.util.stream.Collectors;[m
 import java.util.ArrayList;[m
 import java.util.List;[m
 [m
[36m@@ -132,6 +136,55 @@[m [mpublic class RecipeService {[m
     }[m
 [m
 [m
[32m+[m[32m    /**[m
[32m+[m[32m     * Searches recipes using a simple full-text query.[m
[32m+[m[32m     * <p>[m
[32m+[m[32m     * The query is split into whitespace-separated tokens and treated as an AND query:[m
[32m+[m[32m     * a recipe must match every token to be included in the result.[m
[32m+[m[32m     *[m
[32m+[m[32m     * @param query the user search input; if null or blank, all recipes are returned[m
[32m+[m[32m     * @return list of matching recipes as DTOs (possibly empty)[m
[32m+[m[32m     */[m
[32m+[m[32m    public List<RecipeDTO> search(String query) {[m
[32m+[m[32m        if (query == null || query.isBlank()) {[m
[32m+[m[32m            return getAll();[m
[32m+[m[32m        }[m
[32m+[m
[32m+[m[32m        List<String> tokens = Arrays.stream(query.trim().split("\\s+"))[m
[32m+[m[32m                .filter(t -> !t.isBlank())[m
[32m+[m[32m                .toList();[m
[32m+[m
[32m+[m[32m        List<Recipe> current = null;[m
[32m+[m
[32m+[m[32m        for (String token : tokens) {[m
[32m+[m[32m            List<Recipe> matches = recipeRepository.searchToken(token);[m
[32m+[m
[32m+[m[32m            if(current == null) {[m
[32m+[m[32m                current = matches;[m
[32m+[m[32m            }[m
[32m+[m[32m            else {[m
[32m+[m[32m                Set<Long> matchIds = matches.stream()[m
[32m+[m[32m                        .map(r -> r.id)[m
[32m+[m[32m                        .collect(Collectors.toCollection(HashSet::new));[m
[32m+[m
[32m+[m[32m                current = current.stream()[m
[32m+[m[32m                        .filter(r -> matchIds.contains(r.id))[m
[32m+[m[32m                        .toList();[m
[32m+[m[32m            }[m
[32m+[m
[32m+[m[32m            if(current.isEmpty()) break;[m
[32m+[m[32m        }[m
[32m+[m
[32m+[m[32m        if(current == null) {[m
[32m+[m[32m            return List.of();[m
[32m+[m[32m        }[m
[32m+[m
[32m+[m[32m        return current.stream()[m
[32m+[m[32m                .map(this::convertRecipe)[m
[32m+[m[32m                .toList();[m
[32m+[m[32m    }[m
[32m+[m
[32m+[m
     /**[m
      * Adds a new recipe (simplified version)[m
      */[m
