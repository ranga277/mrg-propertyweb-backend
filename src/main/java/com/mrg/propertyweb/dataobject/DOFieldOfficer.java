package com.mrg.propertyweb.dataobject;

import com.google.gson.JsonArray;

/**
 *
 * @author Suranga
 */
public class DOFieldOfficer {

    private String id;
    private String fullName;
    private String mobileNumber;
    private String officerType;
    private JsonArray emails;
    private String salutation;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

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

    public String getOfficerType() {
        return officerType;
    }

    public void setOfficerType(String officerType) {
        this.officerType = officerType;
    }

    public String getSalutation() {
        return salutation;
    }

    public void setSalutation(String salutation) {
        this.salutation = salutation;
    }

}
