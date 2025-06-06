/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataaccess;

import com.mrg.propertyweb.dataobject.DOApartmentBuyerRequirement;
import com.mrg.propertyweb.dataobject.DOApartmentUnitShare;
import com.mrg.propertyweb.exceptions.CustomException;
import java.util.ArrayList;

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

    public ArrayList<DOApartmentUnitShare> buyerRequirementMatchList(DOApartmentBuyerRequirement apartmentBuyerRequirement, int skip, int limit) throws CustomException;

    public int buyerRequirementMatchCount(DOApartmentBuyerRequirement apartmentBuyerRequirement) throws CustomException;

    public ArrayList<DOApartmentUnitShare> buyerRequirementShareList(String buyerRequirementId) throws CustomException;

}
