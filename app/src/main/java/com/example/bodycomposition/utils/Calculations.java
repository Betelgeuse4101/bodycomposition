package com.example.bodycomposition.utils;

import com.example.bodycomposition.models.BodyComposition;
import java.util.HashMap;
import java.util.Map;

public class Calculations {


    // S = (0.00825 * P^0.4444) * (Z^0.666) формула Изаксона
    public static double calculateBodySurface(double height, double weight) {
        // height в см, weight в кг
        double weightFactor = Math.pow(weight, 0.4444);
        double heightFactor = Math.pow(height, 0.666);
        return 0.00825 * weightFactor * heightFactor;
    }


    // Жировой компонент
    // По формуле Матейко: D = S * d * 1.3
    public static Map<String, Double> calculateFat(BodyComposition data) {
        double bodySurface = calculateBodySurface(data.getHeight(), data.getWeight());
        double d;

        double sumSkinfolds;
        if (data.getGender().equals("M")) {
            sumSkinfolds = data.getSkinfoldChest() + data.getSkinfoldAbdominal() +
                    data.getSkinfoldThigh() + data.getSkinfoldTriceps() +
                    data.getSkinfoldSubscapular() + data.getSkinfoldSuprailiac() +
                    data.getSkinfoldMidaxillary() + data.getSkinfoldCalf();
            d = sumSkinfolds / 16.0;
        } else {
            sumSkinfolds = data.getSkinfoldChest() + data.getSkinfoldAbdominal() +
                    data.getSkinfoldThigh() + data.getSkinfoldTriceps() +
                    data.getSkinfoldSubscapular() + data.getSkinfoldSuprailiac() +
                    data.getSkinfoldMidaxillary();
            d = sumSkinfolds / 14.0;
        }

        double fatAbsolute = bodySurface * d * 1.3;

        // Относительная жировая масса
        double fatPercentage = (fatAbsolute * 100) / data.getWeight();

        if (data.getGender().equals("M")) {
            fatPercentage = Math.min(30, Math.max(5, fatPercentage));
        } else {
            fatPercentage = Math.min(35, Math.max(12, fatPercentage));
        }

        fatAbsolute = (fatPercentage * data.getWeight()) / 100;

        Map<String, Double> result = new HashMap<>();
        result.put("absolute", Math.round(fatAbsolute * 100.0) / 100.0);
        result.put("percentage", Math.round(fatPercentage * 100.0) / 100.0);
        return result;
    }

    // Мышечный компонент
    // По формуле Матейко: M = Z * r^2 * 6.5 / 1000
    public static Map<String, Double> calculateMuscle(BodyComposition data) {
        double height = data.getHeight(); // рост в см

        // Окружности
        double[] circumferences = {
                data.getCircumferenceArm(),
                data.getCircumferenceForearm(),
                data.getCircumferenceThigh(),
                data.getCircumferenceCalf()
        };

        // Жировые складки см
        double skinfoldTricepsCm = data.getSkinfoldTriceps() / 10.0;
        double skinfoldForearmCm = data.getSkinfoldTriceps() * 0.7 / 10.0;
        double skinfoldThighCm = data.getSkinfoldThigh() / 10.0;

        double skinfoldCalfCm;
        if (data.getGender().equals("M")) {
            skinfoldCalfCm = data.getSkinfoldCalf() / 10.0;
        } else {
            skinfoldCalfCm = data.getSkinfoldThigh() * 0.8 / 10.0;
        }

        double[] skinfoldsCm = {
                skinfoldTricepsCm,
                skinfoldForearmCm,
                skinfoldThighCm,
                skinfoldCalfCm
        };

        double sumCirc = 0;
        for (double c : circumferences) {
            sumCirc += c;
        }

        double sumSkin = 0;
        for (double s : skinfoldsCm) {
            sumSkin += s;
        }

        double r = (sumCirc / (8 * Math.PI)) - (sumSkin / 8);

        // M = рост * r^2 * 6.5 / 1000
        double muscleAbsolute = height * Math.pow(r, 2) * 6.5 / 1000;

        // Относительная мышечная масса
        double musclePercentage = (muscleAbsolute * 100) / data.getWeight();

        musclePercentage = Math.min(60, Math.max(25, musclePercentage));
        muscleAbsolute = (musclePercentage * data.getWeight()) / 100;

        Map<String, Double> result = new HashMap<>();
        result.put("absolute", Math.round(muscleAbsolute * 100.0) / 100.0);
        result.put("percentage", Math.round(musclePercentage * 100.0) / 100.0);
        return result;
    }

