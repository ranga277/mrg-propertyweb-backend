/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataaccess;

import com.mrg.propertyweb.filters.DOPropertyFilter;
import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.dataobject.DOProperty;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Suranga
 */
public interface IDAOProperty {

    public String create(DOProperty property) throws CustomException;

    public void update(DOProperty property) throws CustomException;

    public DOProperty get(String propertyId) throws CustomException;

    public DOProperty getDeletedProperty(String propertyId) throws CustomException;

    public boolean delete(String propertyId) throws CustomException;

    public boolean remove(String propertyId) throws CustomException;

    public boolean isExistsById(String propertyId) throws CustomException;

    public ArrayList<DOProperty> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending, boolean deleted) throws CustomException;

    public int count(List<DOPropertyFilter> filterData, boolean deleted) throws CustomException;

}
