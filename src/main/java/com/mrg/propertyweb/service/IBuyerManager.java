/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.service;

import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.dataobject.DOBuyer;
import com.mrg.propertyweb.dataobject.DOBuyerListItem;
import com.mrg.propertyweb.dataobject.DOBuyerRequirement;
import com.mrg.propertyweb.dataobject.DOBuyerRequirementShare;
import com.mrg.propertyweb.dataobject.DOListCountResult;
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
public interface IBuyerManager {

    /**
     * Create Buyer
     *
     * @param buyer
     * @return buyer details
     * @throws CustomException
     */
    public DOBuyer create(DOBuyer buyer) throws CustomException;

    /**
     * Update Buyer
     *
     * @param buyer
     * @return buyer details
     * @throws CustomException
     */
    public DOBuyer update(DOBuyer buyer) throws CustomException;

    /**
     * get Buyer details
     *
     * @param buyerId
     * @return buyer details
     * @throws CustomException
     */
    public DOBuyer get(String buyerId) throws CustomException;

    /**
     * Buyer Set Status
     *
     * @param buyerId
     * @param status
     * @throws CustomException
     */
    public void setStatus(String buyerId, String status) throws CustomException;

    /**
     * delete buyer
     *
     * @param buyerId
     * @throws CustomException
     */
    public void delete(String buyerId) throws CustomException;

    /**
     * get buyer list
     *
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return buyer list
     * @throws CustomException
     */
    public ArrayList<DOBuyerListItem> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException;

    /**
     *
     * get buyer count
     *
     * @param filterData
     * @return buyer count
     * @throws CustomException
     */
    public DOListCountResult count(List<DOPropertyFilter> filterData) throws CustomException;

    /**
     * Get buyer status
     *
     * @param buyerId
     * @return buyer status
     * @throws CustomException
     */
    public DOStatusDetail getStatus(String buyerId) throws CustomException;

    /**
     * Create Buyer Requirement
     *
     * @param buyerRequirement
     * @return buyer requirement details
     * @throws CustomException
     */
    public JsonObject createBuyerRequirement(JsonObject buyerRequirement) throws CustomException;

    /**
     * Update Buyer Requirement
     *
     * @param buyerRequirement
     * @return buyer requirement details
     * @throws CustomException
     */
    public JsonObject updateBuyerRequirement(JsonObject buyerRequirement) throws CustomException;

    /**
     * get Buyer details
     *
     * @param buyerRequirementId
     * @return buyer requirement details
     * @throws CustomException
     */
    public JsonObject getBuyerRequirement(String buyerRequirementId) throws CustomException;

    /**
     * delete Buyer Requirement
     *
     * @param buyerRequirementId
     * @throws CustomException
     */
    public void deleteBuyerRequirement(String buyerRequirementId) throws CustomException;

    /**
     * get Buyer Requirement list
     *
     * @param buyerId
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return buyer requirement list
     * @throws CustomException
     */
    public ArrayList<DOBuyerRequirement> buyerRequirementList(String buyerId, int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException;

    /**
     *
     * get buyer requirement count
     *
     * @param buyerId
     * @param filterData
     * @return buyer requirement count
     * @throws CustomException
     */
    public DOListCountResult buyerRequirementcount(String buyerId, List<DOPropertyFilter> filterData) throws CustomException;

    /**
     * get buyer requirement match list
     *
     * @param buyerRequirementId
     * @param skip
     * @param limit
     * @param filterData
     * @return search list
     * @throws CustomException
     */
    public JsonArray buyerRequirementMatchList(String buyerRequirementId, int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException;

    /**
     *
     * get buyer requirement match count
     *
     * @param buyerRequirementId
     * @param filterData
     * @return buyer requirement count
     * @throws CustomException
     */
    public DOListCountResult buyerRequirementMatchCount(String buyerRequirementId, List<DOPropertyFilter> filterData) throws CustomException;

    /**
     * get buyer requirement match list
     *
     * @param buyerRequirement
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return search list
     * @throws CustomException
     */
    public JsonArray buyerRequirementMatchList(JsonObject buyerRequirement, int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException;

    /**
     * get buyer requirement share list
     *
     * @param buyerRequirementId
     * @return share list
     * @throws CustomException
     */
    public JsonArray buyerRequirementShareList(String buyerRequirementId) throws CustomException;

    /**
     * buyer requirement share
     *
     * @param buyerRequirementId
     * @param buyerRequirementShare
     * @throws CustomException
     */
    public void buyerRequirementShare(String buyerRequirementId, DOBuyerRequirementShare buyerRequirementShare) throws CustomException;

    /**
     * buyer requirement share interest
     *
     * @param buyerRequirementId
     * @param pid
     * @param interest
     * @throws CustomException
     */
    public void buyerRequirementShareInterest(String buyerRequirementId, String pid, boolean interest) throws CustomException;

}
