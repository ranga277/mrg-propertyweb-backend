/*
 * To change this license header, choose License Headers in ApartmentProject Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.service;

import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.dataobject.DOApartmentProject;
import com.mrg.propertyweb.dataobject.DOApartmentProjectListItem;
import com.mrg.propertyweb.dataobject.DOListCountResult;
import com.mrg.propertyweb.filters.DOPropertyFilter;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Suranga
 */
public interface IApartmentProjectManager {

    /**
     * Create project
     *
     * @param project
     * @return property details
     * @throws CustomException
     */
    public DOApartmentProject create(DOApartmentProject project) throws CustomException;

    /**
     * Update project
     *
     * @param project
     * @return property details
     * @throws CustomException
     */
    public DOApartmentProject update(DOApartmentProject project) throws CustomException;

    /**
     * get ApartmentProject details
     *
     * @param propertyId
     * @return property details
     * @throws CustomException
     */
    public DOApartmentProject get(String propertyId) throws CustomException;

    /**
     * delete project
     *
     * @param propertyId
     * @return true/false deleted or not
     * @throws CustomException
     */
    public boolean delete(String propertyId) throws CustomException;

    /**
     * get project list
     *
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return property list
     * @throws CustomException
     */
    public ArrayList<DOApartmentProjectListItem> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException;

    /**
     *
     * get project count
     *
     * @param filterData
     * @return property count
     * @throws CustomException
     */
    public DOListCountResult count(List<DOPropertyFilter> filterData) throws CustomException;

    /**
     * 
     * @param name
     * @throws CustomException 
     */
    public void commonFacilityCreate(String name) throws CustomException;

    /**
     * 
     * @return
     * @throws CustomException 
     */
    public ArrayList<String> commonFacilityList() throws CustomException;

}
