package commons;

import static org.apache.commons.lang3.builder.ToStringStyle.MULTI_LINE_STYLE;

import jakarta.persistence.*;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

@Entity
public class RecipeIngredient {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    public long id;

    @ManyToOne
    @JoinColumn(name="ingredient_id")
    public Ingredient ingredient;

    @ManyToOne
    @JoinColumn(name="recipe_id")
    public Recipe recipe;

    public double amount;

    @Enumerated(EnumType.STRING)
    public Unit unit;

    /**
     * For JPA
     */
    public RecipeIngredient() {
    }

    /**
     * For testing
     * @param ingredient ingredient from table Ingredient
     * @param recipe in which recipe
     * @param amount how much
     * @param unit from Unit
     */
    public RecipeIngredient(Ingredient ingredient, Recipe recipe, double amount, Unit unit) {
        this.ingredient = ingredient;
        this.recipe = recipe;
        this.amount = amount;
        this.unit = unit;
    }

    @Override
    public boolean equals(Object obj) {
        return EqualsBuilder.reflectionEquals(this, obj);
    }

    @Override
    public int hashCode() {
        return HashCodeBuilder.reflectionHashCode(this);
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this, MULTI_LINE_STYLE);
    }
}