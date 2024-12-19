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
public class DOSellerListItem {

    private String sellerId;
    private String fullName;
    private String email;
    private String primaryContactNumber;
    private JsonArray otherContactNumbers;
    private String whatsAppNumber;
    private String address;
    private String city;
    private String country;
    private String idNumber;
    private String idType;
    private String overseasNumber;
    private String secondEmail;
    private String sourceType;
    private long dateOfAdvertisement;
    private boolean directContact;
    private String note;
    private String remark;
    private String status;
    private long createdAt;
    private long updatedAt;
    private int noOfProperties;

    public String getSellerId() {
        return sellerId;
    }

    public void setSellerId(String sellerId) {
        this.sellerId = sellerId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPrimaryContactNumber() {
        return primaryContactNumber;
    }

    public void setPrimaryContactNumber(String primaryContactNumber) {
        this.primaryContactNumber = primaryContactNumber;
    }

    public JsonArray getOtherContactNumbers() {
        return otherContactNumbers;
    }

    public void setOtherContactNumbers(JsonArray otherContactNumbers) {
        this.otherContactNumbers = otherContactNumbers;
    }

    public String getWhatsAppNumber() {
        return whatsAppNumber;
    }

    public void setWhatsAppNumber(String whatsAppNumber) {
        this.whatsAppNumber = whatsAppNumber;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getIdNumber() {
        return idNumber;
    }

    public void setIdNumber(String idNumber) {
        this.idNumber = idNumber;
    }

    public String getIdType() {
        return idType;
    }

    public void setIdType(String idType) {
        this.idType = idType;
    }

    public String getOverseasNumber() {
        return overseasNumber;
    }

    public void setOverseasNumber(String overseasNumber) {
        this.overseasNumber = overseasNumber;
    }

    public String getSecondEmail() {
        return secondEmail;
    }

    public void setSecondEmail(String secondEmail) {
        this.secondEmail = secondEmail;
    }

    public String getSourceType() {
        return sourceType;
    }

    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }

    public long getDateOfAdvertisement() {
        return dateOfAdvertisement;
    }

    public void setDateOfAdvertisement(long dateOfAdvertisement) {
        this.dateOfAdvertisement = dateOfAdvertisement;
    }

    public boolean isDirectContact() {
        return directContact;
    }

    public void setDirectContact(boolean directContact) {
        this.directContact = directContact;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getNoOfProperties() {
        return noOfProperties;
    }

    public void setNoOfProperties(int noOfProperties) {
        this.noOfProperties = noOfProperties;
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
