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
public class DORentInformation {

    private String paymentStatus;
    private boolean onlyForeigners;
    private int minimumTermMonths;
    private int rentInAdvanceMonth;
    private int securityDeposit;
    private int securityDepositMonths;
    private int rentFee;
    private boolean includeManagementFee;
    private int managementFee;
    private boolean negotiable;
    private boolean includingSinkingFund;
    private int sinkingFund;
    private String managementFeeType;
    private double invoiceFee;

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public boolean isOnlyForeigners() {
        return onlyForeigners;
    }

    public void setOnlyForeigners(boolean onlyForeigners) {
        this.onlyForeigners = onlyForeigners;
    }

    public int getMinimumTermMonths() {
        return minimumTermMonths;
    }

    public void setMinimumTermMonths(int minimumTermMonths) {
        this.minimumTermMonths = minimumTermMonths;
    }

    public int getRentInAdvanceMonth() {
        return rentInAdvanceMonth;
    }

    public void setRentInAdvanceMonth(int rentInAdvanceMonth) {
        this.rentInAdvanceMonth = rentInAdvanceMonth;
    }

    public int getSecurityDeposit() {
        return securityDeposit;
    }

    public void setSecurityDeposit(int securityDeposit) {
        this.securityDeposit = securityDeposit;
    }

    public int getSecurityDepositMonths() {
        return securityDepositMonths;
    }

    public void setSecurityDepositMonths(int securityDepositMonths) {
        this.securityDepositMonths = securityDepositMonths;
    }

    public int getRentFee() {
        return rentFee;
    }

    public void setRentFee(int rentFee) {
        this.rentFee = rentFee;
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

    public double getInvoiceFee() {
        return invoiceFee;
    }

    public void setInvoiceFee(double invoiceFee) {
        this.invoiceFee = invoiceFee;
    }

}
