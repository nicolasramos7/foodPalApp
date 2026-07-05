package commons;

public enum Unit {
    // Metric
    GRAMS("g"),
    KILOGRAMS("kg"),
    MILLILITERS("ml"),
    LITERS("L"),

    // Kitchen measures
    TEASPOON("tsp"),
    TABLESPOON("tbsp"),
    CUP("cup"),

    // Count-based
    PIECE("pc"),

    // Informal
    PINCH("pinch"),
    DASH("dash"),
    TO_TASTE("to taste");

    private final String unit;

    /**
     * Constructor
     * @param unit unit related to ENUM
     */
    Unit(String unit) {
        this.unit = unit;
    }

    public String getUnit() {
        return unit;
    }

    @Override
    public String toString() {
        return unit;
    }

    /**
     * Checks if it's null or not
     * @param s String that is being checked
     * @return nothing, throws error
     */
    public static Unit fromString(String s) {
        if (s == null) {
            throw new IllegalArgumentException("Unit cannot be null");
        }
        String t = s.trim().toLowerCase();
        if (t.isEmpty()) {
            throw new IllegalArgumentException("Unit cannot be blank");
        }

        // common synonyms / user-friendly inputs
        return switch (t) {
            case "g", "gram", "grams" -> GRAMS;
            case "kg", "kilogram", "kilograms" -> KILOGRAMS;
            case "ml", "milliliter", "milliliters", "millilitre", "millilitres" -> MILLILITERS;
            case "l", "lt", "liter", "liters", "litre", "litres" -> LITERS;

            case "tsp", "teaspoon", "teaspoons" -> TEASPOON;
            case "tbsp", "tablespoon", "tablespoons" -> TABLESPOON;
            case "cup", "cups" -> CUP;

            case "pc", "piece", "pieces" -> PIECE;

            case "pinch" -> PINCH;
            case "dash" -> DASH;
            case "to taste", "taste" -> TO_TASTE;

            default -> {
                // fallback: accept exact abbreviation match
                for (Unit u : Unit.values()) {
                    if (u.getUnit().equalsIgnoreCase(t)) {
                        yield u;
                    }
                }
                throw new IllegalArgumentException("Unknown unit: " + s);
            }
        };
    }
}