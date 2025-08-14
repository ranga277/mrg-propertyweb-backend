/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataaccess;

import com.mrg.propertyweb.dataobject.DOApartmentBuyerRequirement;
import com.mrg.propertyweb.dataobject.DOApartmentUnitShare;
import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.filters.DOPropertyFilter;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Suranga
 */
public interface IDAOApartmentBuyer {

    public String createBuyerRequirement(DOApartmentBuyerRequirement buyerRequirement) throws CustomException;

    public void updateBuyerRequirement(DOApartmentBuyerRequirement buyerRequirement) throws CustomException;

    public DOApartmentBuyerRequirement getBuyerRequirement(String buyerRequirementId) throws CustomException;

    public void deleteBuyerRequirement(String buyerRequirementId) throws CustomException;

    public boolean isExistsByBuyerRequirementId(String buyerRequirementId) throws CustomException;

    public ArrayList<DOApartmentUnitShare> buyerRequirementMatchList(DOApartmentBuyerRequirement apartmentBuyerRequirement, int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException;

    public int buyerRequirementMatchCount(DOApartmentBuyerRequirement apartmentBuyerRequirement, List<DOPropertyFilter> filterData) throws CustomException;

    public ArrayList<DOApartmentUnitShare> buyerRequirementShareList(String buyerRequirementId) throws CustomException;

}
