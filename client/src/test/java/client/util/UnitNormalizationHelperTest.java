package client.util;

import client.utils.UnitNormalizerHelper;
import commons.Unit;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class UnitNormalizationHelperTest {
    @Test
    void gramsToKilogramsAtOrAbove1000() {
        var n = UnitNormalizerHelper.normalize(1000.0, Unit.GRAMS);
        assertEquals(Unit.KILOGRAMS, n.getUnit());
        assertEquals(1.0, n.getAmount(), 1e-9);

        var n2 = UnitNormalizerHelper.normalize(2500.0, Unit.GRAMS);
        assertEquals(Unit.KILOGRAMS, n2.getUnit());
        assertEquals(2.5, n2.getAmount(), 1e-9);
    }

    @Test
    void gramsStaysGramsBelow1000() {
        var n = UnitNormalizerHelper.normalize(999.0, Unit.GRAMS);
        assertEquals(Unit.GRAMS, n.getUnit());
        assertEquals(999.0, n.getAmount(), 1e-9);
    }

    @Test
    void kilogramsToGramsBelow1kg() {
        var n = UnitNormalizerHelper.normalize(0.5, Unit.KILOGRAMS);
        assertEquals(Unit.GRAMS, n.getUnit());
        assertEquals(500.0, n.getAmount(), 1e-9);
    }

    @Test
    void kilogramsStaysKilogramsAtOrAbove1kg() {
        var n = UnitNormalizerHelper.normalize(1.0, Unit.KILOGRAMS);
        assertEquals(Unit.KILOGRAMS, n.getUnit());
        assertEquals(1.0, n.getAmount(), 1e-9);

        var n2 = UnitNormalizerHelper.normalize(2.0, Unit.KILOGRAMS);
        assertEquals(Unit.KILOGRAMS, n2.getUnit());
        assertEquals(2.0, n2.getAmount(), 1e-9);
    }

    @Test
    void otherUnitsAreUnchanged() {
        var n = UnitNormalizerHelper.normalize(3.0, Unit.TABLESPOON);
        assertEquals(Unit.TABLESPOON, n.getUnit());
        assertEquals(3.0, n.getAmount(), 1e-9);

        var n2 = UnitNormalizerHelper.normalize(1.2, Unit.LITERS);
        assertEquals(Unit.LITERS, n2.getUnit());
        assertEquals(1.2, n2.getAmount(), 1e-9);
    }

    @Test
    void nullUnitThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> UnitNormalizerHelper.normalize(10.0, null));
    }
}
