/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataobject;

/**
 *
 * @author Suranga
 */
public class DOCustomEvent {

    String accountId;
    String type;
    String message;

    public DOCustomEvent(String accountId, String type, String message) {
        this.accountId = accountId;
        this.type = type;
        this.message = message;

    }

    public String getAccountId() {
        return accountId;
    }

    public void setAccountId(String accountId) {
        this.accountId = accountId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

}
