/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataaccess;

import com.mrg.propertyweb.filters.DOPropertyFilter;
import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.dataobject.DOBuyer;
import com.mrg.propertyweb.dataobject.DOBuyerListItem;
import com.mrg.propertyweb.dataobject.DOBuyerRequirement;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Suranga
 */
public interface IDAOBuyer {

    public String create(DOBuyer buyer) throws CustomException;

    public void update(DOBuyer buyer) throws CustomException;

    public DOBuyer get(String buyerId) throws CustomException;

    public void setStatus(String buyerId, String status) throws CustomException;

    public void delete(String buyerId) throws CustomException;

    public boolean isExistsById(String buyerId) throws CustomException;

    public boolean isBuyerExistsByEmail(String email) throws CustomException;

    public boolean isBuyerExistsByMobileNumber(String mobileNumber) throws CustomException;

    public ArrayList<DOBuyerListItem> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException;

    public int count(List<DOPropertyFilter> filterData) throws CustomException;

    public String getStatus(String buyerId) throws CustomException;

    public ArrayList<DOBuyerRequirement> buyerRequirementList(String buyerId, int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException;

    public int buyerRequirementCount(String buyerId, List<DOPropertyFilter> filterData) throws CustomException;

    public DOBuyerRequirement getBuyerRequirement(String buyerRequirementId) throws CustomException;

    public boolean isShare(String buyerRequirementId, String pid) throws CustomException;

    public void share(String buyerRequirementId, ArrayList<String> propertyIds) throws CustomException;

    public void shareInterest(String buyerRequirementId, String pid, boolean interest) throws CustomException;

}
