/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.service;

import com.mrg.propertyweb.dataobject.DOAgent;
import com.mrg.propertyweb.dataobject.DOBuyer;
import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.dataobject.DOListCountResult;
import com.mrg.propertyweb.dataobject.DOPredefinedDocument;
import com.mrg.propertyweb.dataobject.DOPromotionPlan;
import com.mrg.propertyweb.dataobject.DOProperty;
import com.mrg.propertyweb.dataobject.DOStatusDetail;
import com.mrg.propertyweb.dataobject.DOTask;
import com.mrg.propertyweb.dataobject.DOWorkflow;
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
     * @param userId
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return property list
     * @throws CustomException
     */
    public ArrayList<DOProperty> list(String userId, int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException;

    /**
     *
     * get apartment count
     *
     * @param userId
     * @param filterData
     * @return property count
     * @throws CustomException
     */
    public DOListCountResult count(String userId, List<DOPropertyFilter> filterData) throws CustomException;

    public String propertyReport(String userId, String pid, String buyerId) throws CustomException;

    public DOWorkflow getWorkflow(String id) throws CustomException;

    public void deleteWorkflow(String id) throws CustomException;

    public ArrayList<DOWorkflow> getWorkflowList(DOWorkflow workflow) throws CustomException;

    public DOWorkflow setWorkflow(String userId, DOWorkflow workflow) throws CustomException;

    public DOPredefinedDocument createPredefinedDocument(DOPredefinedDocument predefinedDocument) throws CustomException;

    public DOPromotionPlan createPromotionPlan(DOPromotionPlan promotionPlan) throws CustomException;

    public DOPromotionPlan updatePromotionPlan(DOPromotionPlan promotionPlan) throws CustomException;

    public DOPromotionPlan getPromotionPlan(String promotionPlanId) throws CustomException;

    public void deletePromotionPlan(String promotionPlanId) throws CustomException;

    public void donePromotionPlan(String promotionPlanId, boolean done) throws CustomException;

    public ArrayList<DOPromotionPlan> promotionPlanList(String pid) throws CustomException;

    public com.google.gson.JsonObject createPromotion(String pid, JsonObject promotion) throws CustomException;

    public com.google.gson.JsonObject updatePromotion(String pid, JsonObject promotion) throws CustomException;

    public com.google.gson.JsonObject getPromotion(String pid, String promotionId) throws CustomException;

    public void deletePromotion(String pid, String promotionId) throws CustomException;

    public com.google.gson.JsonArray promotionList(String pid) throws CustomException;

    public DOListCountResult promotionCount(String pid) throws CustomException;

    public void publishPromotion(String pid, String promotionId) throws CustomException;

    public void promotionChecklist(String pid, String promotionId, JsonArray jsonArray) throws CustomException;

    public void republishPromotionData(String pid, JsonObject promotion) throws CustomException;

    public void republishPromotion(String pid, String promotionId) throws CustomException;

    public DOAgent getClosestLocation(JsonObject request) throws CustomException;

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

    /**
     *
     * @param userId
     * @param pid
     * @param availableAt
     * @return
     * @throws CustomException
     */
    public JsonObject propertyClone(String userId, String pid, long availableAt) throws CustomException;

    /**
     *
     * @param task
     * @return
     * @throws CustomException
     */

    public DOTask createTask(DOTask task) throws CustomException;

    /**
     *
     * @param task
     * @return
     * @throws CustomException
     */

    public DOTask updateTask(DOTask task) throws CustomException;

    public DOTask getTask(String id) throws CustomException;

    public DOListCountResult taskCount(List<DOPropertyFilter> filterData) throws CustomException;

    public void deleteTask(String id) throws CustomException;

    public ArrayList<DOTask> taskList(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException;
}
