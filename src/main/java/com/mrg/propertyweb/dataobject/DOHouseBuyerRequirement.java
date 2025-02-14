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
public class DOHouseBuyerRequirement extends DOBuyerRequirement {

    private ArrayList<DOLocation> acceptableLocations = new ArrayList<>();
    private boolean sqftAreaFilter;
    private double sqftAreaMin;
    private double sqftAreaMax;
    private boolean landAreaPerchFilter;
    private double landAreaPerchMin;
    private double landAreaPerchMax;
    private boolean budgetFilter;
    private double budgetMin;
    private double budgetMax;
    private double expectedBudget;
    private String age;
    private boolean foreignersOnly;
    private ArrayList<String> electricity = new ArrayList<>();
    private ArrayList<String> condition = new ArrayList<>();
    private ArrayList<String> application = new ArrayList<>();
    private ArrayList<String> houseDirection = new ArrayList<>();
    private ArrayList<String> views = new ArrayList<>();
    private ArrayList<String> accessRoad = new ArrayList<>();
    private ArrayList<String> furnishing = new ArrayList<>();
    private boolean hotWater;
    private boolean maidsRoom;
    private boolean maidToiletAndBathroom;
    private boolean noOfFloorsFilter;
    private int noOfFloors;
    private boolean noOfRoomsFilter;
    private int noOfRooms;
    private boolean noOfAttachedBathroomsFilter;
    private int noOfAttachedBathrooms;
    private boolean noOfParkingsFilter;
    private int noOfCoveredParkings;
    private int noOfUnCoveredParkings;

    public ArrayList<DOLocation> getAcceptableLocations() {
        return acceptableLocations;
    }

    public void setAcceptableLocations(ArrayList<DOLocation> acceptableLocations) {
        this.acceptableLocations = acceptableLocations;
    }

    public boolean isSqftAreaFilter() {
        return sqftAreaFilter;
    }

    public void setSqftAreaFilter(boolean sqftAreaFilter) {
        this.sqftAreaFilter = sqftAreaFilter;
    }

    public double getSqftAreaMin() {
        return sqftAreaMin;
    }

    public void setSqftAreaMin(double sqftAreaMin) {
        this.sqftAreaMin = sqftAreaMin;
    }

    public double getSqftAreaMax() {
        return sqftAreaMax;
    }

    public void setSqftAreaMax(double sqftAreaMax) {
        this.sqftAreaMax = sqftAreaMax;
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

    public double getExpectedBudget() {
        return expectedBudget;
    }

    public void setExpectedBudget(double expectedBudget) {
        this.expectedBudget = expectedBudget;
    }

    public String getAge() {
        return age;
    }

    public void setAge(String age) {
        this.age = age;
    }

    public boolean isForeignersOnly() {
        return foreignersOnly;
    }

    public void setForeignersOnly(boolean foreignersOnly) {
        this.foreignersOnly = foreignersOnly;
    }

    public ArrayList<String> getElectricity() {
        return electricity;
    }

    public void setElectricity(ArrayList<String> electricity) {
        this.electricity = electricity;
    }

    public ArrayList<String> getCondition() {
        return condition;
    }

    public void setCondition(ArrayList<String> condition) {
        this.condition = condition;
    }

    public ArrayList<String> getApplication() {
        return application;
    }

    public void setApplication(ArrayList<String> application) {
        this.application = application;
    }

    public ArrayList<String> getHouseDirection() {
        return houseDirection;
    }

    public void setHouseDirection(ArrayList<String> houseDirection) {
        this.houseDirection = houseDirection;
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

    public ArrayList<String> getFurnishing() {
        return furnishing;
    }

    public void setFurnishing(ArrayList<String> furnishing) {
        this.furnishing = furnishing;
    }

    public boolean isHotWater() {
        return hotWater;
    }

    public void setHotWater(boolean hotWater) {
        this.hotWater = hotWater;
    }

    public boolean isMaidsRoom() {
        return maidsRoom;
    }

    public void setMaidsRoom(boolean maidsRoom) {
        this.maidsRoom = maidsRoom;
    }

    public boolean isMaidToiletAndBathroom() {
        return maidToiletAndBathroom;
    }

    public void setMaidToiletAndBathroom(boolean maidToiletAndBathroom) {
        this.maidToiletAndBathroom = maidToiletAndBathroom;
    }

    public boolean isNoOfFloorsFilter() {
        return noOfFloorsFilter;
    }

    public void setNoOfFloorsFilter(boolean noOfFloorsFilter) {
        this.noOfFloorsFilter = noOfFloorsFilter;
    }

    public int getNoOfFloors() {
        return noOfFloors;
    }

    public void setNoOfFloors(int noOfFloors) {
        this.noOfFloors = noOfFloors;
    }

    public boolean isNoOfRoomsFilter() {
        return noOfRoomsFilter;
    }

    public void setNoOfRoomsFilter(boolean noOfRoomsFilter) {
        this.noOfRoomsFilter = noOfRoomsFilter;
    }

    public int getNoOfRooms() {
        return noOfRooms;
    }

    public void setNoOfRooms(int noOfRooms) {
        this.noOfRooms = noOfRooms;
    }

    public boolean isNoOfAttachedBathroomsFilter() {
        return noOfAttachedBathroomsFilter;
    }

    public void setNoOfAttachedBathroomsFilter(boolean noOfAttachedBathroomsFilter) {
        this.noOfAttachedBathroomsFilter = noOfAttachedBathroomsFilter;
    }

    public int getNoOfAttachedBathrooms() {
        return noOfAttachedBathrooms;
    }

    public void setNoOfAttachedBathrooms(int noOfAttachedBathrooms) {
        this.noOfAttachedBathrooms = noOfAttachedBathrooms;
    }

    public boolean isNoOfParkingsFilter() {
        return noOfParkingsFilter;
    }

    public void setNoOfParkingsFilter(boolean noOfParkingsFilter) {
        this.noOfParkingsFilter = noOfParkingsFilter;
    }

    public int getNoOfCoveredParkings() {
        return noOfCoveredParkings;
    }

    public void setNoOfCoveredParkings(int noOfCoveredParkings) {
        this.noOfCoveredParkings = noOfCoveredParkings;
    }

    public int getNoOfUnCoveredParkings() {
        return noOfUnCoveredParkings;
    }

    public void setNoOfUnCoveredParkings(int noOfUnCoveredParkings) {
        this.noOfUnCoveredParkings = noOfUnCoveredParkings;
    }


}
