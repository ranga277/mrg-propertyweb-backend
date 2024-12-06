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
public class DOApartmentBuyerRequirement extends DOBuyerRequirement {

    private ArrayList<DOLocation> acceptableLocations = new ArrayList<>();
    private String preferedProjectId;
    private boolean lookForOther;
    private boolean rentOrBuyingCostFilter;
    private double rentOrBuyingCostMin;
    private double rentOrBuyingCostMax;
    private boolean sqftAreaFilter;
    private double sqftAreaMin;
    private double sqftAreaMax;
    private boolean foreignersOnly;
    private ArrayList<String> furnishing = new ArrayList<>();
    private boolean noOfRoomsFilter;
    private int noOfRooms;
    private boolean noOfAttachedBathroomsFilter;
    private int noOfAttachedBathrooms;

    private boolean noOfParkingsFilter;
    private int noOfParkings;

    private boolean unitDirectionFilter;
    private ArrayList<String> unitDirection = new ArrayList<>();

    private boolean conditionFilter;
    private ArrayList<String> condition = new ArrayList<>();

    private boolean viewsFilter;
    private ArrayList<String> views = new ArrayList<>();

    private boolean maidsRoom;
    private boolean maidToiletAndBathroom;

    public ArrayList<DOLocation> getAcceptableLocations() {
        return acceptableLocations;
    }

    public void setAcceptableLocations(ArrayList<DOLocation> acceptableLocations) {
        this.acceptableLocations = acceptableLocations;
    }

    public String getPreferedProjectId() {
        return preferedProjectId;
    }

    public void setPreferedProjectId(String preferedProjectId) {
        this.preferedProjectId = preferedProjectId;
    }

    public boolean isLookForOther() {
        return lookForOther;
    }

    public void setLookForOther(boolean lookForOther) {
        this.lookForOther = lookForOther;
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

    public boolean isForeignersOnly() {
        return foreignersOnly;
    }

    public void setForeignersOnly(boolean foreignersOnly) {
        this.foreignersOnly = foreignersOnly;
    }

    public ArrayList<String> getFurnishing() {
        return furnishing;
    }

    public void setFurnishing(ArrayList<String> furnishing) {
        this.furnishing = furnishing;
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

    public int getNoOfParkings() {
        return noOfParkings;
    }

    public void setNoOfParkings(int noOfParkings) {
        this.noOfParkings = noOfParkings;
    }

    public boolean isUnitDirectionFilter() {
        return unitDirectionFilter;
    }

    public void setUnitDirectionFilter(boolean unitDirectionFilter) {
        this.unitDirectionFilter = unitDirectionFilter;
    }

    public ArrayList<String> getUnitDirection() {
        return unitDirection;
    }

    public void setUnitDirection(ArrayList<String> unitDirection) {
        this.unitDirection = unitDirection;
    }

    public boolean isConditionFilter() {
        return conditionFilter;
    }

    public void setConditionFilter(boolean conditionFilter) {
        this.conditionFilter = conditionFilter;
    }

    public ArrayList<String> getCondition() {
        return condition;
    }

    public void setCondition(ArrayList<String> condition) {
        this.condition = condition;
    }

    public boolean isViewsFilter() {
        return viewsFilter;
    }

    public void setViewsFilter(boolean viewsFilter) {
        this.viewsFilter = viewsFilter;
    }

    public ArrayList<String> getViews() {
        return views;
    }

    public void setViews(ArrayList<String> views) {
        this.views = views;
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

}
