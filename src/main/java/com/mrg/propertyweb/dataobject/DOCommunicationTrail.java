/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataobject;

import java.util.ArrayList;

/**
 *
 * @author Yohan
 */
public class DOCommunicationTrail {

    private String communicationTrailId;
    private String propertyId;
    private String type;
    private String action;
    private String text;
    private ArrayList<DODocument> documents = new ArrayList<>();
    private long createdAt;
    private long updatedAt;

    public String getCommunicationTrailId() {
        return communicationTrailId;
    }

    public void setCommunicationTrailId(String communicationTrailId) {
        this.communicationTrailId = communicationTrailId;
    }

    public String getPropertyId() {
        return propertyId;
    }

    public void setPropertyId(String propertyId) {
        this.propertyId = propertyId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public ArrayList<DODocument> getDocuments() {
        return documents;
    }

    public void setDocuments(ArrayList<DODocument> documents) {
        this.documents = documents;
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
