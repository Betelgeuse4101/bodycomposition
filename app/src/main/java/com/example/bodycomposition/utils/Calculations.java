package com.example.bodycomposition.utils;

import com.example.bodycomposition.models.BodyComposition;
import com.example.bodycomposition.models.CalculationResult;
import com.example.bodycomposition.models.CalculationResult.Component;

public final class Calculations {
    private static final double CENTIMETERS_PER_METER = 100.0;
    private static final double MILLIMETERS_PER_CENTIMETER = 10.0;
    private static final double FOREARM_SKINFOLD_FACTOR = 0.7;
    private static final double CALF_SKINFOLD_FACTOR = 0.8;

    private Calculations() {
    }

    public static CalculationResult calculateAllComponents(BodyComposition data) {
        validateMeasurements(data);

        boolean usesCalfSkinfold = "M".equals(data.getGender());
        double weight = data.getWeight();
        Component fat = calculateFat(data, usesCalfSkinfold);
        Component muscle = calculateMuscle(data, usesCalfSkinfold);
        Component bone = calculateBone(data, usesCalfSkinfold);

        double remainingMass = weight - (fat.getMassKg() + muscle.getMassKg() + bone.getMassKg());
        if (remainingMass < -Math.ulp(weight)) {
            throw new IllegalArgumentException("Component masses exceed total weight");
        }
        // A one-unit floating-point discrepancy can occur when the component masses sum to weight.
        remainingMass = Math.max(0, remainingMass);
        Component remaining = component(remainingMass, percentageOfWeight(remainingMass, weight));

        double specificGravity = calculateSpecificGravity(
                fat.getPercentage(), muscle.getPercentage(), bone.getPercentage());
        requirePositiveFinite(specificGravity);
        return new CalculationResult(fat, muscle, bone, remaining,
                round(specificGravity, 1000), calculateWaterPercentage(specificGravity),
                calculateBMI(data.getHeight(), weight));
    }

    public static double calculateBMI(double height, double weight) {
        requirePositiveFinite(height, weight);
        double heightMeters = height / CENTIMETERS_PER_METER;
        double bmi = weight / Math.pow(heightMeters, 2);
        requirePositiveFinite(bmi);
        return round(bmi, 100);
    }

    public static String getBMIInterpretation(double bmi) {
        if (bmi < 18.5) return "Недостаточный вес";
        else if (bmi < 25) return "Нормальный вес";
        else if (bmi < 30) return "Избыточный вес";
        else return "Ожирение";
    }

    public static int getBMIColor(double bmi) {
        if (bmi < 18.5) return 0xFFF39C12;
        else if (bmi < 25) return 0xFF27AE60;
        else if (bmi < 30) return 0xFFF39C12;
        else return 0xFFE74C3C;
    }

    private static void validateMeasurements(BodyComposition data) {
        String variant = data.getGender();
        if (!"M".equals(variant) && !"F".equals(variant)) {
            throw new IllegalArgumentException("Unknown calculation variant");
        }
        requirePositiveFinite(data.getHeight(), data.getWeight(),
                data.getSkinfoldChest(), data.getSkinfoldAbdominal(), data.getSkinfoldThigh(),
                data.getSkinfoldTriceps(), data.getSkinfoldSubscapular(),
                data.getSkinfoldSuprailiac(), data.getSkinfoldMidaxillary(),
                data.getCircumferenceArm(), data.getCircumferenceForearm(),
                data.getCircumferenceThigh(), data.getCircumferenceCalf(),
                data.getDiameterArm(), data.getDiameterForearm(),
                data.getDiameterThigh(), data.getDiameterCalf());
        if ("M".equals(variant)) {
            requirePositiveFinite(data.getSkinfoldCalf());
        }
    }

    private static double calculateBodySurface(double height, double weight) {
        // The surface formula takes height in centimeters and weight in kilograms.
        return 0.00825 * Math.pow(weight, 0.4444) * Math.pow(height, 0.666);
    }

