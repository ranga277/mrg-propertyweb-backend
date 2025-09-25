/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataobject;

import java.util.ArrayList;

/**
 *
 * @author madushan
 */
public class DOStaffTaskLabel {

    private String staffId;
    private ArrayList<String> labels = new ArrayList<>();
    private long createdAt;
    private long updatedAt;

    public String getStaffId() {
        return staffId;
    }

    public ArrayList<String> getLabels() {
        return labels;
    }

    public void setStaffId(String id) {
        this.staffId = id;
    }

    public void setLabels(ArrayList<String> labels) {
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
