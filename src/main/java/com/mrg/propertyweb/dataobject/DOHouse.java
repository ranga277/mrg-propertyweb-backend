/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataobject;

import com.google.gson.JsonArray;
import java.util.ArrayList;

/**
 *
 * @author suranga
 */
public class DOHouse extends DOProperty {

    private String name;
    private String addressAssessmentNo;
    private String addressStreetName;
    private String addressTown;
    private String description;
    private String localAuthorityArea;
    private ArrayList<DODistance> landmarks = new ArrayList<>();
    private ArrayList<DODistance> towns = new ArrayList<>();
    private ArrayList<DODistance> busStops = new ArrayList<>();
    private ArrayList<DODistance> railwayStations = new ArrayList<>();
    private ArrayList<DODistance> metroStations = new ArrayList<>();
    private double houseAreaSqft;
    private double landAreaPerch;
    private String houseDirection;
    private String condition;
    private String accessRoad;
    private double roadWidth;
    private ArrayList<String> application = new ArrayList<>();
    private ArrayList<String> views = new ArrayList<>();
    private int noOfFloors;
    private ArrayList<DOHouseFloor> floors = new ArrayList<>();
    private int noOfBedrooms;
    private int noOfACs;
    private int noOfAttachedBathrooms;
    private int noOfCommonBathrooms;
    private int noOfOtherRooms;
    private boolean petsAllowed;
    private String petsAllowedCondition;
    private int noOfCoveredParkings;
    private int noOfUnCoveredParkings;
    private String furniture;
    private ArrayList<String> hotWater = new ArrayList<>();
    private long yearOfConstruction;
    private String electricity;
    private boolean solar;
    private String solarType;
    private int solarPowerValue;

    JsonArray livingAndCommonAreas;
    JsonArray bedroomsAndBathrooms;
    JsonArray kitchenAndDining;
    JsonArray laundryAndStorage;
    JsonArray staffAndServiceQuarters;
    JsonArray securityAndSafety;
    JsonArray utilityAndTechnology;
    JsonArray additionalFeatures;
    JsonArray outdoorAndInfrastructure;

    private ArrayList<DODocument> attachedPhotos = new ArrayList<>();
    private ArrayList<DODocument> attachedVideos = new ArrayList<>();
    private String inspectionPersonName;
    private String inspectionPersonContact;
    private String inspectionInstruction;
    private boolean houseAtLandValue;
    private boolean landAvailable;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddressAssessmentNo() {
        return addressAssessmentNo;
    }

    public void setAddressAssessmentNo(String addressAssessmentNo) {
        this.addressAssessmentNo = addressAssessmentNo;
    }

    public String getAddressStreetName() {
        return addressStreetName;
    }

    public void setAddressStreetName(String addressStreetName) {
        this.addressStreetName = addressStreetName;
    }

    public String getAddressTown() {
        return addressTown;
    }

