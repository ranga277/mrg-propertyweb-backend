/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataaccess;

import com.mrg.propertyweb.filters.DOPropertyFilter;
import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.dataobject.DOCommercial;
import com.mrg.propertyweb.dataobject.DOPredefinedDocument;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Suranga
 */
public interface IDAOCommercial {

    public String create(String userId ,DOCommercial commercial, ArrayList<DOPredefinedDocument> predefinedDocuments) throws CustomException;

    public void update(DOCommercial commercial) throws CustomException;

    public DOCommercial get(String pid) throws CustomException;

    public boolean delete(String pid) throws CustomException;

    public boolean isExistsById(String pid) throws CustomException;

    public ArrayList<DOCommercial> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException;

    public int count(List<DOPropertyFilter> filterData) throws CustomException;

}
