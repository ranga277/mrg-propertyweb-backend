package com.mrg.propertyweb.dataobject;

/**
 *
 * @author Suranga
 */
public class DOApartmentUnitShare extends DOApartmentUnit {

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
