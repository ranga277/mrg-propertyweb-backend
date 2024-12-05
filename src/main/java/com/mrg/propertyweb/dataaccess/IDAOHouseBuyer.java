/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataaccess;

import com.mrg.propertyweb.dataobject.DOHouseBuyerRequirement;
import com.mrg.propertyweb.exceptions.CustomException;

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

    //public ArrayList<DOHouseUnitShare> buyerRequirementMatchList(DOHouseBuyerRequirement houseBuyerRequirement) throws CustomException;

    //public ArrayList<DOHouseUnitShare> buyerRequirementShareList(String buyerRequirementId) throws CustomException;

}
