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
    private String ownerId;
    private String ownerName;
    private String type;
    private String action;
    private String comment;
    private String referenceId;
    private long actionAt;
    private ArrayList<DODocument> attachments = new ArrayList<>();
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

    public String getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(String ownerId) {
        this.ownerId = ownerId;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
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

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public String getReferenceId() {
        return referenceId;
    }

    public void setReferenceId(String referenceId) {
        this.referenceId = referenceId;
    }

    public long getActionAt() {
        return actionAt;
    }

    public void setActionAt(long actionAt) {
        this.actionAt = actionAt;
    }

    public ArrayList<DODocument> getAttachments() {
        return attachments;
    }

    public void setAttachments(ArrayList<DODocument> attachments) {
        this.attachments = attachments;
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
