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
    private String sellerId;
    private String agentId;
    private String ownership;
    private String owners;
    private String note;
    private String type;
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
    private int managementFee;
    private String rentOrSell;
    private DORentInformation rentInformation;
    private DOSellInformation sellInformation;
    private String status;
    private long createdAt;
    private long updatedAt;

    public String getProjectId() {
        return projectId;
    }

    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getSellerId() {
        return sellerId;
    }

    public void setSellerId(String sellerId) {
        this.sellerId = sellerId;
    }

    public String getAgentId() {
        return agentId;
    }

    public void setAgentId(String agentId) {
        this.agentId = agentId;
    }

    public String getOwnership() {
        return ownership;
    }

    public void setOwnership(String ownership) {
        this.ownership = ownership;
    }

    public String getOwners() {
        return owners;
    }

    public void setOwners(String owners) {
        this.owners = owners;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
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

    public int getManagementFee() {
        return managementFee;
    }

    public void setManagementFee(int managementFee) {
        this.managementFee = managementFee;
    }

    public String getRentOrSell() {
        return rentOrSell;
    }

    public void setRentOrSell(String rentOrSell) {
        this.rentOrSell = rentOrSell;
    }

    public DORentInformation getRentInformation() {
        return rentInformation;
    }

    public void setRentInformation(DORentInformation rentInformation) {
        this.rentInformation = rentInformation;
    }

    public DOSellInformation getSellInformation() {
        return sellInformation;
    }

    public void setSellInformation(DOSellInformation sellInformation) {
        this.sellInformation = sellInformation;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }

}
