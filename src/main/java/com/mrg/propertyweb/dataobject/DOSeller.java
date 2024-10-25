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
    private JsonArray contactNumbers;
    private String whatsAppNumber;
    private String address;
    private String overseasNumber;
    private String secondEmail;
    private String sourceType;
    private long dateOfAdvertisement;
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
