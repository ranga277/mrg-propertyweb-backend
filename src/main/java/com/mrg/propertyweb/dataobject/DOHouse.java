/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataobject;

import java.util.ArrayList;

/**
 *
 * @author suranga
 */
public class DOHouse extends DOProperty {

    private String name;
    private String address;
    private String description;
    private String unitDirection;
    private String condition;
    private String views;
    private boolean maidRoom;
    private boolean maidToiletAndBathroom;
    private ArrayList<DODistance> landmarks = new ArrayList<>();
    private ArrayList<DODistance> towns = new ArrayList<>();
    private ArrayList<DODistance> busStops = new ArrayList<>();
    private ArrayList<DODistance> railwayStations = new ArrayList<>();
    private ArrayList<DODistance> metroStations = new ArrayList<>();
    private double houseAreaSqft;
    private double landAreaPerch;
    private String houseDirection;
    private ArrayList<DOHouseFloor> floors = new ArrayList<>();
    private int noOfOtherBathrooms;
    private int noOfCoveredParkings;
    private int noOfUnCoveredParkings;
    private String furniture;
    private ArrayList<DOSelect> facilities = new ArrayList<>();
    private ArrayList<DODocument> attachedPhotos = new ArrayList<>();
    private String inspectionPersonName;
    private String inspectionPersonContact;
    private String inspectionInstruction;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getUnitDirection() {
        return unitDirection;
    }

    public void setUnitDirection(String unitDirection) {
        this.unitDirection = unitDirection;
    }

    public String getCondition() {
        return condition;
    }

    public void setCondition(String condition) {
        this.condition = condition;
    }

    public String getViews() {
        return views;
    }

    public void setViews(String views) {
        this.views = views;
    }

    public boolean isMaidRoom() {
        return maidRoom;
    }

    public void setMaidRoom(boolean maidRoom) {
        this.maidRoom = maidRoom;
    }

    public boolean isMaidToiletAndBathroom() {
        return maidToiletAndBathroom;
    }

    public void setMaidToiletAndBathroom(boolean maidToiletAndBathroom) {
        this.maidToiletAndBathroom = maidToiletAndBathroom;
    }

    public ArrayList<DODistance> getLandmarks() {
        return landmarks;
    }

    public void setLandmarks(ArrayList<DODistance> landmarks) {
        this.landmarks = landmarks;
    }

    public ArrayList<DODistance> getTowns() {
        return towns;
    }

    public void setTowns(ArrayList<DODistance> towns) {
        this.towns = towns;
    }

    public ArrayList<DODistance> getBusStops() {
        return busStops;
    }

    public void setBusStops(ArrayList<DODistance> busStops) {
        this.busStops = busStops;
    }

    public ArrayList<DODistance> getRailwayStations() {
        return railwayStations;
    }

    public void setRailwayStations(ArrayList<DODistance> railwayStations) {
        this.railwayStations = railwayStations;
    }

    public ArrayList<DODistance> getMetroStations() {
        return metroStations;
    }

    public void setMetroStations(ArrayList<DODistance> metroStations) {
        this.metroStations = metroStations;
    }

    public double getHouseAreaSqft() {
        return houseAreaSqft;
    }

    public void setHouseAreaSqft(double houseAreaSqft) {
        this.houseAreaSqft = houseAreaSqft;
    }

    public double getLandAreaPerch() {
        return landAreaPerch;
    }

    public void setLandAreaPerch(double landAreaPerch) {
        this.landAreaPerch = landAreaPerch;
    }

    public String getHouseDirection() {
        return houseDirection;
    }

    public void setHouseDirection(String houseDirection) {
        this.houseDirection = houseDirection;
    }

    public ArrayList<DOHouseFloor> getFloors() {
        return floors;
    }

    public void setFloors(ArrayList<DOHouseFloor> floors) {
        this.floors = floors;
    }

    public int getNoOfOtherBathrooms() {
        return noOfOtherBathrooms;
    }

    public void setNoOfOtherBathrooms(int noOfOtherBathrooms) {
        this.noOfOtherBathrooms = noOfOtherBathrooms;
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

    public String getFurniture() {
        return furniture;
    }

    public void setFurniture(String furniture) {
        this.furniture = furniture;
    }

    public ArrayList<DODocument> getAttachedPhotos() {
        return attachedPhotos;
    }

    public void setAttachedPhotos(ArrayList<DODocument> attachedPhotos) {
        this.attachedPhotos = attachedPhotos;
    }

    public ArrayList<DOSelect> getFacilities() {
        return facilities;
    }

    public void setFacilities(ArrayList<DOSelect> facilities) {
        this.facilities = facilities;
    }

    public String getInspectionPersonName() {
        return inspectionPersonName;
    }

    public void setInspectionPersonName(String inspectionPersonName) {
        this.inspectionPersonName = inspectionPersonName;
    }

    public String getInspectionPersonContact() {
        return inspectionPersonContact;
    }

    public void setInspectionPersonContact(String inspectionPersonContact) {
        this.inspectionPersonContact = inspectionPersonContact;
    }

    public String getInspectionInstruction() {
        return inspectionInstruction;
    }

    public void setInspectionInstruction(String inspectionInstruction) {
        this.inspectionInstruction = inspectionInstruction;
    }

}
