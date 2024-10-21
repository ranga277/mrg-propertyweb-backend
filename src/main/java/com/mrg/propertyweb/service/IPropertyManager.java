/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.service;

import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.dataobject.DOProperty;
import com.mrg.propertyweb.dataobject.DOListCountResult;
import com.mrg.propertyweb.filters.DOPropertyFilter;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Suranga
 */
public interface IPropertyManager {

    /**
     * Create Property
     *
     * @param property
     * @return property details
     * @throws CustomException
     */
    public DOProperty create(DOProperty property) throws CustomException;

    /**
     * Update Property
     *
     * @param property
     * @return property details
     * @throws CustomException
     */
    public DOProperty update(DOProperty property) throws CustomException;

    /**
     * get Property details
     *
     * @param propertyId
     * @return property details
     * @throws CustomException
     */
    public DOProperty get(String propertyId) throws CustomException;

    /**
     * delete property
     *
     * @param propertyId
     * @return true/false deleted or not
     * @throws CustomException
     */
    public boolean delete(String propertyId) throws CustomException;

    /**
     *
     * remove property
     *
     * @param propertyId
     * @return true/false removed or not
     * @throws CustomException
     */
    public boolean remove(String propertyId) throws CustomException;

    /**
     * get property list
     *
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @param deleted
     * @return property list
     * @throws CustomException
     */
    public ArrayList<DOProperty> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending, boolean deleted) throws CustomException;

    /**
     *
     * get property count
     *
     * @param filterData
     * @param deleted
     * @return property count
     * @throws CustomException
     */
    public DOListCountResult count(List<DOPropertyFilter> filterData, boolean deleted) throws CustomException;

}
