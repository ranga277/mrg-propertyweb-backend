/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataaccess;

import com.mrg.propertyweb.dataobject.DOLandBuyerRequirement;
import com.mrg.propertyweb.dataobject.DOLandShare;
import com.mrg.propertyweb.exceptions.CustomException;
import java.util.ArrayList;

/**
 *
 * @author Suranga
 */
public interface IDAOLandBuyer {

    public String createBuyerRequirement(DOLandBuyerRequirement buyerRequirement) throws CustomException;

    public void updateBuyerRequirement(DOLandBuyerRequirement buyerRequirement) throws CustomException;

    public DOLandBuyerRequirement getBuyerRequirement(String buyerRequirementId) throws CustomException;

    public void deleteBuyerRequirement(String buyerRequirementId) throws CustomException;

    public boolean isExistsByBuyerRequirementId(String buyerRequirementId) throws CustomException;

    public ArrayList<DOLandShare> buyerRequirementMatchList(DOLandBuyerRequirement landBuyerRequirement, int skip, int limit) throws CustomException;

    public int buyerRequirementMatchCount(DOLandBuyerRequirement landBuyerRequirement) throws CustomException;

    public ArrayList<DOLandShare> buyerRequirementShareList(String buyerRequirementId) throws CustomException;

}