    private static Component calculateFat(BodyComposition data, boolean usesCalfSkinfold) {
        double skinfoldSum = data.getSkinfoldChest() + data.getSkinfoldAbdominal()
                + data.getSkinfoldThigh() + data.getSkinfoldTriceps() + data.getSkinfoldSubscapular()
                + data.getSkinfoldSuprailiac() + data.getSkinfoldMidaxillary();
        if (usesCalfSkinfold) {
            skinfoldSum += data.getSkinfoldCalf();
        }
        double halfMeanSkinfold = skinfoldSum / (usesCalfSkinfold ? 16.0 : 14.0);
        double bodySurface = calculateBodySurface(data.getHeight(), data.getWeight());
        double massKg = bodySurface * halfMeanSkinfold * 1.3;
        double percentage = percentageOfWeight(massKg, data.getWeight());
        percentage = usesCalfSkinfold ? clamp(percentage, 5, 30) : clamp(percentage, 12, 35);
        return component(percentage * data.getWeight() / 100, percentage);
    }

    private static Component calculateMuscle(BodyComposition data, boolean usesCalfSkinfold) {
        double circumferenceSum = data.getCircumferenceArm() + data.getCircumferenceForearm()
                + data.getCircumferenceThigh() + data.getCircumferenceCalf();

        double calfSkinfoldMm = usesCalfSkinfold ? data.getSkinfoldCalf()
                : data.getSkinfoldThigh() * CALF_SKINFOLD_FACTOR;
        double skinfoldSumCm = data.getSkinfoldTriceps() / MILLIMETERS_PER_CENTIMETER
                + data.getSkinfoldTriceps() * FOREARM_SKINFOLD_FACTOR / MILLIMETERS_PER_CENTIMETER
                + data.getSkinfoldThigh() / MILLIMETERS_PER_CENTIMETER
                + calfSkinfoldMm / MILLIMETERS_PER_CENTIMETER;
        double correctedRadiusCm = circumferenceSum / (8 * Math.PI) - skinfoldSumCm / 8;
        requirePositiveFinite(correctedRadiusCm);

        double massKg = data.getHeight() * Math.pow(correctedRadiusCm, 2) * 6.5 / 1000;
        double percentage = clamp(percentageOfWeight(massKg, data.getWeight()), 25, 60);
        return component(percentage * data.getWeight() / 100, percentage);
    }

    private static Component calculateBone(BodyComposition data, boolean usesCalfSkinfold) {
        double diameterSum = data.getDiameterArm() + data.getDiameterForearm()
                + data.getDiameterThigh() + data.getDiameterCalf();
        double averageDiameter = diameterSum / 4;
        double diameterEstimate = data.getHeight() * Math.pow(averageDiameter, 2) * 1.2 / 1000;
        requirePositiveFinite(diameterEstimate);

        double weightEstimate = data.getWeight() * (usesCalfSkinfold ? 0.055 : 0.05);
        double combinedMass = (diameterEstimate * 0.18 + weightEstimate) / 2;
        double massKg = usesCalfSkinfold ? clamp(combinedMass, 3.5, 7.0)
                : clamp(combinedMass, 2.5, 5.5);
        return component(massKg, percentageOfWeight(massKg, data.getWeight()));
    }

    private static double calculateSpecificGravity(double fatPercent, double musclePercent,
                                                   double bonePercent) {
        return 1.0755 - 0.00191 * fatPercent + 0.00055 * musclePercent - 0.00189 * bonePercent;
    }

    private static double calculateWaterPercentage(double specificGravity) {
        double percentage = (4.340 - 3.983 / specificGravity) * 100;
        return clamp(round(percentage, 10), 40, 75);
    }

    private static double percentageOfWeight(double massKg, double weight) {
        double percentage = massKg * 100 / weight;
        if (!Double.isFinite(percentage)) {
            throw new IllegalArgumentException("Component percentage is not finite");
        }
        return percentage;
    }

    private static Component component(double massKg, double percentage) {
        return new Component(round(massKg, 100), round(percentage, 100));
    }

    private static double clamp(double value, double minimum, double maximum) {
        return Math.min(maximum, Math.max(minimum, value));
    }

    private static double round(double value, double scale) {
        double scaled = value * scale;
        if (!Double.isFinite(scaled) || Math.abs(scaled) >= Long.MAX_VALUE) {
            throw new IllegalArgumentException("Result is outside the rounding range");
        }
        return Math.round(scaled) / scale;
    }

    private static void requirePositiveFinite(double... values) {
        for (double value : values) {
            if (!Double.isFinite(value) || value <= 0) {
                throw new IllegalArgumentException("Expected a finite positive value");
            }
        }
    }
}
