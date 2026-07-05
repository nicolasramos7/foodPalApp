package commons.dto;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RecipeDTO {
    private long id;
    private String name;
    private List<RecipeIngredientDTO> ingredients;
    private List<String> steps;
    private int numberOfServings;

    /**
     * Empty constructor required for frameworks like Jackson (JSON serializer)
     */
    public RecipeDTO() {

    }

    /**
     * Constructor to manually create DTO
     * @param id Assign recipe ID
     * @param name Assign name
     * @param ingredients Assign ingredient list
     * @param steps Assign step list
     * @param numberOfServings Assign numberOfServings
     */
    public RecipeDTO(long id, String name, List<RecipeIngredientDTO>
            ingredients, List<String> steps, int numberOfServings) {
        this.id = id;
        this.name = name;
        this.ingredients = ingredients;
        this.steps = steps;
        this.numberOfServings = numberOfServings;
    }

    //getters
    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<RecipeIngredientDTO> getIngredients() {
        return ingredients;
    }

    public List<String> getSteps() {
        return steps;
    }

    //setters
    public void setId(long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setIngredients(List<RecipeIngredientDTO> ingredients) {this.ingredients = ingredients; }

    public void setSteps(List<String> steps) {
        this.steps = steps;
    }

    public int getNumberOfServings() {
        return numberOfServings;
    }

    public void setNumberOfServings(int numberOfServings) {
        this.numberOfServings = numberOfServings;
    }

    // To string method to test if DevD code worked
    @Override
    public String toString() {
        return "RecipeDTO{id=" + id + ", name=" + name + "}";
    }
}
