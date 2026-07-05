package commons.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;

public class IngredientDTO {
    private long id;
    private String name;
    private double protein;
    private double fat;
    private double carbs;

    /**
     * Empty constructor required for frameworks like Jackson (JSON serializer)
     */
    public IngredientDTO() {

    }

    /**
     * Constructor to manually create DTO
     * @param name Name of ingredient
     * @param protein Protein value of ingredient
     * @param fat Fat value of ingredient
     * @param carbs Carbs value for ingredient
     */
    public IngredientDTO(long id, String name, double protein, double fat, double carbs) {
        this.id = id;
        this.name = name;
        this.protein = protein;
        this.fat = fat;
        this.carbs = carbs;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    //getters
    public String getName() {
        return name;
    }

    public double getProtein() {
        return protein;
    }

    public double getFat() {
        return fat;
    }

    public double getCarbs() {
        return carbs;
    }

    //setters
    public void setName(String name) {
        this.name = name;
    }

    public void setProtein(double protein) {
        this.protein = protein;
    }

    public void setFat(double fat) {
        this.fat = fat;
    }

    public void setCarbs(double carbs) {
        this.carbs = carbs;
    }

    /**
     * return number of calories
     * @return number of calories
     */
    @JsonIgnore
    public int getCalories() {
        return (int) (4 * protein + 4 * carbs + 9 * fat);
    }


    @Override
    public String toString() {
        return name + " (Protein: " + protein +
                "; Fat: " + fat + "; Carbs: " + carbs + ")";
    }
}
