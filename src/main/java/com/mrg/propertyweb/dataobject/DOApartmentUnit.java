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
public class DOApartmentUnit extends DOProperty {

    private String projectId;
    private String projectName;
    private String addressTown;
    private String description;
    private String localAuthorityArea;
    private String unitNo;
    private int noOfUnitsOnFloor;
    private String towerNoOrName;
    private String floorNo;
    private int noOfRooms;
    private int noOfACs;
    private int noOfAttachedBathrooms;
    private int noOfCommonBathrooms;
    private double unitAreaSqft;
    private int noOfBalconies;
    private String unitDirection;
    private String condition;
    private String furniture;
    private boolean maidRoom;
    private boolean maidToiletAndBathroom;
    private int noOfParkings;
    private ArrayList<DOApartmentUnitParking> parkings = new ArrayList<>();
    private ArrayList<DODocument> unitLayouts = new ArrayList<>();
    private ArrayList<DODocument> attachedPhotos = new ArrayList<>();
    private ArrayList<DODocument> attachedVideos = new ArrayList<>();
    private String occupation;
    private String inspectionPersonName;
    private String inspectionPersonContact;
    private String inspectionInstruction;
    private ArrayList<String> views = new ArrayList<>();
    private long yearOfConstruction;

    public String getProjectId() {
        return projectId;
    }

    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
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

    public String getUnitNo() {
        return unitNo;
    }

    public void setUnitNo(String unitNo) {
        this.unitNo = unitNo;
    }

    public int getNoOfUnitsOnFloor() {
        return noOfUnitsOnFloor;
    }

    public void setNoOfUnitsOnFloor(int noOfUnitsOnFloor) {
        this.noOfUnitsOnFloor = noOfUnitsOnFloor;
    }

    public String getTowerNoOrName() {
        return towerNoOrName;
    }

    public void setTowerNoOrName(String towerNoOrName) {
        this.towerNoOrName = towerNoOrName;
    }

    public String getFloorNo() {
        return floorNo;
    }

    public void setFloorNo(String floorNo) {
        this.floorNo = floorNo;
    }

    public int getNoOfRooms() {
        return noOfRooms;
    }

    public void setNoOfRooms(int noOfRooms) {
        this.noOfRooms = noOfRooms;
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

    public double getUnitAreaSqft() {
        return unitAreaSqft;
    }

    public void setUnitAreaSqft(double unitAreaSqft) {
        this.unitAreaSqft = unitAreaSqft;
    }

    public int getNoOfBalconies() {
        return noOfBalconies;
    }

    public void setNoOfBalconies(int noOfBalconies) {
        this.noOfBalconies = noOfBalconies;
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

    public String getFurniture() {
        return furniture;
    }

    public void setFurniture(String furniture) {
        this.furniture = furniture;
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

    public int getNoOfParkings() {
        return noOfParkings;
    }

    public void setNoOfParkings(int noOfParkings) {
        this.noOfParkings = noOfParkings;
    }

    public ArrayList<DOApartmentUnitParking> getParkings() {
        return parkings;
    }

    public void setParkings(ArrayList<DOApartmentUnitParking> parkings) {
        this.parkings = parkings;
    }

    public ArrayList<DODocument> getUnitLayouts() {
        return unitLayouts;
    }

    public void setUnitLayouts(ArrayList<DODocument> unitLayouts) {
        this.unitLayouts = unitLayouts;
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

    public String getOccupation() {
        return occupation;
    }

    public void setOccupation(String occupation) {
        this.occupation = occupation;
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

    public ArrayList<String> getViews() {
        return views;
    }

    public void setViews(ArrayList<String> views) {
        this.views = views;
    }

    public long getYearOfConstruction() {
        return yearOfConstruction;
    }

    public void setYearOfConstruction(long yearOfConstruction) {
        this.yearOfConstruction = yearOfConstruction;
    }

}
