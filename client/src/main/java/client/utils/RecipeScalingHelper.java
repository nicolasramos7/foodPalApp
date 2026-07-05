package client.utils;

import commons.dto.RecipeIngredientDTO;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import client.utils.UnitNormalizerHelper;

public class RecipeScalingHelper {

    private static final DecimalFormatSymbols DOTS = DecimalFormatSymbols.getInstance(Locale.ROOT);
    private static final DecimalFormat AMOUNT_FMT = new DecimalFormat("0.##", DOTS);
    private static final DecimalFormat SERVINGS_FMT = new DecimalFormat("0.##", DOTS);
    /**
     * Utility class for scaling recipe amounts and servings.
     */
    private RecipeScalingHelper() {}    //private bc it's a helper class
    /**
     * Scales a base ingredient amount by the given factor.
     *
     * @param baseAmount the original ingredient amount
     * @param scaleFactor the factor to scale by
     * @return the scaled amount
     */
    public static double scaleAmount(double baseAmount, double scaleFactor) {
        return baseAmount * scaleFactor;
    }
    /**
     * Scales the number of servings by the given factor.
     *
     * @param baseServings the original number of servings
     * @param scaleFactor the factor to scale by
     * @return the scaled number of servings
     */
    public static double scaleServings(int baseServings, double scaleFactor) {
        return baseServings * scaleFactor;
    }
    /**
     * Formats a scaled ingredient line for display.
     *
     * @param item the ingredient to format
     * @param scaleFactor the factor to scale the ingredient amount
     * @return a formatted string like "2.5 g Sugar"
     */
    public static String formatIngredientLine(RecipeIngredientDTO item, double scaleFactor) {
        double scaled = scaleAmount(item.getAmount(), scaleFactor);

        UnitNormalizerHelper.Normalized n =
                UnitNormalizerHelper.normalize(scaled, item.getUnit());

        String unit = n.getUnit().toString();
        String name = item.getIngredient().getName();
        return AMOUNT_FMT.format(n.getAmount()) + " " + unit + " " + name;
    }

    /**
     * Formats a scaled servings line for display.
     *
     * @param baseServings the original number of servings
     * @param scaleFactor the factor to scale the servings
     * @return a formatted string like "Number of Servings: 4"
     */
    public static String formatServingsLine(int baseServings, double scaleFactor) {
        double scaled = scaleServings(baseServings, scaleFactor);
        return "Number of Servings: " + SERVINGS_FMT.format(scaled);
    }
    /**     * Parses a scale factor from text, throwing an exception for invalid input.
     *
     * @param text the text to parse
     * @return the parsed scale factor
     * @throws IllegalArgumentException if the input is null, empty, or ≤ 0
     */
    public static double parseScaleFactorOrThrow(String text) {
        if (text == null) throw new IllegalArgumentException("No input");
        String t = text.trim().replace(',', '.'); //was giving issues w/EU decimals
        if (t.isEmpty()) throw new IllegalArgumentException("Empty input");

        double factor = Double.parseDouble(t);
        if (factor <= 0) throw new IllegalArgumentException("Scale factor must be > 0");
        return factor;
    }
}
