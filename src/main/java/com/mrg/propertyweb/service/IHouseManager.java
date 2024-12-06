/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.service;

import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.dataobject.DOHouse;
import com.mrg.propertyweb.dataobject.DOListCountResult;
import com.mrg.propertyweb.dataobject.DOStatusDetail;
import com.mrg.propertyweb.filters.DOPropertyFilter;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Suranga
 */
public interface IHouseManager {

    /**
     * Create house
     *
     * @param house
     * @return property details
     * @throws CustomException
     */
    public DOHouse create(DOHouse house) throws CustomException;

    /**
     * Update house
     *
     * @param house
     * @return property details
     * @throws CustomException
     */
    public DOHouse update(DOHouse house) throws CustomException;

    /**
     * get House details
     *
     * @param propertyId
     * @return property details
     * @throws CustomException
     */
    public DOHouse get(String propertyId) throws CustomException;

    /**
     * delete house
     *
     * @param pid
     * @return true/false deleted or not
     * @throws CustomException
     */
    public boolean delete(String pid) throws CustomException;

    /**
     * get house list
     *
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return property list
     * @throws CustomException
     */
    public ArrayList<DOHouse> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException;

    /**
     *
     * get house count
     *
     * @param filterData
     * @return property count
     * @throws CustomException
     */
    public DOListCountResult count(List<DOPropertyFilter> filterData) throws CustomException;

    /**
     *
     * @param pid
     * @param status
     * @return
     * @throws CustomException
     */
    public DOHouse setStatus(String pid, String status) throws CustomException;

    /**
     *
     * @param pid
     * @return
     * @throws CustomException
     */
    public DOStatusDetail getStatus(String pid) throws CustomException;

}
