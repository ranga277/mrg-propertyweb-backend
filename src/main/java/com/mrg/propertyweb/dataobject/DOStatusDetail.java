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
public class DOStatusDetail {

    private DOStatus currentStatus;
    private ArrayList<DOStatus> otherStatuses = new ArrayList<>();

    public DOStatus getCurrentStatus() {
        return currentStatus;
    }

    public void setCurrentStatus(DOStatus currentStatus) {
        this.currentStatus = currentStatus;
    }

    public ArrayList<DOStatus> getOtherStatuses() {
        return otherStatuses;
    }

    public void setOtherStatuses(ArrayList<DOStatus> otherStatuses) {
        this.otherStatuses = otherStatuses;
    }

}
