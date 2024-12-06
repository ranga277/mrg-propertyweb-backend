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
    private boolean rentOrBuyingCostFilter;
    private double rentOrBuyingCostMin;
    private double rentOrBuyingCostMax;
    private boolean foreignersOnly;
    private boolean electricityFilter;
    private ArrayList<String> electricity = new ArrayList<>();
    private ArrayList<String> furnishing = new ArrayList<>();
    private boolean hotWater;
    private boolean maidsRoom;
    private boolean maidToiletAndBathroom;
    private boolean noOfFloorsFilter;
    private int noOfFloors;
    private boolean noOfRoomsFilter;
    private int noOfRooms;
    private boolean noOfBathRoomsFilter;
    private int noOfBathRooms;
    private boolean noOfParkingsFilter;
    private int noOfCoveredParkings;
    private int noOfUnCoveredParkings;
    private boolean houseDirectionFilter;
    private ArrayList<String> houseDirection = new ArrayList<>();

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

    public boolean isRentOrBuyingCostFilter() {
        return rentOrBuyingCostFilter;
    }

    public void setRentOrBuyingCostFilter(boolean rentOrBuyingCostFilter) {
        this.rentOrBuyingCostFilter = rentOrBuyingCostFilter;
    }

    public double getRentOrBuyingCostMin() {
        return rentOrBuyingCostMin;
    }

    public void setRentOrBuyingCostMin(double rentOrBuyingCostMin) {
        this.rentOrBuyingCostMin = rentOrBuyingCostMin;
    }

    public double getRentOrBuyingCostMax() {
        return rentOrBuyingCostMax;
    }

    public void setRentOrBuyingCostMax(double rentOrBuyingCostMax) {
        this.rentOrBuyingCostMax = rentOrBuyingCostMax;
    }

    public boolean isForeignersOnly() {
        return foreignersOnly;
    }

    public void setForeignersOnly(boolean foreignersOnly) {
        this.foreignersOnly = foreignersOnly;
    }

    public boolean isElectricityFilter() {
        return electricityFilter;
    }

    public void setElectricityFilter(boolean electricityFilter) {
        this.electricityFilter = electricityFilter;
    }

    public ArrayList<String> getElectricity() {
        return electricity;
    }

    public void setElectricity(ArrayList<String> electricity) {
        this.electricity = electricity;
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

    public boolean isNoOfBathRoomsFilter() {
        return noOfBathRoomsFilter;
    }

    public void setNoOfBathRoomsFilter(boolean noOfBathRoomsFilter) {
        this.noOfBathRoomsFilter = noOfBathRoomsFilter;
    }

    public int getNoOfBathRooms() {
        return noOfBathRooms;
    }

    public void setNoOfBathRooms(int noOfBathRooms) {
        this.noOfBathRooms = noOfBathRooms;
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

    public boolean isHouseDirectionFilter() {
        return houseDirectionFilter;
    }

    public void setHouseDirectionFilter(boolean houseDirectionFilter) {
        this.houseDirectionFilter = houseDirectionFilter;
    }

    public ArrayList<String> getHouseDirection() {
        return houseDirection;
    }

    public void setHouseDirection(ArrayList<String> houseDirection) {
        this.houseDirection = houseDirection;
    }

   
    

}
