package com.example.bodycomposition.models;

import java.io.Serializable;

public class BodyComposition implements Serializable {
    private String name;
    private String gender;
    private int age;
    private double height;
    private double weight;

    // Жировые складки (мм)
    private double skinfoldChest;
    private double skinfoldAbdominal;
    private double skinfoldThigh;
    private double skinfoldTriceps;
    private double skinfoldSubscapular;
    private double skinfoldSuprailiac;
    private double skinfoldMidaxillary;
    private double skinfoldCalf;

    // Окружности (см)
    private double circumferenceArm;
    private double circumferenceForearm;
    private double circumferenceThigh;
    private double circumferenceCalf;

    // Диаметры (см)
    private double diameterArm;
    private double diameterForearm;
    private double diameterThigh;
    private double diameterCalf;

    // Конструктор
    public BodyComposition(String name, String gender, int age, double height, double weight,
                           double skinfoldChest, double skinfoldAbdominal, double skinfoldThigh,
                           double skinfoldTriceps, double skinfoldSubscapular, double skinfoldSuprailiac,
                           double skinfoldMidaxillary, double skinfoldCalf,
                           double circumferenceArm, double circumferenceForearm,
                           double circumferenceThigh, double circumferenceCalf,
                           double diameterArm, double diameterForearm,
                           double diameterThigh, double diameterCalf) {
        this.name = name;
        this.gender = gender;
        this.age = age;
        this.height = height;
        this.weight = weight;
        this.skinfoldChest = skinfoldChest;
        this.skinfoldAbdominal = skinfoldAbdominal;
        this.skinfoldThigh = skinfoldThigh;
        this.skinfoldTriceps = skinfoldTriceps;
        this.skinfoldSubscapular = skinfoldSubscapular;
        this.skinfoldSuprailiac = skinfoldSuprailiac;
        this.skinfoldMidaxillary = skinfoldMidaxillary;
        this.skinfoldCalf = skinfoldCalf;
        this.circumferenceArm = circumferenceArm;
        this.circumferenceForearm = circumferenceForearm;
        this.circumferenceThigh = circumferenceThigh;
        this.circumferenceCalf = circumferenceCalf;
        this.diameterArm = diameterArm;
        this.diameterForearm = diameterForearm;
        this.diameterThigh = diameterThigh;
        this.diameterCalf = diameterCalf;
    }

    // Геттеры
    public String getName() { return name; }
    public String getGender() { return gender; }
    public int getAge() { return age; }
    public double getHeight() { return height; }
    public double getWeight() { return weight; }
    public double getSkinfoldChest() { return skinfoldChest; }
    public double getSkinfoldAbdominal() { return skinfoldAbdominal; }
    public double getSkinfoldThigh() { return skinfoldThigh; }
    public double getSkinfoldTriceps() { return skinfoldTriceps; }
    public double getSkinfoldSubscapular() { return skinfoldSubscapular; }
    public double getSkinfoldSuprailiac() { return skinfoldSuprailiac; }
    public double getSkinfoldMidaxillary() { return skinfoldMidaxillary; }
    public double getSkinfoldCalf() { return skinfoldCalf; }
    public double getCircumferenceArm() { return circumferenceArm; }
    public double getCircumferenceForearm() { return circumferenceForearm; }
    public double getCircumferenceThigh() { return circumferenceThigh; }
    public double getCircumferenceCalf() { return circumferenceCalf; }
    public double getDiameterArm() { return diameterArm; }
    public double getDiameterForearm() { return diameterForearm; }
    public double getDiameterThigh() { return diameterThigh; }
    public double getDiameterCalf() { return diameterCalf; }
}