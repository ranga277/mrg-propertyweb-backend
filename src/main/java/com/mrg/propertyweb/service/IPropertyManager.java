/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.service;

import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.dataobject.DOListCountResult;
import com.mrg.propertyweb.dataobject.DOProperty;
import com.mrg.propertyweb.filters.DOPropertyFilter;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Suranga
 */
public interface IPropertyManager {

    /**
     * get property list
     *
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return property list
     * @throws CustomException
     */
    public ArrayList<DOProperty> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException;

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
