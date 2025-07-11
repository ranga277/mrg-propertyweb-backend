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
public class DOLand extends DOProperty {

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
    private boolean approvedSurveyPlan;
    private long approvedDate;
    private double landAreaPerch;
    private String direction;
    private String landShape;
    private String soilCondition;
    private String accessRoad;
    private double roadWidth;
    private ArrayList<String> application = new ArrayList<>();
    private boolean mainRoadFacing;
    private String neighbourhood;
    private String noiseAndPopulation;
    private String level;
    private int levelDifference;
    private boolean floodRisk;
    private ArrayList<String> views = new ArrayList<>();
    private ArrayList<DOSelect> boundaries = new ArrayList<>();
    private String comment;
    private ArrayList<DOSelect> utilitiesAndInfrastructure = new ArrayList<>();
    private ArrayList<DODocument> attachedPhotos = new ArrayList<>();
    private ArrayList<DODocument> attachedVideos = new ArrayList<>();
    private String inspectionPersonName;
    private String inspectionPersonContact;
    private String inspectionInstruction;
    private String permittedUse;
    private String roadFrontage;
    private double pricePerPerch;
    private double totalValue;
    private boolean houseAtLandValue;
    private boolean houseAvailable;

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

    public boolean isApprovedSurveyPlan() {
        return approvedSurveyPlan;
    }

    public void setApprovedSurveyPlan(boolean approvedSurveyPlan) {
        this.approvedSurveyPlan = approvedSurveyPlan;
    }

    public long getApprovedDate() {
        return approvedDate;
    }

    public void setApprovedDate(long approvedDate) {
        this.approvedDate = approvedDate;
    }

    public double getLandAreaPerch() {
        return landAreaPerch;
    }

    public void setLandAreaPerch(double landAreaPerch) {
        this.landAreaPerch = landAreaPerch;
    }

    public String getDirection() {
        return direction;
    }

    public void setDirection(String direction) {
        this.direction = direction;
    }

    public String getLandShape() {
        return landShape;
    }

    public void setLandShape(String landShape) {
        this.landShape = landShape;
    }

    public String getSoilCondition() {
        return soilCondition;
    }

    public void setSoilCondition(String soilCondition) {
        this.soilCondition = soilCondition;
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

    public boolean isMainRoadFacing() {
        return mainRoadFacing;
    }

    public void setMainRoadFacing(boolean mainRoadFacing) {
        this.mainRoadFacing = mainRoadFacing;
    }

    public String getNeighbourhood() {
        return neighbourhood;
    }

    public void setNeighbourhood(String neighbourhood) {
        this.neighbourhood = neighbourhood;
    }

    public String getNoiseAndPopulation() {
        return noiseAndPopulation;
    }

    public void setNoiseAndPopulation(String noiseAndPopulation) {
        this.noiseAndPopulation = noiseAndPopulation;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public int getLevelDifference() {
        return levelDifference;
    }

    public void setLevelDifference(int levelDifference) {
        this.levelDifference = levelDifference;
    }

    public boolean isFloodRisk() {
        return floodRisk;
    }

    public void setFloodRisk(boolean floodRisk) {
        this.floodRisk = floodRisk;
    }

    public ArrayList<String> getViews() {
        return views;
    }

    public void setViews(ArrayList<String> views) {
        this.views = views;
    }

    public ArrayList<DOSelect> getBoundaries() {
        return boundaries;
    }

    public void setBoundaries(ArrayList<DOSelect> boundaries) {
        this.boundaries = boundaries;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public ArrayList<DOSelect> getUtilitiesAndInfrastructure() {
        return utilitiesAndInfrastructure;
    }

    public void setUtilitiesAndInfrastructure(ArrayList<DOSelect> utilitiesAndInfrastructure) {
        this.utilitiesAndInfrastructure = utilitiesAndInfrastructure;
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

    public String getPermittedUse() {
        return permittedUse;
    }

    public void setPermittedUse(String permittedUse) {
        this.permittedUse = permittedUse;
    }

    public String getRoadFrontage() {
        return roadFrontage;
    }

    public void setRoadFrontage(String roadFrontage) {
        this.roadFrontage = roadFrontage;
    }

    public double getPricePerPerch() {
        return pricePerPerch;
    }

    public void setPricePerPerch(double pricePerPerch) {
        this.pricePerPerch = pricePerPerch;
    }

    public double getTotalValue() {
        return totalValue;
    }

    public void setTotalValue(double totalValue) {
        this.totalValue = totalValue;
    }

    public boolean isHouseAtLandValue() {
        return houseAtLandValue;
    }

    public void setHouseAtLandValue(boolean houseAtLandValue) {
        this.houseAtLandValue = houseAtLandValue;
    }

    public boolean isHouseAvailable() {
        return houseAvailable;
    }

    public void setHouseAvailable(boolean houseAvailable) {
        this.houseAvailable = houseAvailable;
    }

}
