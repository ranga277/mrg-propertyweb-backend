/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataobject;

import java.util.ArrayList;

/**
 *
 * @author Suranga
 */
public class DOBuyerRequirement {

    private String buyerRequirementId;
    private String buyerId;
    private String name;
    private String propertyClass;
    private ArrayList<String> categories = new ArrayList<>();
    private ArrayList<DODocument> attachments = new ArrayList<>();
    private ArrayList<String> addressTowns = new ArrayList<>();
    private String transactionType;
    private boolean locationVerified;
    private boolean recommended;
    private long createdAt;
    private long updatedAt;

    public String getBuyerRequirementId() {
        return buyerRequirementId;
    }

    public void setBuyerRequirementId(String buyerRequirementId) {
        this.buyerRequirementId = buyerRequirementId;
    }

    public String getBuyerId() {
        return buyerId;
    }

    public void setBuyerId(String buyerId) {
        this.buyerId = buyerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPropertyClass() {
        return propertyClass;
    }

    public void setPropertyClass(String propertyClass) {
        this.propertyClass = propertyClass;
    }

    public ArrayList<String> getCategories() {
        return categories;
    }

    public void setCategories(ArrayList<String> categories) {
        this.categories = categories;
    }

    public ArrayList<DODocument> getAttachments() {
        return attachments;
    }

    public void setAttachments(ArrayList<DODocument> attachments) {
        this.attachments = attachments;
    }

    public ArrayList<String> getAddressTowns() {
        return addressTowns;
    }

    public void setAddressTowns(ArrayList<String> addressTowns) {
        this.addressTowns = addressTowns;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(String transactionType) {
        this.transactionType = transactionType;
    }

    public boolean isLocationVerified() {
        return locationVerified;
    }

    public void setLocationVerified(boolean locationVerified) {
        this.locationVerified = locationVerified;
    }

    public boolean isRecommended() {
        return recommended;
    }

    public void setRecommended(boolean recommended) {
        this.recommended = recommended;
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
