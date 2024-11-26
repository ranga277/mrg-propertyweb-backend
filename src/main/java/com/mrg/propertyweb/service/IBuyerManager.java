/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.service;

import com.mrg.propertyweb.dataobject.DOApartmentUnit;
import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.dataobject.DOBuyer;
import com.mrg.propertyweb.dataobject.DOBuyerListItem;
import com.mrg.propertyweb.dataobject.DOBuyerRequirement;
import com.mrg.propertyweb.dataobject.DOBuyerRequirementShare;
import com.mrg.propertyweb.dataobject.DOListCountResult;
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
     * activate Buyer
     *
     * @param buyerId
     * @return buyer details
     * @throws CustomException
     */
    public DOBuyer activate(String buyerId) throws CustomException;

    /**
     * deactivate Buyer
     *
     * @param buyerId
     * @return buyer details
     * @throws CustomException
     */
    public DOBuyer deactivate(String buyerId) throws CustomException;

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
     * Create Buyer Requirement
     *
     * @param buyerRequirement
     * @return buyer details
     * @throws CustomException
     */
    public JsonObject createBuyerRequirement(JsonObject buyerRequirement) throws CustomException;

    /**
     * Update Buyer Requirement
     *
     * @param buyerRequirement
     * @return buyer details
     * @throws CustomException
     */
    public JsonObject updateBuyerRequirement(JsonObject buyerRequirement) throws CustomException;

    /**
     * get Buyer details
     *
     * @param buyerId
     * @param buyerRequirementId
     * @param type
     * @return buyer details
     * @throws CustomException
     */
    public JsonObject getBuyerRequirement(String buyerId, String buyerRequirementId, String type) throws CustomException;

    /**
     * delete Buyer Requirement
     *
     * @param buyerId
     * @param buyerRequirementId
     * @param type
     * @throws CustomException
     */
    public void deleteBuyerRequirement(String buyerId, String buyerRequirementId, String type) throws CustomException;

    /**
     * get Buyer Requirement list
     *
     * @param buyerId
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return buyer list
     * @throws CustomException
     */
    public ArrayList<DOBuyerRequirement> buyerRequirementList(String buyerId, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException;

    /**
     * get buyer requirement match list
     *
     * @param buyerId
     * @param buyerRequirementId
     * @param type
     * @return search list
     * @throws CustomException
     */
    public JsonArray buyerRequirementMatchList(String buyerId, String buyerRequirementId, String type) throws CustomException;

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
