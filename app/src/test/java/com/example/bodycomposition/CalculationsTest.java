package com.example.bodycomposition;

import com.example.bodycomposition.models.BodyComposition;
import com.example.bodycomposition.models.CalculationResult;
import com.example.bodycomposition.models.CalculationResult.Component;
import com.example.bodycomposition.utils.Calculations;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class CalculationsTest {
    private static final double DELTA = 0.000001;

    @Test
    public void preservesBaselineCalculationForMaleVariant() {
        CalculationResult result = Calculations.calculateAllComponents(
                measurements("M", 180, 75, 12));

        assertComponent(result.getFat(), 15.09, 20.12);
        assertComponent(result.getMuscle(), 34.90, 46.54);
        assertComponent(result.getBone(), 3.50, 4.67);
        assertComponent(result.getRemaining(), 21.51, 28.68);
        assertEquals(1.054, result.getSpecificGravity(), DELTA);
        assertEquals(56.0, result.getWaterPercentage(), DELTA);
        assertEquals(23.15, result.getBmi(), DELTA);
    }

    @Test
    public void preservesBaselineCalculationForFemaleVariantWithoutCalfSkinfold() {
        CalculationResult result = Calculations.calculateAllComponents(
                measurements("F", 180, 75, 12));

        assertComponent(result.getFat(), 15.58, 20.78);
        assertComponent(result.getMuscle(), 34.58, 46.11);
        assertComponent(result.getBone(), 2.90, 3.86);
        assertComponent(result.getRemaining(), 21.94, 29.25);
        assertEquals(1.054, result.getSpecificGravity(), DELTA);
        assertEquals(56.1, result.getWaterPercentage(), DELTA);
        assertEquals(23.15, result.getBmi(), DELTA);
    }

    @Test
    public void rejectsMeasurementsThatProduceNegativeResidualMass() {
        assertThrows(IllegalArgumentException.class,
                () -> Calculations.calculateAllComponents(measurements("M", 180, 5, 12)));
    }

    @Test
    public void rejectsZeroHeight() {
        assertThrows(IllegalArgumentException.class,
                () -> Calculations.calculateAllComponents(measurements("M", 0, 75, 12)));
    }

    @Test
    public void rejectsZeroWeight() {
        assertThrows(IllegalArgumentException.class,
                () -> Calculations.calculateAllComponents(measurements("M", 180, 0, 12)));
    }

    @Test
    public void rejectsNonFiniteSkinfold() {
        assertThrows(IllegalArgumentException.class,
                () -> Calculations.calculateAllComponents(
                        measurements("F", 180, 75, Double.NaN)));
    }

    @Test
    public void rejectsUnknownFormulaVariant() {
        assertThrows(IllegalArgumentException.class,
                () -> Calculations.calculateAllComponents(measurements("X", 180, 75, 12)));
    }

    private static void assertComponent(Component component, double massKg, double percentage) {
        assertEquals(massKg, component.getMassKg(), DELTA);
        assertEquals(percentage, component.getPercentage(), DELTA);
    }

    private static BodyComposition measurements(
            String variant, double height, double weight, double chestSkinfoldMm) {
        return new BodyComposition("Demo", variant, 30, height, weight,
                chestSkinfoldMm, 20, 15, 11, 14, 12, 10, "M".equals(variant) ? 10 : 0,
                32, 27, 55, 37,
                7, 5.5, 9.5, 7);
    }
}
