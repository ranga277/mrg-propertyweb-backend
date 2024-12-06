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
public class DOApartmentProject extends DOApartmentProjectListItem {

    private String additionalNotes;
    private String garbageCollection;
    private String petFriendly;
    private boolean waterSump;
    private boolean pressurePump;
    private ArrayList<DODistance> landmarks = new ArrayList<>();
    private ArrayList<DODistance> towns = new ArrayList<>();
    private ArrayList<DODistance> busStops = new ArrayList<>();
    private ArrayList<DODistance> railwayStations = new ArrayList<>();
    private ArrayList<DODistance> metroStations = new ArrayList<>();
    private String standByGenerator;
    private ArrayList<DOSelect> parking = new ArrayList<>();
    private ArrayList<DOTower> towers = new ArrayList<>();
    private ArrayList<DOSelect> commonFacilities = new ArrayList<>();
    private ArrayList<DOSelect> additionalFeatures = new ArrayList<>();
    private ArrayList<DOSelect> deeds = new ArrayList<>();

    public String getAdditionalNotes() {
        return additionalNotes;
    }

    public void setAdditionalNotes(String additionalNotes) {
        this.additionalNotes = additionalNotes;
    }

    public String getGarbageCollection() {
        return garbageCollection;
    }

    public void setGarbageCollection(String garbageCollection) {
        this.garbageCollection = garbageCollection;
    }

    public String getPetFriendly() {
        return petFriendly;
    }

    public void setPetFriendly(String petFriendly) {
        this.petFriendly = petFriendly;
    }

    public boolean isWaterSump() {
        return waterSump;
    }

    public void setWaterSump(boolean waterSump) {
        this.waterSump = waterSump;
    }

    public boolean isPressurePump() {
        return pressurePump;
    }

    public void setPressurePump(boolean pressurePump) {
        this.pressurePump = pressurePump;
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

    public String getStandByGenerator() {
        return standByGenerator;
    }

    public void setStandByGenerator(String standByGenerator) {
        this.standByGenerator = standByGenerator;
    }

    public ArrayList<DOSelect> getParking() {
        return parking;
    }

    public void setParking(ArrayList<DOSelect> parking) {
        this.parking = parking;
    }

    public ArrayList<DOTower> getTowers() {
        return towers;
    }

    public void setTowers(ArrayList<DOTower> towers) {
        this.towers = towers;
    }

    public ArrayList<DOSelect> getCommonFacilities() {
        return commonFacilities;
    }

    public void setCommonFacilities(ArrayList<DOSelect> commonFacilities) {
        this.commonFacilities = commonFacilities;
    }

    public ArrayList<DOSelect> getAdditionalFeatures() {
        return additionalFeatures;
    }

    public void setAdditionalFeatures(ArrayList<DOSelect> additionalFeatures) {
        this.additionalFeatures = additionalFeatures;
    }

    public ArrayList<DOSelect> getDeeds() {
        return deeds;
    }

    public void setDeeds(ArrayList<DOSelect> deeds) {
        this.deeds = deeds;
    }

}
