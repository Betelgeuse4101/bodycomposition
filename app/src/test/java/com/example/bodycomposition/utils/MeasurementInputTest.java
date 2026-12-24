package com.example.bodycomposition.utils;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class MeasurementInputTest {

    @Test
    public void nameTrimsWhitespaceAndKeepsInternalSpaces() {
        assertEquals("Анна Мария", MeasurementInput.name("  Анна Мария  "));
    }

    @Test
    public void nameRejectsBlankInput() {
        assertThrows(IllegalArgumentException.class, () -> MeasurementInput.name(" \t "));
        assertThrows(IllegalArgumentException.class, () -> MeasurementInput.name(null));
    }

    @Test
    public void ageAcceptsOnlyPositiveIntegers() {
        assertEquals(30, MeasurementInput.age(" 30 "));
        for (String invalid : new String[]{"", "0", "-1", "30,5", "1e2", "2147483648"}) {
            assertThrows(invalid, IllegalArgumentException.class, () -> MeasurementInput.age(invalid));
        }
    }

    @Test
    public void measurementAcceptsDotAndComma() {
        assertEquals(75.5, MeasurementInput.measurement("75,5"), 0.0);
        assertEquals(75.5, MeasurementInput.measurement(" 75.5 "), 0.0);
        assertEquals(75.0, MeasurementInput.measurement("75"), 0.0);
        assertEquals(0.5, MeasurementInput.measurement(",5"), 0.0);
    }

    @Test
    public void measurementRejectsNonpositiveAndMalformedInput() {
        for (String invalid : new String[]{"", "0", "-0,1", "0.0", ".", "75,5.1", "7 5",
                "1e3", "0x1.0p1", "NaN", "Infinity", "9".repeat(400),
                "0." + "0".repeat(400) + "1"}) {
            assertThrows(invalid, IllegalArgumentException.class,
                    () -> MeasurementInput.measurement(invalid));
        }
    }
}
