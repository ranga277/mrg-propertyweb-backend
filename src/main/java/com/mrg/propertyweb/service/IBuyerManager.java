/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.service;

import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.dataobject.DOBuyer;
import com.mrg.propertyweb.dataobject.DOListCountResult;
import com.mrg.propertyweb.filters.DOPropertyFilter;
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
     * @param deleted
     * @return buyer list
     * @throws CustomException
     */
    public ArrayList<DOBuyer> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending, boolean deleted) throws CustomException;

    /**
     *
     * get buyer count
     *
     * @param filterData
     * @param deleted
     * @return buyer count
     * @throws CustomException
     */
    public DOListCountResult count(List<DOPropertyFilter> filterData, boolean deleted) throws CustomException;

}
