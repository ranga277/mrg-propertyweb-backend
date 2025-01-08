/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataaccess;

import com.mrg.propertyweb.filters.DOPropertyFilter;
import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.dataobject.DOSeller;
import com.mrg.propertyweb.dataobject.DOSellerListItem;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Suranga
 */
public interface IDAOSeller {

    public String create(String userId, DOSeller seller) throws CustomException;

    public void update(DOSeller seller) throws CustomException;

    public DOSeller get(String sellerId) throws CustomException;

    public void delete(String sellerId) throws CustomException;

    public boolean isExistsById(String sellerId) throws CustomException;

    public boolean isSellerExistsByEmail(String email) throws CustomException;

    public boolean isSellerExistsByMobileNumber(String mobileNumber) throws CustomException;

    public ArrayList<DOSellerListItem> list(String userId, int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException;

    public int count(String userId, List<DOPropertyFilter> filterData) throws CustomException;

    public void setStatus(String sellerId, String status) throws CustomException;

    public String getStatus(String sellerId) throws CustomException;

}
