/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.service;

import com.mrg.propertyweb.dataobject.DOActivity;
import com.mrg.propertyweb.dataobject.DOAgent;
import com.mrg.propertyweb.dataobject.DOBuyer;
import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.dataobject.DOListCountResult;
import com.mrg.propertyweb.dataobject.DOPredefinedDocument;
import com.mrg.propertyweb.dataobject.DOPromotion;
import com.mrg.propertyweb.dataobject.DOProperty;
import com.mrg.propertyweb.dataobject.DOStatusDetail;
import com.mrg.propertyweb.filters.DOPropertyFilter;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Suranga
 */
public interface IPropertyManager {

    /**
     * get property list
     *
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return property list
     * @throws CustomException
     */
    public ArrayList<DOProperty> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException;

    /**
     *
     * get apartment count
     *
     * @param filterData
     * @return property count
     * @throws CustomException
     */
    public DOListCountResult count(List<DOPropertyFilter> filterData) throws CustomException;

    public DOPredefinedDocument createPredefinedDocument(DOPredefinedDocument predefinedDocument) throws CustomException;

    public JsonObject createPromotion(String pid, JsonObject promotion) throws CustomException;

    public JsonObject updatePromotion(String pid, JsonObject promotion) throws CustomException;

    public JsonObject getPromotion(String pid, String promotionId) throws CustomException;

    public void deletePromotion(String pid, String promotionId) throws CustomException;

    public JsonArray promotionList(String pid) throws CustomException;

    public DOListCountResult promotionCount(String pid) throws CustomException;

    public ArrayList<DOActivity> activityList(String pid, String promotionId) throws CustomException;

    public DOActivity createActivity(String pid, String promotionId, DOActivity activity) throws CustomException;

    public DOActivity updateActivity(String pid, String promotionId, DOActivity activity) throws CustomException;

    public DOActivity getActivity(String pid, String promotionId, String activityId) throws CustomException;

    public void deleteActivity(String pid, String promotionId, String activityId) throws CustomException;

    public DOAgent getClosestLocation(String propertyClass, String transactionType, double longitude, double latitude) throws CustomException;

    public ArrayList<DOBuyer> buyerList(String pid) throws CustomException;

    /**
     *
     * @param pid
     * @param status
     * @throws CustomException
     */
    public void setStatus(String pid, String status) throws CustomException;

    /**
     *
     * @param pid
     * @return
     * @throws CustomException
     */
    public DOStatusDetail getStatus(String pid) throws CustomException;

    /**
     *
     * @param pid
     * @return
     * @throws CustomException
     */
    public JsonObject getProperty(String pid) throws CustomException;

}
