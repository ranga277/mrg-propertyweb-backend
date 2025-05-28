/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataobject;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

/**
 *
 * @author suranga
 */
public class DOSellerListItem {

    private String sellerId;
    private String type;
    private String salutation;
    private String fullName;
    private String authorizedPerson;
    private String primaryContactNumber;
    private boolean sameAsMobile;
    private String whatsAppNumber;
    private JsonArray otherContactNumbers;
    private JsonArray emails;
    private String address;
    private String sourceType;
    private JsonObject sourceData;
    private long dateOfAdvertisement;
    private JsonObject overseasNumber;
    private boolean directContact;
    private boolean broker;
    private String note;
    private String city;
    private String country;
    private boolean isIdNumberAvailable;
    private String idNumber;
    private String idType;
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

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getSalutation() {
        return salutation;
    }

    public void setSalutation(String salutation) {
        this.salutation = salutation;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getAuthorizedPerson() {
        return authorizedPerson;
    }

    public void setAuthorizedPerson(String authorizedPerson) {
        this.authorizedPerson = authorizedPerson;
    }

    public String getPrimaryContactNumber() {
        return primaryContactNumber;
    }

    public void setPrimaryContactNumber(String primaryContactNumber) {
        this.primaryContactNumber = primaryContactNumber;
    }

    public boolean isSameAsMobile() {
        return sameAsMobile;
    }

    public void setSameAsMobile(boolean sameAsMobile) {
        this.sameAsMobile = sameAsMobile;
    }

    public String getWhatsAppNumber() {
        return whatsAppNumber;
    }

    public void setWhatsAppNumber(String whatsAppNumber) {
        this.whatsAppNumber = whatsAppNumber;
    }

    public JsonArray getOtherContactNumbers() {
        return otherContactNumbers;
    }

    public void setOtherContactNumbers(JsonArray otherContactNumbers) {
        this.otherContactNumbers = otherContactNumbers;
    }

    public JsonArray getEmails() {
        return emails;
    }

    public void setEmails(JsonArray emails) {
        this.emails = emails;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getSourceType() {
        return sourceType;
    }

    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }

    public JsonObject getSourceData() {
        return sourceData;
    }

    public void setSourceData(JsonObject sourceData) {
        this.sourceData = sourceData;
    }

    public long getDateOfAdvertisement() {
        return dateOfAdvertisement;
    }

    public void setDateOfAdvertisement(long dateOfAdvertisement) {
        this.dateOfAdvertisement = dateOfAdvertisement;
    }

    public JsonObject getOverseasNumber() {
        return overseasNumber;
    }

    public void setOverseasNumber(JsonObject overseasNumber) {
        this.overseasNumber = overseasNumber;
    }

    public boolean isDirectContact() {
        return directContact;
    }

    public void setDirectContact(boolean directContact) {
        this.directContact = directContact;
    }

    public boolean isBroker() {
        return broker;
    }

    public void setBroker(boolean broker) {
        this.broker = broker;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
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

    public boolean isIsIdNumberAvailable() {
        return isIdNumberAvailable;
    }

    public void setIsIdNumberAvailable(boolean isIdNumberAvailable) {
        this.isIdNumberAvailable = isIdNumberAvailable;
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

    public int getNoOfProperties() {
        return noOfProperties;
    }

    public void setNoOfProperties(int noOfProperties) {
        this.noOfProperties = noOfProperties;
    }

}
