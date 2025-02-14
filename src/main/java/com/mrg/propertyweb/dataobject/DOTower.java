/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataobject;

import com.google.gson.JsonArray;

/**
 *
 * @author suranga
 */
public class DOTower {

    private String name;
    private String deedStatus;
    private int noOfFloors;
    private int unitsPerFloor;
    private int noOfElevators;
    private JsonArray features;
    private long yearOfConstruction;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDeedStatus() {
        return deedStatus;
    }

    public void setDeedStatus(String deedStatus) {
        this.deedStatus = deedStatus;
    }

    public int getNoOfFloors() {
        return noOfFloors;
    }

    public void setNoOfFloors(int noOfFloors) {
        this.noOfFloors = noOfFloors;
    }

    public int getUnitsPerFloor() {
        return unitsPerFloor;
    }

    public void setUnitsPerFloor(int unitsPerFloor) {
        this.unitsPerFloor = unitsPerFloor;
    }

    public int getNoOfElevators() {
        return noOfElevators;
    }

    public void setNoOfElevators(int noOfElevators) {
        this.noOfElevators = noOfElevators;
    }

    public JsonArray getFeatures() {
        return features;
    }

    public void setFeatures(JsonArray features) {
        this.features = features;
    }

    public long getYearOfConstruction() {
        return yearOfConstruction;
    }

    public void setYearOfConstruction(long yearOfConstruction) {
        this.yearOfConstruction = yearOfConstruction;
    }

}
