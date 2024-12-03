/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.service;

import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.dataobject.DOApartmentUnit;
import com.mrg.propertyweb.dataobject.DOListCountResult;
import com.mrg.propertyweb.dataobject.DOStatusDetail;
import com.mrg.propertyweb.filters.DOPropertyFilter;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Suranga
 */
public interface IApartmentUnitManager {

    /**
     * Create apartment
     *
     * @param apartment
     * @return property details
     * @throws CustomException
     */
    public DOApartmentUnit create(DOApartmentUnit apartment) throws CustomException;

    /**
     * Update apartment
     *
     * @param apartment
     * @return property details
     * @throws CustomException
     */
    public DOApartmentUnit update(DOApartmentUnit apartment) throws CustomException;

    /**
     * get Apartment details
     *
     * @param propertyId
     * @return property details
     * @throws CustomException
     */
    public DOApartmentUnit get(String propertyId) throws CustomException;

    /**
     * delete apartment
     *
     * @param pid
     * @return true/false deleted or not
     * @throws CustomException
     */
    public boolean delete(String pid) throws CustomException;

    /**
     * get apartment list
     *
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return property list
     * @throws CustomException
     */
    public ArrayList<DOApartmentUnit> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException;

    /**
     *
     * get apartment count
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
    public DOApartmentUnit setStatus(String pid, String status) throws CustomException;

    /**
     *
     * @param pid
     * @return
     * @throws CustomException
     */
    public DOStatusDetail getStatus(String pid) throws CustomException;

}