    // Костный компонент
    // По формуле Матейко: O = Z * o^2 * 1.2 / 1000

    public static Map<String, Double> calculateBone(BodyComposition data) {
        double height = data.getHeight(); // рост в см

        // Диаметры дистальных частей
        double[] diameters = {
                data.getDiameterArm(),
                data.getDiameterForearm(),
                data.getDiameterThigh(),
                data.getDiameterCalf()
        };

        double sumDiam = 0;
        for (double d : diameters) {
            sumDiam += d;
        }
        double avgDiameter = sumDiam / diameters.length;

        double diameterSquared = Math.pow(avgDiameter, 2);

        // Абсолютная костная масса в кг по формуле Матейко
        double boneCalculated = height * diameterSquared * 1.2 / 1000;

        double boneAbsolute;

        if (data.getGender().equals("M")) {
            double fromWeight = data.getWeight() * 0.055;
            boneAbsolute = (boneCalculated * 0.18 + fromWeight) / 2;
            boneAbsolute = Math.min(7.0, Math.max(3.5, boneAbsolute));
        } else {
            double fromWeight = data.getWeight() * 0.05;
            boneAbsolute = (boneCalculated * 0.18 + fromWeight) / 2;
            boneAbsolute = Math.min(5.5, Math.max(2.5, boneAbsolute));
        }

        // Относительная костная масса
        double bonePercentage = (boneAbsolute * 100) / data.getWeight();

        Map<String, Double> result = new HashMap<>();
        result.put("absolute", Math.round(boneAbsolute * 100.0) / 100.0);
        result.put("percentage", Math.round(bonePercentage * 100.0) / 100.0);
        return result;
    }

    // Удельный вес тела
    // По формуле: УВ = 1.0755 - 0.00191×Дотнос + 0.00055×Мотнос - 0.00189×Оотнос
    public static double calculateSpecificGravity(double fatPercent, double musclePercent, double bonePercent) {
        return 1.0755 - 0.00191 * fatPercent + 0.00055 * musclePercent - 0.00189 * bonePercent;
    }

    // Содержание воды
    // ОСВ = (4.340 - 3.983/УВ) * 100%
    public static double calculateWaterPercentage(double specificGravity) {
        double waterPercent = (4.340 - 3.983 / specificGravity) * 100;
        return Math.min(75, Math.max(40, Math.round(waterPercent * 10.0) / 10.0));
    }

    public static Map<String, Object> calculateAllComponents(BodyComposition data) {
        Map<String, Object> results = new HashMap<>();

        Map<String, Double> fat = calculateFat(data);
        Map<String, Double> muscle = calculateMuscle(data);
        Map<String, Double> bone = calculateBone(data);

        double fatAbs = fat.get("absolute");
        double muscleAbs = muscle.get("absolute");
        double boneAbs = bone.get("absolute");
        double totalWeight = data.getWeight();

        double remainingAbs = totalWeight - (fatAbs + muscleAbs + boneAbs);
        double remainingPct = (remainingAbs * 100) / totalWeight;

        double specificGravity = calculateSpecificGravity(
                fat.get("percentage"),
                muscle.get("percentage"),
                bone.get("percentage")
        );
        double waterPercent = calculateWaterPercentage(specificGravity);

        results.put("fat", fat);
        results.put("muscle", muscle);
        results.put("bone", bone);
        results.put("remaining", Map.of(
                "absolute", Math.round(remainingAbs * 100.0) / 100.0,
                "percentage", Math.round(remainingPct * 100.0) / 100.0
        ));
        results.put("specificGravity", Math.round(specificGravity * 1000.0) / 1000.0);
        results.put("waterPercent", waterPercent);

        return results;
    }

    // ИМТ
    public static double calculateBMI(double height, double weight) {
        double heightM = height / 100;
        return Math.round((weight / Math.pow(heightM, 2)) * 100.0) / 100.0;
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

}