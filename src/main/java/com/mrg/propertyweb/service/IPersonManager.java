/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.service;

import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.dataobject.DOPerson;
import com.mrg.propertyweb.dataobject.DOListCountResult;
import com.mrg.propertyweb.filters.DOPropertyFilter;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Suranga
 */
public interface IPersonManager {

    /**
     * Create Person
     *
     * @param person
     * @return person details
     * @throws CustomException
     */
    public DOPerson create(DOPerson person) throws CustomException;

    /**
     * Update Person
     *
     * @param person
     * @return person details
     * @throws CustomException
     */
    public DOPerson update(DOPerson person) throws CustomException;

    /**
     * get Person details
     *
     * @param personId
     * @return person details
     * @throws CustomException
     */
    public DOPerson get(String personId) throws CustomException;

    /**
     * delete person
     *
     * @param personId
     * @return true/false deleted or not
     * @throws CustomException
     */
    public boolean delete(String personId) throws CustomException;

    /**
     *
     * remove person
     *
     * @param personId
     * @return true/false removed or not
     * @throws CustomException
     */
    public boolean remove(String personId) throws CustomException;

    /**
     * get person list
     *
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @param deleted
     * @return person list
     * @throws CustomException
     */
    public ArrayList<DOPerson> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending, boolean deleted) throws CustomException;

    /**
     *
     * get person count
     *
     * @param filterData
     * @param deleted
     * @return person count
     * @throws CustomException
     */
    public DOListCountResult count(List<DOPropertyFilter> filterData, boolean deleted) throws CustomException;

}
