package com.example.bodycomposition.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "measurements")
public class MeasurementEntity {
    @PrimaryKey(autoGenerate = true)
    private long id;
    private String name;
    private String gender;
    private int age;
    private double height;
    private double weight;
    private double fatAbsolute;
    private double fatPercentage;
    private double muscleAbsolute;
    private double musclePercentage;
    private double boneAbsolute;
    private double bonePercentage;
    private double remainingAbsolute;
    private double remainingPercentage;
    private double specificGravity;
    private double waterPercent;
    private double bmi;
    private long timestamp;
    private String jsonData;

    // Конструктор
    public MeasurementEntity() {
        this.timestamp = System.currentTimeMillis();
    }

    // Геттеры и сеттеры
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
    public double getHeight() { return height; }
    public void setHeight(double height) { this.height = height; }
    public double getWeight() { return weight; }
    public void setWeight(double weight) { this.weight = weight; }
    public double getFatAbsolute() { return fatAbsolute; }
    public void setFatAbsolute(double fatAbsolute) { this.fatAbsolute = fatAbsolute; }
    public double getFatPercentage() { return fatPercentage; }
    public void setFatPercentage(double fatPercentage) { this.fatPercentage = fatPercentage; }
    public double getMuscleAbsolute() { return muscleAbsolute; }
    public void setMuscleAbsolute(double muscleAbsolute) { this.muscleAbsolute = muscleAbsolute; }
    public double getMusclePercentage() { return musclePercentage; }
    public void setMusclePercentage(double musclePercentage) { this.musclePercentage = musclePercentage; }
    public double getBoneAbsolute() { return boneAbsolute; }
    public void setBoneAbsolute(double boneAbsolute) { this.boneAbsolute = boneAbsolute; }
    public double getBonePercentage() { return bonePercentage; }
    public void setBonePercentage(double bonePercentage) { this.bonePercentage = bonePercentage; }
    public double getRemainingAbsolute() { return remainingAbsolute; }
    public void setRemainingAbsolute(double remainingAbsolute) { this.remainingAbsolute = remainingAbsolute; }
    public double getRemainingPercentage() { return remainingPercentage; }
    public void setRemainingPercentage(double remainingPercentage) { this.remainingPercentage = remainingPercentage; }
    public double getSpecificGravity() { return specificGravity; }
    public void setSpecificGravity(double specificGravity) { this.specificGravity = specificGravity; }
    public double getWaterPercent() { return waterPercent; }
    public void setWaterPercent(double waterPercent) { this.waterPercent = waterPercent; }
    public double getBmi() { return bmi; }
    public void setBmi(double bmi) { this.bmi = bmi; }
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
    public String getJsonData() { return jsonData; }
    public void setJsonData(String jsonData) { this.jsonData = jsonData; }
}