/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataaccess;

import com.mrg.propertyweb.filters.DOPropertyFilter;
import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.dataobject.DOLand;
import com.mrg.propertyweb.dataobject.DOPredefinedDocument;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Suranga
 */
public interface IDAOLand {

    public String create(String userId, DOLand land, ArrayList<DOPredefinedDocument> predefinedDocuments) throws CustomException;

    public void update(DOLand land, ArrayList<DOPredefinedDocument> predefinedDocuments) throws CustomException;

    public void updateReference(DOLand land) throws CustomException;

    public DOLand get(String pid) throws CustomException;

    public boolean delete(String pid) throws CustomException;

    public boolean isExistsById(String pid) throws CustomException;

    public ArrayList<DOLand> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException;

    public int count(List<DOPropertyFilter> filterData) throws CustomException;

    public ArrayList<DOLand> advancedFilterList(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException;

    public int advancedFilterCount(List<DOPropertyFilter> filterData) throws CustomException;

}
