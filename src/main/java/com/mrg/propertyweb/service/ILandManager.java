/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.service;

import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.dataobject.DOLand;
import com.mrg.propertyweb.dataobject.DOListCountResult;
import com.mrg.propertyweb.filters.DOPropertyFilter;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Suranga
 */
public interface ILandManager {

    /**
     * Create land
     *
     * @param userId
     * @param land
     * @return property details
     * @throws CustomException
     */
    public DOLand create(String userId, DOLand land) throws CustomException;

    /**
     * Update land
     *
     * @param userId
     * @param land
     * @return property details
     * @throws CustomException
     */
    public DOLand update(String userId, DOLand land) throws CustomException;

    /**
     * get Land details
     *
     * @param propertyId
     * @return property details
     * @throws CustomException
     */
    public DOLand get(String propertyId) throws CustomException;

    /**
     * delete land
     *
     * @param pid
     * @return true/false deleted or not
     * @throws CustomException
     */
    public boolean delete(String pid) throws CustomException;

    /**
     * get land list
     *
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return property list
     * @throws CustomException
     */
    public ArrayList<DOLand> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException;

    /**
     *
     * get land count
     *
     * @param filterData
     * @return property count
     * @throws CustomException
     */
    public DOListCountResult count(List<DOPropertyFilter> filterData) throws CustomException;

}
