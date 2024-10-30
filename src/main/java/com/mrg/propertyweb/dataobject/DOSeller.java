/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataobject;

import com.google.gson.JsonArray;

/**
 *
 * @author Suranga
 */
public class DOSeller {

    private String id;
    private String fullName;
    private String email;
    private String primaryContactNumber;
    private JsonArray contactNumbers;
    private String whatsAppNumber;
    private String address;
    private String overseasNumber;
    private String secondEmail;
    private String sourceType;
    private long dateOfAdvertisement;
    private boolean directContact;
    private String note;
    private String remark;
    private String absoluteOwnerName;
    private boolean absoluteOwner;
    private String status;
    private long createdAt;
    private long updatedAt;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public JsonArray getContactNumbers() {
        return contactNumbers;
    }

    public void setContactNumbers(JsonArray contactNumbers) {
        this.contactNumbers = contactNumbers;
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

    public String getAbsoluteOwnerName() {
        return absoluteOwnerName;
    }

    public void setAbsoluteOwnerName(String absoluteOwnerName) {
        this.absoluteOwnerName = absoluteOwnerName;
    }

    public boolean isAbsoluteOwner() {
        return absoluteOwner;
    }

    public void setAbsoluteOwner(boolean absoluteOwner) {
        this.absoluteOwner = absoluteOwner;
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
