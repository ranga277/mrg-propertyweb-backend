package com.mrg.propertyweb.dataobject;

import com.google.gson.JsonArray;

/**
 *
 * @author Suranga
 */
public class DOFieldOfficer {

    private String fullName;
    private String mobileNumber;
    private JsonArray emails;

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = mobileNumber;
    }

    public JsonArray getEmails() {
        return emails;
    }

    public void setEmails(JsonArray emails) {
        this.emails = emails;
    }

}
