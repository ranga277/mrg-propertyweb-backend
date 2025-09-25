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
public class DOStaff {

    private String staffId;
    private String salutation;
    private String fullName;
    private JsonArray emails;
    private String mobileNumber;
    private boolean sameAsMobile;
    private String whatsAppNumber;
    private JsonArray otherContactNumbers;
    private String address;
    private String idNumber;
    private String idType;
    private String propertyClass;
    private ArrayList<String> categories = new ArrayList<>();
    private double priceRangeMin;
    private double priceRangeMax;
    private boolean wholeCountry;
    private String transactionType;
    private String type;
    JsonArray allocateAreas;
    ArrayList<DODocument> documents = new ArrayList<>();
    private String status;
    private boolean hasAccount;
    private boolean fieldOfficer;
    private long createdAt;
    private long updatedAt;
    private ArrayList<String> taskLabels = new ArrayList<>();

    public String getStaffId() {
        return staffId;
    }

    public void setStaffId(String staffId) {
        this.staffId = staffId;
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

    public JsonArray getEmails() {
        return emails;
    }

    public void setEmails(JsonArray emails) {
        this.emails = emails;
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

    public String getPropertyClass() {
        return propertyClass;
    }

    public void setPropertyClass(String propertyClass) {
        this.propertyClass = propertyClass;
    }

    public ArrayList<String> getCategories() {
        return categories;
    }

    public void setCategories(ArrayList<String> categories) {
        this.categories = categories;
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

    public String getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(String transactionType) {
        this.transactionType = transactionType;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public JsonArray getAllocateAreas() {
        return allocateAreas;
    }

    public void setAllocateAreas(JsonArray allocateAreas) {
        this.allocateAreas = allocateAreas;
    }

    public ArrayList<DODocument> getDocuments() {
        return documents;
    }

    public void setDocuments(ArrayList<DODocument> documents) {
        this.documents = documents;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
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

    public ArrayList<String> getTaskLabels() {
        return taskLabels;
    }

    public void setTaskLabels(ArrayList<String> taskLabels) {
        this.taskLabels = taskLabels;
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
