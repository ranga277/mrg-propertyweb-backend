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

    private boolean exclusive;
    private String paymentStatus;
    private String deedStatus;
    private int managementFee;
    private boolean includingSinkingFund;
    private int sinkingFund;

    public boolean isExclusive() {
        return exclusive;
    }

    public void setExclusive(boolean exclusive) {
        this.exclusive = exclusive;
    }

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

    public int getManagementFee() {
        return managementFee;
    }

    public void setManagementFee(int managementFee) {
        this.managementFee = managementFee;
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

}
