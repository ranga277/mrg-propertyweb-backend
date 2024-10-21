/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dbmanager;

/**
 *
 * @author suranga
 */
public class DatabaseConfig {

    String url = "";
    String account = "";
    String pass = "";
    String db = "";

    public void setUrl(String url) {
        this.url = url;
    }

    public void setAccount(String account) {
        this.account = account;
    }

    public void setPass(String pass) {
        this.pass = pass;
    }

    public void setDb(String db) {
        this.db = db;
    }

    public String getUrl() {
        return url;
    }

    public String getAccount() {
        return account;
    }

    public String getPass() {
        return pass;
    }

    public String getDb() {
        return db;
    }

}
