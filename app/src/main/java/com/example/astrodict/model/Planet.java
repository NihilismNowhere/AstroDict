package com.example.astrodict.model;

import java.util.ArrayList;
import java.util.List;

public class Planet {
    private String vietnameseName;
    private String description;
    private String classification;
    private String color;
    private double averageDistanceFromSunAU;
    private String orbitalPeriod;
    private String rotationPeriod;
    private int meanDiameterKm;
    private int knownMoonCount;
    private List<String> notableMoons = new ArrayList<>();
    private String moonCountCheckedOn;

    // Firebase dùng constructor này khi đọc dữ liệu của một hành tinh.
    public Planet() {
    }

    public Planet(String vietnameseName, String description, String classification,
                  String color, double averageDistanceFromSunAU, String orbitalPeriod,
                  String rotationPeriod, int meanDiameterKm, int knownMoonCount,
                  List<String> notableMoons, String moonCountCheckedOn) {
        this.vietnameseName = vietnameseName;
        this.description = description;
        this.classification = classification;
        this.color = color;
        this.averageDistanceFromSunAU = averageDistanceFromSunAU;
        this.orbitalPeriod = orbitalPeriod;
        this.rotationPeriod = rotationPeriod;
        this.meanDiameterKm = meanDiameterKm;
        this.knownMoonCount = knownMoonCount;
        this.notableMoons = notableMoons;
        this.moonCountCheckedOn = moonCountCheckedOn;
    }

    public String getVietnameseName() {
        return vietnameseName;
    }

    public void setVietnameseName(String vietnameseName) {
        this.vietnameseName = vietnameseName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getClassification() {
        return classification;
    }

    public void setClassification(String classification) {
        this.classification = classification;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public double getAverageDistanceFromSunAU() {
        return averageDistanceFromSunAU;
    }

    public void setAverageDistanceFromSunAU(double averageDistanceFromSunAU) {
        this.averageDistanceFromSunAU = averageDistanceFromSunAU;
    }

    public String getOrbitalPeriod() {
        return orbitalPeriod;
    }

    public void setOrbitalPeriod(String orbitalPeriod) {
        this.orbitalPeriod = orbitalPeriod;
    }

    public String getRotationPeriod() {
        return rotationPeriod;
    }

    public void setRotationPeriod(String rotationPeriod) {
        this.rotationPeriod = rotationPeriod;
    }

    public int getMeanDiameterKm() {
        return meanDiameterKm;
    }

    public void setMeanDiameterKm(int meanDiameterKm) {
        this.meanDiameterKm = meanDiameterKm;
    }

    public int getKnownMoonCount() {
        return knownMoonCount;
    }

    public void setKnownMoonCount(int knownMoonCount) {
        this.knownMoonCount = knownMoonCount;
    }

    public List<String> getNotableMoons() {
        return notableMoons;
    }

    public void setNotableMoons(List<String> notableMoons) {
        this.notableMoons = notableMoons;
    }

    public String getMoonCountCheckedOn() {
        return moonCountCheckedOn;
    }

    public void setMoonCountCheckedOn(String moonCountCheckedOn) {
        this.moonCountCheckedOn = moonCountCheckedOn;
    }
}
