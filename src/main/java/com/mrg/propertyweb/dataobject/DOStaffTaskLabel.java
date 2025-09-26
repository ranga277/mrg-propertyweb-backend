/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataobject;

import com.google.gson.JsonArray;

/**
 *
 * @author madushan
 */
public class DOStaffTaskLabel {

    private String staffId;
    private JsonArray labels ;
    private long createdAt;
    private long updatedAt;

    public String getStaffId() {
        return staffId;
    }

    public JsonArray getLabels() {
        return labels;
    }

    public void setStaffId(String id) {
        this.staffId = id;
    }

    public void setLabels(JsonArray labels) {
        this.labels = labels;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

}
