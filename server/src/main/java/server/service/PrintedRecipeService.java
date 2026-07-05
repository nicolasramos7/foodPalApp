package server.service;

import commons.dto.RecipeDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class PrintedRecipeService {
    @Autowired
    private RecipeService recipeService;

    private final Path printDirectory = Paths.get("printedRecipes");

    /**
     * Fetches DTO recipe by id. Uses format() method to return a String version of recipe.
     * If directory doesn't, Runtime exception is thrown.
     * The Path is then created resolving based on the printDirectory.
     * Formatted String is written into file.
     * The newly created Path is then returned (used in recipe controller)
     * @param id id of recipe that will be translated to file
     * @return filePath of file containing printable version
     * @throws IOException Files class needs a IOException when writing to a file.
     */
    public Path generatePrintable(long id) throws IOException {
        RecipeDTO recipe = recipeService.getById(id);
        String formattedRecipeString = format(recipe);
        if (!Files.exists(printDirectory)) {
            Files.createDirectories(printDirectory);
        }
        Path filePath = printDirectory.resolve("recipe_" + id + ".txt");
        Files.writeString(filePath, formattedRecipeString);
        return filePath;
    }

    //need to format: name, ingredients, steps
    /**
     *Formats DTO Recipe into a String using String builder
     * @param recipe recipe DTO that will be formatted
     * @return String version of recipe
     */
    private String format(RecipeDTO recipe) {
        StringBuilder output = new StringBuilder();
        output.append("====" + recipe.getName() + "====");
        output.append("\n\n***Ingredients***");
        for (int i = 0; i < recipe.getIngredients().size(); i++) {
            //note: A toString() method was created in RecipeIngredientDTO
            //also note that i+1 makes sure the ingredient list isn't 0 indexed
            output.append("\n" + (i+1) + ". " + recipe.getIngredients().get(i).toString());
        }
        output.append("\n\n***Steps***");
        for (int i = 0; i < recipe.getSteps().size(); i++) {
            //note: A toString() method was created in RecipeIngredientDTO
            //also note that i+1 makes sure the recipe list isn't 0 indexed
            output.append("\n" + (i+1) + ". " + recipe.getSteps().get(i));
        }
        return output.toString();
    }
}
