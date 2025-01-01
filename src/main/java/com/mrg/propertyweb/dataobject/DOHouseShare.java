/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataobject;

/**
 *
 * @author suranga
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
