package client.utils;

import commons.Unit;
/**
 * Helper class for normalizing ingredient units and amounts.
 */
public class UnitNormalizerHelper {
    /**
     * Represents a normalized amount and its corresponding unit.
     */
    public static final class Normalized {
        private final double amount;
        private final Unit unit;
        /**
         * Constructs a normalized amount with the given unit.
         *
         * @param amount the normalized amount
         * @param unit   the unit of the amount
         */
        public Normalized(double amount, Unit unit) {
            this.amount = amount;
            this.unit = unit;
        }
        /**
         * Returns the normalized amount.
         *
         * @return the amount
         */
        public double getAmount() {
            return amount;
        }
        /**
         * Returns the unit of the normalized amount.
         *
         * @return the unit
         */
        public Unit getUnit() {
            return unit;
        }
    }
    /**
     * Normalizes an amount based on its unit.
     * <p>
     * - Converts grams ≥ 1000 to kilograms.
     * - Converts kilograms < 1 to grams.
     * - Returns other units unchanged.
     *
     * @param amount the amount to normalize
     * @param unit   the unit of the amount (must not be null)
     * @return a {@link Normalized} object with adjusted amount and unit
     * @throws IllegalArgumentException if unit is null
     */
    public static Normalized normalize(double amount, Unit unit) {
        if (unit == null) throw new IllegalArgumentException("unit cannot be null");

        if (amount == 0) return new Normalized(0, unit);

        if (unit == Unit.GRAMS) {
            if (Math.abs(amount) >= 1000.0) {
                return new Normalized(amount / 1000.0, Unit.KILOGRAMS);
            }
            return new Normalized(amount, Unit.GRAMS);
        }

        if (unit == Unit.KILOGRAMS) {
            if (Math.abs(amount) < 1.0) {
                return new Normalized(amount * 1000.0, Unit.GRAMS);
            }
            return new Normalized(amount, Unit.KILOGRAMS);
        }

        return new Normalized(amount, unit);
    }
}