    public void setAddressTown(String addressTown) {
        this.addressTown = addressTown;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLocalAuthorityArea() {
        return localAuthorityArea;
    }

    public void setLocalAuthorityArea(String localAuthorityArea) {
        this.localAuthorityArea = localAuthorityArea;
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

    public String getCondition() {
        return condition;
    }

    public void setCondition(String condition) {
        this.condition = condition;
    }

    public String getAccessRoad() {
        return accessRoad;
    }

    public void setAccessRoad(String accessRoad) {
        this.accessRoad = accessRoad;
    }

    public double getRoadWidth() {
        return roadWidth;
    }

    public void setRoadWidth(double roadWidth) {
        this.roadWidth = roadWidth;
    }

    public ArrayList<String> getApplication() {
        return application;
    }

    public void setApplication(ArrayList<String> application) {
        this.application = application;
    }

    public ArrayList<String> getViews() {
        return views;
    }

    public void setViews(ArrayList<String> views) {
        this.views = views;
    }

    public int getNoOfFloors() {
        return noOfFloors;
    }

    public void setNoOfFloors(int noOfFloors) {
        this.noOfFloors = noOfFloors;
    }

    public ArrayList<DOHouseFloor> getFloors() {
        return floors;
    }

    public void setFloors(ArrayList<DOHouseFloor> floors) {
        this.floors = floors;
    }

    public int getNoOfBedrooms() {
        return noOfBedrooms;
    }

    public void setNoOfBedrooms(int noOfBedrooms) {
        this.noOfBedrooms = noOfBedrooms;
    }

    public int getNoOfACs() {
        return noOfACs;
    }

    public void setNoOfACs(int noOfACs) {
        this.noOfACs = noOfACs;
    }

    public int getNoOfAttachedBathrooms() {
        return noOfAttachedBathrooms;
    }

    public void setNoOfAttachedBathrooms(int noOfAttachedBathrooms) {
        this.noOfAttachedBathrooms = noOfAttachedBathrooms;
    }

    public int getNoOfCommonBathrooms() {
        return noOfCommonBathrooms;
    }

    public void setNoOfCommonBathrooms(int noOfCommonBathrooms) {
        this.noOfCommonBathrooms = noOfCommonBathrooms;
    }

    public int getNoOfOtherRooms() {
        return noOfOtherRooms;
    }

    public void setNoOfOtherRooms(int noOfOtherRooms) {
        this.noOfOtherRooms = noOfOtherRooms;
    }

    public boolean isPetsAllowed() {
        return petsAllowed;
    }

    public void setPetsAllowed(boolean petsAllowed) {
        this.petsAllowed = petsAllowed;
    }

    public String getPetsAllowedCondition() {
        return petsAllowedCondition;
    }

    public void setPetsAllowedCondition(String petsAllowedCondition) {
        this.petsAllowedCondition = petsAllowedCondition;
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

    public ArrayList<String> getHotWater() {
        return hotWater;
    }

    public void setHotWater(ArrayList<String> hotWater) {
        this.hotWater = hotWater;
    }

    public long getYearOfConstruction() {
        return yearOfConstruction;
    }

    public void setYearOfConstruction(long yearOfConstruction) {
        this.yearOfConstruction = yearOfConstruction;
    }

    public String getElectricity() {
        return electricity;
    }

    public void setElectricity(String electricity) {
        this.electricity = electricity;
    }

    public boolean isSolar() {
        return solar;
    }

    public void setSolar(boolean solar) {
        this.solar = solar;
    }

    public String getSolarType() {
        return solarType;
    }

    public void setSolarType(String solarType) {
        this.solarType = solarType;
    }

    public int getSolarPowerValue() {
        return solarPowerValue;
    }

    public void setSolarPowerValue(int solarPowerValue) {
        this.solarPowerValue = solarPowerValue;
    }

    public JsonArray getLivingAndCommonAreas() {
        return livingAndCommonAreas;
    }

    public void setLivingAndCommonAreas(JsonArray livingAndCommonAreas) {
        this.livingAndCommonAreas = livingAndCommonAreas;
    }

    public JsonArray getBedroomsAndBathrooms() {
        return bedroomsAndBathrooms;
    }

    public void setBedroomsAndBathrooms(JsonArray bedroomsAndBathrooms) {
        this.bedroomsAndBathrooms = bedroomsAndBathrooms;
    }

    public JsonArray getKitchenAndDining() {
        return kitchenAndDining;
    }

    public void setKitchenAndDining(JsonArray kitchenAndDining) {
        this.kitchenAndDining = kitchenAndDining;
    }

    public JsonArray getLaundryAndStorage() {
        return laundryAndStorage;
    }

    public void setLaundryAndStorage(JsonArray laundryAndStorage) {
        this.laundryAndStorage = laundryAndStorage;
    }

    public JsonArray getStaffAndServiceQuarters() {
        return staffAndServiceQuarters;
    }

    public void setStaffAndServiceQuarters(JsonArray staffAndServiceQuarters) {
        this.staffAndServiceQuarters = staffAndServiceQuarters;
    }

    public JsonArray getSecurityAndSafety() {
        return securityAndSafety;
    }

    public void setSecurityAndSafety(JsonArray securityAndSafety) {
        this.securityAndSafety = securityAndSafety;
    }

    public JsonArray getUtilityAndTechnology() {
        return utilityAndTechnology;
    }

    public void setUtilityAndTechnology(JsonArray utilityAndTechnology) {
        this.utilityAndTechnology = utilityAndTechnology;
    }

    public JsonArray getAdditionalFeatures() {
        return additionalFeatures;
    }

    public void setAdditionalFeatures(JsonArray additionalFeatures) {
        this.additionalFeatures = additionalFeatures;
    }

    public JsonArray getOutdoorAndInfrastructure() {
        return outdoorAndInfrastructure;
    }

    public void setOutdoorAndInfrastructure(JsonArray outdoorAndInfrastructure) {
        this.outdoorAndInfrastructure = outdoorAndInfrastructure;
    }

    public ArrayList<DODocument> getAttachedPhotos() {
        return attachedPhotos;
    }

    public void setAttachedPhotos(ArrayList<DODocument> attachedPhotos) {
        this.attachedPhotos = attachedPhotos;
    }

    public ArrayList<DODocument> getAttachedVideos() {
        return attachedVideos;
    }

    public void setAttachedVideos(ArrayList<DODocument> attachedVideos) {
        this.attachedVideos = attachedVideos;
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

    public boolean isHouseAtLandValue() {
        return houseAtLandValue;
    }

    public void setHouseAtLandValue(boolean houseAtLandValue) {
        this.houseAtLandValue = houseAtLandValue;
    }

    public boolean isLandAvailable() {
        return landAvailable;
    }

    public void setLandAvailable(boolean landAvailable) {
        this.landAvailable = landAvailable;
    }
    

}
