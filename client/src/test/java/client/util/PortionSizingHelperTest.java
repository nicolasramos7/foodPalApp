package client.util;

import client.utils.PortionSizingHelper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class PortionSizingHelperTest {
    @Test
    void combinedFactorMultipliesCorrectly() {
        assertEquals(1.0, PortionSizingHelper.combinedFactor(1.0, 1.0), 1e-9);
        assertEquals(3.0, PortionSizingHelper.combinedFactor(1.5, 2.0), 1e-9);
        assertEquals(0.25, PortionSizingHelper.combinedFactor(0.5, 0.5), 1e-9);
    }

    @Test
    void combinedFactorRejectsZeroOrNegative() {
        assertThrows(IllegalArgumentException.class,
                () -> PortionSizingHelper.combinedFactor(0.0, 1.0));
        assertThrows(IllegalArgumentException.class,
                () -> PortionSizingHelper.combinedFactor(-1.0, 1.0));
        assertThrows(IllegalArgumentException.class,
                () -> PortionSizingHelper.combinedFactor(1.0, 0.0));
        assertThrows(IllegalArgumentException.class,
                () -> PortionSizingHelper.combinedFactor(1.0, -2.0));
    }

    @Test
    void parsePortionFactorAcceptsCommaAndDotAndTrims() {
        assertEquals(2.0, PortionSizingHelper.parsePortionFactorOrThrow("2"), 1e-9);
        assertEquals(1.25, PortionSizingHelper.parsePortionFactorOrThrow("1.25"), 1e-9);
        assertEquals(1.25, PortionSizingHelper.parsePortionFactorOrThrow("1,25"), 1e-9);
        assertEquals(0.5, PortionSizingHelper.parsePortionFactorOrThrow(" 0,5 "), 1e-9);
    }

    @Test
    void parsePortionFactorRejectsInvalidInputs() {
        assertThrows(IllegalArgumentException.class,
                () -> PortionSizingHelper.parsePortionFactorOrThrow(null));

        assertThrows(IllegalArgumentException.class,
                () -> PortionSizingHelper.parsePortionFactorOrThrow(""));

        assertThrows(IllegalArgumentException.class,
                () -> PortionSizingHelper.parsePortionFactorOrThrow("   "));

        assertThrows(IllegalArgumentException.class,
                () -> PortionSizingHelper.parsePortionFactorOrThrow("0"));

        assertThrows(IllegalArgumentException.class,
                () -> PortionSizingHelper.parsePortionFactorOrThrow("-1"));

        assertThrows(NumberFormatException.class,
                () -> PortionSizingHelper.parsePortionFactorOrThrow("abc"));
    }

    @Test
    void formatPortionLine_containsFactor() {
        assertEquals("Portion factor: 1.0", PortionSizingHelper.formatPortionLine(1.0));
        assertEquals("Portion factor: 0.5", PortionSizingHelper.formatPortionLine(0.5));
        assertEquals("Portion factor: 2.0", PortionSizingHelper.formatPortionLine(2.0));
    }
}
