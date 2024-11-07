/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataobject;

/**
 *
 * @author Suranga
 */
import java.util.ArrayList;

/**
 *
 * @author Suranga
 */
public class DOBuyerRequirement {

    private String name;
    private String type;
    private String requirement;
    private String preferedProjectId;
    private boolean lookForOther;
    private int noOfRooms;
    private ArrayList<DOLocation> acceptableLocations = new ArrayList<>();
    private double rentOrBuyingCostMin;
    private double rentOrBuyingCostMax;
    private int noOfAttachedBathrooms;
    private ArrayList<String> furnishing = new ArrayList<>();
    private double sqftAreaMin;
    private double sqftAreaMax;
    private int noOfParkings;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getRequirement() {
        return requirement;
    }

    public void setRequirement(String requirement) {
        this.requirement = requirement;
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

    public int getNoOfRooms() {
        return noOfRooms;
    }

    public void setNoOfRooms(int noOfRooms) {
        this.noOfRooms = noOfRooms;
    }

    public ArrayList<DOLocation> getAcceptableLocations() {
        return acceptableLocations;
    }

    public void setAcceptableLocations(ArrayList<DOLocation> acceptableLocations) {
        this.acceptableLocations = acceptableLocations;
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

    public int getNoOfAttachedBathrooms() {
        return noOfAttachedBathrooms;
    }

    public void setNoOfAttachedBathrooms(int noOfAttachedBathrooms) {
        this.noOfAttachedBathrooms = noOfAttachedBathrooms;
    }

    public ArrayList<String> getFurnishing() {
        return furnishing;
    }

    public void setFurnishing(ArrayList<String> furnishing) {
        this.furnishing = furnishing;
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

    public int getNoOfParkings() {
        return noOfParkings;
    }

    public void setNoOfParkings(int noOfParkings) {
        this.noOfParkings = noOfParkings;
    }

}
