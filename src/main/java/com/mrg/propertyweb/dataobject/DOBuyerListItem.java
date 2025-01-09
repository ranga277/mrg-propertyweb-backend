/*
{
    "buyerId": "sfd",
    "salutation": "Mr",
    "fullName": "Binara Sadaruwan",
    "mobileNumber": "90239032",
    "sameAsMobile": true,
    "whatsAppNumber": "9247924792",
    "emails": [
        "sadun@gmakkda.com",
        "kasun@gmakkda.com"
    ],
    "otherContactNumbers": [
        {
            "salutation": "Mr",
            "contactNumber": "0428084204802",
            "name": "nalin"
        }
    ],
    "overseasNumber": {
        "countryCode": "+94",
        "contactNumber": "0428084204802",
        "timeZone": "America/New_York",
        "iso2": "US"
    },
    "address": "Matara",
    "city": "Kekanadura",
    "country": "sri lanaka",
    "idNumber": "09420",
    "isIdNumberAvailable": false,
    "idType": "NIC",
    "documents": [
        {
            "documentId": "{{documentId}}"
        }
    ]
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataobject;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.ArrayList;

/**
 *
 * @author suranga
 */
public class DOBuyerListItem {

    private String buyerId;
    private String salutation;
    private String fullName;
    private String mobileNumber;
    private boolean sameAsMobile;
    private String whatsAppNumber;
    private ArrayList<String> emails = new ArrayList<>();
    private JsonArray otherContactNumbers;
    private JsonObject overseasNumber;
    private String address;
    private String city;
    private String country;
    private String idNumber;
    private boolean isIdNumberAvailable;
    private String idType;
    private String status;
    private long createdAt;
    private long updatedAt;

    public String getBuyerId() {
        return buyerId;
    }

    public void setBuyerId(String buyerId) {
        this.buyerId = buyerId;
    }

    public String getSalutation() {
        return salutation;
    }

    public void setSalutation(String salutation) {
        this.salutation = salutation;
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

    public boolean isSameAsMobile() {
        return sameAsMobile;
    }

    public void setSameAsMobile(boolean sameAsMobile) {
        this.sameAsMobile = sameAsMobile;
    }

    public String getWhatsAppNumber() {
        return whatsAppNumber;
    }

    public void setWhatsAppNumber(String whatsAppNumber) {
        this.whatsAppNumber = whatsAppNumber;
    }

    public ArrayList<String> getEmails() {
        return emails;
    }

    public void setEmails(ArrayList<String> emails) {
        this.emails = emails;
    }

    public JsonArray getOtherContactNumbers() {
        return otherContactNumbers;
    }

    public void setOtherContactNumbers(JsonArray otherContactNumbers) {
        this.otherContactNumbers = otherContactNumbers;
    }

    public JsonObject getOverseasNumber() {
        return overseasNumber;
    }

    public void setOverseasNumber(JsonObject overseasNumber) {
        this.overseasNumber = overseasNumber;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getIdNumber() {
        return idNumber;
    }

    public void setIdNumber(String idNumber) {
        this.idNumber = idNumber;
    }

    public boolean isIsIdNumberAvailable() {
        return isIdNumberAvailable;
    }

    public void setIsIdNumberAvailable(boolean isIdNumberAvailable) {
        this.isIdNumberAvailable = isIdNumberAvailable;
    }

    public String getIdType() {
        return idType;
    }

    public void setIdType(String idType) {
        this.idType = idType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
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
