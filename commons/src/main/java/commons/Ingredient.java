package commons;

import static org.apache.commons.lang3.builder.ToStringStyle.MULTI_LINE_STYLE;

import jakarta.persistence.Entity;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Ingredient {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    public long id;

    public String name;
    public double protein;
    public double fat;
    public double carbs;

    /**
     *Required by JPA
     */
    public Ingredient() {
    } // I change this to public, so I can use in RecipeService (Kerim)

    /**
     * For Testing
     * @param name name of ingredient
     * @param protein protein in ingredient per 100g
     * @param fat per 100g
     * @param carbs per 100g
     */
    public Ingredient(String name, double protein, double fat, double carbs) {
        this.name = name;
        this.protein = protein;
        this.fat = fat;
        this.carbs = carbs;
    }

    /**
     * return number of calories
     * @return number of calories
     */
    public double getCalories() {
        return 4 * protein + 4 * carbs + 9 * fat;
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
