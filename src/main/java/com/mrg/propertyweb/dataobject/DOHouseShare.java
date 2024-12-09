/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mrg.propertyweb.dataobject;

/**
 *
 * @author Yohan
 */
public class DOHouseShare extends DOHouse {

    private String shareInterestStatus;
    private boolean share;

    public String getShareInterestStatus() {
        return shareInterestStatus;
    }

    public void setShareInterestStatus(String shareInterestStatus) {
        this.shareInterestStatus = shareInterestStatus;
    }

    public boolean isShare() {
        return share;
    }

    public void setShare(boolean share) {
        this.share = share;
    }

}
