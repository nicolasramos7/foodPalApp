package client.utils;

//separate class made for testability
public class PortionSizingHelper {
    /**
     * Utility class for handling portion sizing calculations.
     */
    private PortionSizingHelper() {}//private because its a helper class
    /**
     * Calculates the combined factor from a servings scale factor and a portion factor.
     *
     * @param servingsScaleFactor the scale factor for servings (must be > 0)
     * @param portionFactor the portion factor (must be > 0)
     * @return the combined scaling factor
     * @throws IllegalArgumentException if any factor is <= 0
     */

    public static double combinedFactor(double servingsScaleFactor, double portionFactor) {
        if (servingsScaleFactor <= 0) throw new IllegalArgumentException(
                "servingsScaleFactor must be > 0");
        if (portionFactor <= 0) throw new IllegalArgumentException("portionFactor must be > 0");
        return servingsScaleFactor * portionFactor;
    }
    /**
     * Parses a portion factor from a string, throwing an exception if invalid.
     *
     * @param text the text to parse
     * @return the parsed portion factor
     * @throws IllegalArgumentException if the text is invalid
     */
    //here I reused the same parsing rules as the scale factor
    public static double parsePortionFactorOrThrow(String text) {
        return RecipeScalingHelper.parseScaleFactorOrThrow(text);
    }
    /**
     * Formats a portion factor as a human-readable line.
     *
     * @param portionFactor the portion factor to format
     * @return the formatted portion factor line
     */
    public static String formatPortionLine(double portionFactor) {
        return "Portion factor: " + portionFactor;
    }
}
