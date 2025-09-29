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

    public final static String STATUS_VERIFIED = "VERIFIED";
    public final static String STATUS_REPLACED = "REPLACED";

    public final static String STATUS_NEW = "NEW";
    public final static String STATUS_PENDING = "PENDING";
    public final static String STATUS_READY_TO_SELL = "READY_TO_SELL";
    public final static String STATUS_SALE_CONFIRMED = "SALE_CONFIRMED";
    public final static String STATUS_TRANSACTION_PENDING = "TRANSACTION_PENDING";
    public final static String STATUS_BUYER_DECLINED = "BUYER_DECLINED";
    public final static String STATUS_TRANSACTION_COMPLETED = "TRANSACTION_COMPLETED";
    public final static String STATUS_SOLD = "SOLD";
    public final static String STATUS_REJECTED = "REJECTED";
    public final static String STATUS_ACCEPTED = "ACCEPTED";
    public final static String STATUS_DONE = "DONE";
    public final static String STATUS_INPROGRESS = "INPROGRESS";

    public final static String STATUS_INTERESTED = "INTERESTED";
    public final static String STATUS_NOT_INTERESTED = "NOT_INTERESTED";

    public final static String STATUS_REGISTERED = "REGISTERED";
    public final static String STATUS_ACTIVE = "ACTIVE";
    public final static String STATUS_INACTIVE = "INACTIVE";
    public final static String STATUS_DELETED = "DELETED";
    public final static String STATUS_INCOMPLETED = "INCOMPLETED";

    //Promotion - Planning, In progress, Published
    public final static String STATUS_PLANNING = "Planning";
    public final static String STATUS_IN_PROGRESS = "In progress";
    public final static String STATUS_PUBLISHED = "Published";
    public final static String STATUS_REPUBLISHED = "Republished";

    public final static String STATUS_REPUBLISH_IN_PROGRESS = "Re-publish In Progress";

    //public final static String STATUS_ACTIVE_SELLER = "ACTIVE_SELLER";
    public final static String STATUS_BUYER_ENGAGED = "BUYER_ENGAGED";
    public final static String STATUS_RETIRE = "RETIRE";
    public final static String STATUS_REMOVE_FROM_SERVICE = "REMOVE_FROM_SERVICE";

    public final static String STATUS_ACTIVE_F_L1 = "ACTIVE_F_L1";
    public final static String STATUS_ACTIVE_F_L2 = "ACTIVE_F_L2";
    public final static String STATUS_AGREEMENT_TERMINATED = "AGREEMENT_TERMINATED";
    public final static String STATUS_NEW_AGREEMENT_SIGNED = "NEW_AGREEMENT_SIGNED";

    public final static String ACCOUNT_TYPE_STAFF = "STAFF";
    public final static String ACCOUNT_TYPE_AGENT = "AGENT";
    public final static String ACCOUNT_TYPE_BUYER = "BUYER";
    public final static String ACCOUNT_TYPE_SELLER = "SELLER";

    public final static String USER_ROLE_SUPER_ADMIN = "SUPER_ADMIN";
    public final static String USER_ROLE_ADMIN = "ADMIN";
    public final static String USER_ROLE_STAFF = "STAFF";
    public final static String USER_ROLE_TC = "TC";
    public final static String USER_ROLE_BUYER = "BUYER";
    public final static String USER_ROLE_SELLER = "SELLER";
    public final static String USER_ROLE_FRANCHISEE = "FRANCHISEE";
    public final static String USER_ROLE_CEO = "CEO";
    public final static String USER_ROLE_MANAGER = "MANAGER";
    public final static String USER_ROLE_DATA_ENTRY = "DATA_ENTRY";

    public static String ALLOWED_TYPES_STR = "";
    public static String MEDIA_BASE_PATH = "";
    public static String GOOGLE_API_URL = "";
    public static String GOOGLE_API_KEY = "";
    public static String BACKEND_TOKEN = "";
    public final static String MEDIA_TYPE_FILE = "file";
    public final static String MEDIA_TYPE_URL = "url";

    public final static String TRANSACTION_TYPE_SELL = "SELL";
    public final static String TRANSACTION_TYPE_BUY = "BUY";
    public final static String TRANSACTION_TYPE_RENT = "RENT";
    //public final static String TRANSACTION_TYPE_BOTH = "BOTH";

    public final static String PROPERTY_CLASS_APARTMENT = "APARTMENT";
    public final static String PROPERTY_CLASS_HOUSE = "HOUSE";
    public final static String PROPERTY_CLASS_LAND = "LAND";
    public final static String PROPERTY_CLASS_COMMERCIAL_PROPERTY = "COMMERCIAL_PROPERTY";

    public final static String ACTION_STATE = "State";
    public final static String PROPERTY_STATE = "Property State";
    public final static String PROMOTION = "Promotion";

    public final static String STAFF_TYPE_BDE = "BDE";
    public final static String STAFF_TYPE_SUPER_ADMIN = "SUPER_ADMIN";
    public final static String STAFF_TYPE_ADMIN = "ADMIN";

    public final static String PROMOTION_PAPER_ADVERTISEMENT = "Paper Advertisement";
    public final static String PROMOTION_WEBSITE_ADVERTISEMENT = "Website Advertisement";
    public final static String PROMOTION_SOCIAL_MEDIA = "Social Media";
    public final static String PROMOTION_ONSITE_SIGN_BOARD = "Onsite-Sign Board";
    public final static String PROMOTION_BROCHURE = "Brochure";
    public final static String PROMOTION_E_FLYER = "E-flyer";
    public final static String PROMOTION_WEBSITE_ADVERTISEMENT_PROMOTIONS = "Website Advertisement Promotions";
    public final static String PROMOTION_GOOGLE_ADS = "Google Ads";

    public final static String FORMAT_5 = "00000";
    public final static String PREFIX_APARTMENT_SELL = "SA";
    public final static String PREFIX_APARTMENT_RENT = "LA";

    public final static String PREFIX_HOUSE_SELL = "SH";
    public final static String PREFIX_HOUSE_RENT = "LH";

    public final static String PREFIX_LAND_SELL = "SL";
    public final static String PREFIX_LAND_RENT = "RL";
   public final static String PREFIX_TASK = "T";

    public final static String APPLICATION_HOUSE_LAND = "House @ Land Value";

    public final static String TYPE_ALL = "ALL";

}
