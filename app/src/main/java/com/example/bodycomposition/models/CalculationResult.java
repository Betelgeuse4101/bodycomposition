package com.example.bodycomposition.models;

public final class CalculationResult {
    private final Component fat;
    private final Component muscle;
    private final Component bone;
    private final Component remaining;
    private final double specificGravity;
    private final double waterPercentage;
    private final double bmi;

    public CalculationResult(Component fat, Component muscle, Component bone, Component remaining,
                             double specificGravity, double waterPercentage, double bmi) {
        this.fat = fat;
        this.muscle = muscle;
        this.bone = bone;
        this.remaining = remaining;
        this.specificGravity = specificGravity;
        this.waterPercentage = waterPercentage;
        this.bmi = bmi;
    }

    public Component getFat() {
        return fat;
    }

    public Component getMuscle() {
        return muscle;
    }

    public Component getBone() {
        return bone;
    }

    public Component getRemaining() {
        return remaining;
    }

    public double getSpecificGravity() {
        return specificGravity;
    }

    public double getWaterPercentage() {
        return waterPercentage;
    }

    public double getBmi() {
        return bmi;
    }

    public static final class Component {
        private final double massKg;
        private final double percentage;

        public Component(double massKg, double percentage) {
            this.massKg = massKg;
            this.percentage = percentage;
        }

        public double getMassKg() {
            return massKg;
        }

        public double getPercentage() {
            return percentage;
        }
    }
}
