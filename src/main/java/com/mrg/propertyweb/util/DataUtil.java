/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.util;

import io.vertx.core.Vertx;

/**
 *
 * @author Suranga
 */
public class DataUtil {

    public static Vertx vertx;
    public final static int MAX_TRY_SESSION_COUNT = 3;

    public final static String ACCOUNT_TYPE_STAFF = "STAFF";
    public final static String ACCOUNT_TYPE_AGENT = "AGENT";
    public final static String ACCOUNT_TYPE_BUYER = "BUYER";
    public final static String ACCOUNT_TYPE_SELLER = "SELLER";

    public final static String USER_ROLE_SUPER_ADMIN = "SUPER_ADMIN";
    public final static String USER_ROLE_STAFF = "STAFF";
    public final static String USER_ROLE_AGENT = "AGENT";
    public final static String USER_ROLE_BUYER = "BUYER";
    public final static String USER_ROLE_SELLER = "SELLER";

}
