package commons.dto;

import java.util.List;

public class IngredientUsageDTO {
    private long ingredientId;
    private String ingredientName;
    private long recipeCount;
    private List<String> recipeNames;

    /**
     * DTO
     */
    public IngredientUsageDTO() {}

    public long getIngredientId() {
        return ingredientId;
    }

    public void setIngredientId(long ingredientId) {
        this.ingredientId = ingredientId;
    }

    public String getIngredientName() {
        return ingredientName;
    }

    public void setIngredientName(String ingredientName) {
        this.ingredientName = ingredientName;
    }

    public long getRecipeCount() {
        return recipeCount;
    }

    public void setRecipeCount(long recipeCount) {
        this.recipeCount = recipeCount;
    }

    public List<String> getRecipeNames() {
        return recipeNames;
    }

    public void setRecipeNames(List<String> recipeNames) {
        this.recipeNames = recipeNames;
    }
}