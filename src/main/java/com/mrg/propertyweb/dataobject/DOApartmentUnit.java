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
    private String unitNo;
    private int noOfUnitsOnFloor;
    private String towerNoOrName;
    private int floorNo;
    private int noOfRooms;
    private int noOfACs;
    private int noOfAttachedBathrooms;
    private int noOfCommonBathrooms;
    private double unitAreaSqft;
    private int noOfBalconies;
    private String furniture;
    private int noOfParkings;
    private ArrayList<DOApartmentUnitParking> parkings = new ArrayList<>();
    private ArrayList<DODocument> unitLayouts = new ArrayList<>();
    private ArrayList<DODocument> attachedPhotos = new ArrayList<>();
    private String inspectionPersonName;
    private String inspectionPersonContact; 

    public String getProjectId() {
        return projectId;
    }

    public void setProjectId(String projectId) {
        this.projectId = projectId;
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

    public int getFloorNo() {
        return floorNo;
    }

    public void setFloorNo(int floorNo) {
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

    public String getFurniture() {
        return furniture;
    }

    public void setFurniture(String furniture) {
        this.furniture = furniture;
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

}
