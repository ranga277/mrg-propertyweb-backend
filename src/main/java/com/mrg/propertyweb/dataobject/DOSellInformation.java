/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataobject;

/**
 *
 * @author yohan
 */
public class DOSellInformation {

    private String paymentStatus;
    private String deedStatus;
    private double price;
    private boolean includeManagementFee;
    private int managementFee;
    private boolean negotiable;
    private boolean includingSinkingFund;
    private int sinkingFund;
    private String managementFeeType;
    private String currencyType;
    private double currencyValue;

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getDeedStatus() {
        return deedStatus;
    }

    public void setDeedStatus(String deedStatus) {
        this.deedStatus = deedStatus;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public boolean isIncludeManagementFee() {
        return includeManagementFee;
    }

    public void setIncludeManagementFee(boolean includeManagementFee) {
        this.includeManagementFee = includeManagementFee;
    }

    public int getManagementFee() {
        return managementFee;
    }

    public void setManagementFee(int managementFee) {
        this.managementFee = managementFee;
    }

    public boolean isNegotiable() {
        return negotiable;
    }

    public void setNegotiable(boolean negotiable) {
        this.negotiable = negotiable;
    }

    public boolean isIncludingSinkingFund() {
        return includingSinkingFund;
    }

    public void setIncludingSinkingFund(boolean includingSinkingFund) {
        this.includingSinkingFund = includingSinkingFund;
    }

    public int getSinkingFund() {
        return sinkingFund;
    }

    public void setSinkingFund(int sinkingFund) {
        this.sinkingFund = sinkingFund;
    }

    public String getManagementFeeType() {
        return managementFeeType;
    }

    public void setManagementFeeType(String managementFeeType) {
        this.managementFeeType = managementFeeType;
    }

    public String getCurrencyType() {
        return currencyType;
    }

    public void setCurrencyType(String currencyType) {
        this.currencyType = currencyType;
    }

    public double getCurrencyValue() {
        return currencyValue;
    }

    public void setCurrencyValue(double currencyValue) {
        this.currencyValue = currencyValue;
    }

}
