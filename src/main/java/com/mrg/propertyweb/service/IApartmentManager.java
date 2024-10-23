/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.service;

import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.dataobject.DOApartment;
import com.mrg.propertyweb.dataobject.DOListCountResult;
import com.mrg.propertyweb.filters.DOPropertyFilter;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Suranga
 */
public interface IApartmentManager {

    /**
     * Create apartment
     *
     * @param apartment
     * @return property details
     * @throws CustomException
     */
    public DOApartment create(DOApartment apartment) throws CustomException;

    /**
     * Update apartment
     *
     * @param apartment
     * @return property details
     * @throws CustomException
     */
    public DOApartment update(DOApartment apartment) throws CustomException;

    /**
     * get Apartment details
     *
     * @param propertyId
     * @return property details
     * @throws CustomException
     */
    public DOApartment get(String propertyId) throws CustomException;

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
    public ArrayList<DOApartment> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException;

    /**
     *
     * get apartment count
     *
     * @param filterData
     * @return property count
     * @throws CustomException
     */
    public DOListCountResult count(List<DOPropertyFilter> filterData) throws CustomException;

}
