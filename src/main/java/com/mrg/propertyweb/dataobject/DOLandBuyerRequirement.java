/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataobject;

import java.util.ArrayList;

/**
 *
 * @author Suranga
 */
public class DOLandBuyerRequirement extends DOBuyerRequirement {

    private ArrayList<DOLocation> acceptableLocations = new ArrayList<>();
    private boolean landAreaPerchFilter;
    private double landAreaPerchMin;
    private double landAreaPerchMax;
    private boolean budgetFilter;
    private double budgetMin;
    private double budgetMax;
    private double expectedBudget;
    private boolean approvedSurveyPlan;
    private boolean foreignersOnly;
    private ArrayList<String> landShapes = new ArrayList<>();
    private boolean floodRisk;
    private ArrayList<String> application = new ArrayList<>();
    private ArrayList<String> neighbourhood = new ArrayList<>();
    private ArrayList<String> direction = new ArrayList<>();
    private ArrayList<String> noiseAndPopulation = new ArrayList<>();
    private ArrayList<String> level = new ArrayList<>();
    private ArrayList<String> views = new ArrayList<>();
    private ArrayList<String> accessRoad = new ArrayList<>();
    private ArrayList<String> utilitiesAndInfrastructure = new ArrayList<>();
    private ArrayList<String> boundaries = new ArrayList<>();
    private ArrayList<String> soilCondition = new ArrayList<>();

    public ArrayList<DOLocation> getAcceptableLocations() {
        return acceptableLocations;
    }

    public void setAcceptableLocations(ArrayList<DOLocation> acceptableLocations) {
        this.acceptableLocations = acceptableLocations;
    }

    public boolean isLandAreaPerchFilter() {
        return landAreaPerchFilter;
    }

    public void setLandAreaPerchFilter(boolean landAreaPerchFilter) {
        this.landAreaPerchFilter = landAreaPerchFilter;
    }

    public double getLandAreaPerchMin() {
        return landAreaPerchMin;
    }

    public void setLandAreaPerchMin(double landAreaPerchMin) {
        this.landAreaPerchMin = landAreaPerchMin;
    }

    public double getLandAreaPerchMax() {
        return landAreaPerchMax;
    }

    public void setLandAreaPerchMax(double landAreaPerchMax) {
        this.landAreaPerchMax = landAreaPerchMax;
    }

    public boolean isBudgetFilter() {
        return budgetFilter;
    }

    public void setBudgetFilter(boolean budgetFilter) {
        this.budgetFilter = budgetFilter;
    }

    public double getBudgetMin() {
        return budgetMin;
    }

    public void setBudgetMin(double budgetMin) {
        this.budgetMin = budgetMin;
    }

    public double getBudgetMax() {
        return budgetMax;
    }

    public void setBudgetMax(double budgetMax) {
        this.budgetMax = budgetMax;
    }

    public boolean isApprovedSurveyPlan() {
        return approvedSurveyPlan;
    }

    public void setApprovedSurveyPlan(boolean approvedSurveyPlan) {
        this.approvedSurveyPlan = approvedSurveyPlan;
    }

    public boolean isForeignersOnly() {
        return foreignersOnly;
    }

    public void setForeignersOnly(boolean foreignersOnly) {
        this.foreignersOnly = foreignersOnly;
    }

    public ArrayList<String> getLandShapes() {
        return landShapes;
    }

    public void setLandShapes(ArrayList<String> landShapes) {
        this.landShapes = landShapes;
    }

    public boolean isFloodRisk() {
        return floodRisk;
    }

    public void setFloodRisk(boolean floodRisk) {
        this.floodRisk = floodRisk;
    }

    public ArrayList<String> getApplication() {
        return application;
    }

    public void setApplication(ArrayList<String> application) {
        this.application = application;
    }

    public ArrayList<String> getNeighbourhood() {
        return neighbourhood;
    }

    public void setNeighbourhood(ArrayList<String> neighbourhood) {
        this.neighbourhood = neighbourhood;
    }

    public ArrayList<String> getDirection() {
        return direction;
    }

    public void setDirection(ArrayList<String> direction) {
        this.direction = direction;
    }

    public ArrayList<String> getNoiseAndPopulation() {
        return noiseAndPopulation;
    }

    public void setNoiseAndPopulation(ArrayList<String> noiseAndPopulation) {
        this.noiseAndPopulation = noiseAndPopulation;
    }

    public ArrayList<String> getLevel() {
        return level;
    }

    public void setLevel(ArrayList<String> level) {
        this.level = level;
    }

    public ArrayList<String> getViews() {
        return views;
    }

    public void setViews(ArrayList<String> views) {
        this.views = views;
    }

    public ArrayList<String> getAccessRoad() {
        return accessRoad;
    }

    public void setAccessRoad(ArrayList<String> accessRoad) {
        this.accessRoad = accessRoad;
    }

    public ArrayList<String> getUtilitiesAndInfrastructure() {
        return utilitiesAndInfrastructure;
    }

    public void setUtilitiesAndInfrastructure(ArrayList<String> utilitiesAndInfrastructure) {
        this.utilitiesAndInfrastructure = utilitiesAndInfrastructure;
    }

    public ArrayList<String> getBoundaries() {
        return boundaries;
    }

    public void setBoundaries(ArrayList<String> boundaries) {
        this.boundaries = boundaries;
    }

    public ArrayList<String> getSoilCondition() {
        return soilCondition;
    }

    public void setSoilCondition(ArrayList<String> soilCondition) {
        this.soilCondition = soilCondition;
    }

    public double getExpectedBudget() {
        return expectedBudget;
    }

    public void setExpectedBudget(double expectedBudget) {
        this.expectedBudget = expectedBudget;
    }

}
