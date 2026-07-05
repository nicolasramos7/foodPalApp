package commons.dto;

import commons.Unit;    //No UnitDTO is necessary as it is an enum class

public class RecipeIngredientDTO {
    private long id;
    private IngredientDTO ingredient;
    private RecipeDTO recipe;
    private double amount;
    private Unit unit;

    /**
     * Empty constructor required for frameworks like Jackson (JSON serializer)
     */
    public RecipeIngredientDTO() {
    }

    /**
     * Constructor to manually create DTO
     * @param id ID of RecipeIngredient
     * @param ingredient ingredient in question
     * @param recipe recipe in question
     * @param amount amount of ingredient in recipe
     * @param unit unit of ingredient in recipe
     */
    public RecipeIngredientDTO(long id, IngredientDTO ingredient, RecipeDTO recipe,
                               double amount, Unit unit) {
        this.id = id;
        this.ingredient = ingredient;
        this.amount = amount;
        this.unit = unit;
    }

    //getters
    public long getId() {
        return id;
    }

    public IngredientDTO getIngredient() {
        return ingredient;
    }

    public RecipeDTO getRecipe() {
        return recipe;
    }

    public double getAmount() {
        return amount;
    }

    public Unit getUnit() {
        return unit;
    }

    //setters
    public void setId(long id) {
        this.id = id;
    }

    public void setIngredient(IngredientDTO ingredient) {
        this.ingredient = ingredient;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public void setUnit(Unit unit) {
        this.unit = unit;
    }

    //used in downloadable file functionality
    @Override
    public String toString() {
        String ingName = ingredient == null ? "ingredient" : ingredient.toString();

        if (unit == null) {
            return amount + " of " + ingName;
        }

        if (unit == Unit.TO_TASTE) {
            return "to taste of " + ingName;
        }

        if (unit == Unit.PINCH && Math.abs(amount - 1.0) < 1e-9) {
            return "to pinch of " + ingName;
        }
        return amount + " " + unit.getUnit() + " of " + ingName;
    }
}
