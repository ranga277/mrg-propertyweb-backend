/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataobject;

import com.google.gson.JsonArray;
import java.util.ArrayList;

/**
 *
 * @author Suranga
 */
public class DOAgentListItem {

    private String agentId;
    private String salutation;
    private String fullName;
    private String mobileNumber;
    private boolean sameAsMobile;
    private String whatsAppNumber;
    private JsonArray otherContactNumbers;
    private JsonArray emails;
    private String address;
    private String idNumber;
    private String idType;
    private double priceRangeMin;
    private double priceRangeMax;
    private boolean wholeCountry;
    private ArrayList<String> categories = new ArrayList<>();
    private String propertyClass;
    private String transactionType;
    private String status;
    private boolean staff;
    private boolean hasAccount;
    private boolean fieldOfficer;
    private long createdAt;
    private long updatedAt;

    public String getAgentId() {
        return agentId;
    }

    public void setAgentId(String agentId) {
        this.agentId = agentId;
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

    public JsonArray getOtherContactNumbers() {
        return otherContactNumbers;
    }

    public void setOtherContactNumbers(JsonArray otherContactNumbers) {
        this.otherContactNumbers = otherContactNumbers;
    }

    public JsonArray getEmails() {
        return emails;
    }

    public void setEmails(JsonArray emails) {
        this.emails = emails;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getIdNumber() {
        return idNumber;
    }

    public void setIdNumber(String idNumber) {
        this.idNumber = idNumber;
    }

    public String getIdType() {
        return idType;
    }

    public void setIdType(String idType) {
        this.idType = idType;
    }

    public double getPriceRangeMin() {
        return priceRangeMin;
    }

    public void setPriceRangeMin(double priceRangeMin) {
        this.priceRangeMin = priceRangeMin;
    }

    public double getPriceRangeMax() {
        return priceRangeMax;
    }

    public void setPriceRangeMax(double priceRangeMax) {
        this.priceRangeMax = priceRangeMax;
    }

    public boolean isWholeCountry() {
        return wholeCountry;
    }

    public void setWholeCountry(boolean wholeCountry) {
        this.wholeCountry = wholeCountry;
    }

    public ArrayList<String> getCategories() {
        return categories;
    }

    public void setCategories(ArrayList<String> categories) {
        this.categories = categories;
    }

    public String getPropertyClass() {
        return propertyClass;
    }

    public void setPropertyClass(String propertyClass) {
        this.propertyClass = propertyClass;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(String transactionType) {
        this.transactionType = transactionType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isStaff() {
        return staff;
    }

    public void setStaff(boolean staff) {
        this.staff = staff;
    }

    public boolean isHasAccount() {
        return hasAccount;
    }

    public void setHasAccount(boolean hasAccount) {
        this.hasAccount = hasAccount;
    }

    public boolean isFieldOfficer() {
        return fieldOfficer;
    }

    public void setFieldOfficer(boolean fieldOfficer) {
        this.fieldOfficer = fieldOfficer;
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
