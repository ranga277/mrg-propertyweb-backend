/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataaccess;

import com.mrg.propertyweb.dataobject.DOApartmentProject;
import com.mrg.propertyweb.dataobject.DOApartmentProjectListItem;
import com.mrg.propertyweb.filters.DOPropertyFilter;
import com.mrg.propertyweb.exceptions.CustomException;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Suranga
 */
public interface IDAOApartmentProject {

    public String create(DOApartmentProject project) throws CustomException;

    public void update(DOApartmentProject project) throws CustomException;

    public DOApartmentProject get(String projectId) throws CustomException;

    public boolean delete(String pid) throws CustomException;

    public boolean isExistsById(String projectId) throws CustomException;
    
    public ArrayList<DOApartmentProjectListItem> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException;

    public int count(List<DOPropertyFilter> filterData) throws CustomException;

    public void commonFacilityCreate(String name) throws CustomException;

    public ArrayList<String> commonFacilityList() throws CustomException;

    public boolean isExistsByCommonFacility(String name) throws CustomException;

}
