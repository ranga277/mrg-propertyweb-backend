/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataaccess;

import com.mrg.propertyweb.dataobject.DOHouseBuyerRequirement;
import com.mrg.propertyweb.dataobject.DOHouseShare;
import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.filters.DOPropertyFilter;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Suranga
 */
public interface IDAOHouseBuyer {

    public String createBuyerRequirement(DOHouseBuyerRequirement buyerRequirement) throws CustomException;

    public void updateBuyerRequirement(DOHouseBuyerRequirement buyerRequirement) throws CustomException;

    public DOHouseBuyerRequirement getBuyerRequirement(String buyerRequirementId) throws CustomException;

    public void deleteBuyerRequirement(String buyerRequirementId) throws CustomException;

    public boolean isExistsByBuyerRequirementId(String buyerRequirementId) throws CustomException;

    public ArrayList<DOHouseShare> buyerRequirementMatchList(DOHouseBuyerRequirement houseBuyerRequirement, int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException;

    public int buyerRequirementMatchCount(DOHouseBuyerRequirement landBuyerRequirement, List<DOPropertyFilter> filterData) throws CustomException;

    public ArrayList<DOHouseShare> buyerRequirementShareList(String buyerRequirementId) throws CustomException;

}
