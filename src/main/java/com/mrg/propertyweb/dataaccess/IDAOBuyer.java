/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataaccess;

import com.mrg.propertyweb.filters.DOPropertyFilter;
import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.dataobject.DOBuyer;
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

    public DOBuyer getDeletedBuyer(String buyerId) throws CustomException;

    public DOBuyer getByPhoneNumber(String phoneNumber) throws CustomException;

    public boolean delete(String buyerId) throws CustomException;

    public boolean remove(String buyerId) throws CustomException;

    public boolean isExistsById(String buyerId) throws CustomException;

    public boolean isExistsByDeletedId(String buyerId) throws CustomException;

    public boolean isBuyerExistsByEmail(String email) throws CustomException;

    public boolean isBuyerExistsByPhoneNumber(String phoneNumber) throws CustomException;

    public ArrayList<DOBuyer> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending, boolean deleted) throws CustomException;

    public int count(List<DOPropertyFilter> filterData, boolean deleted) throws CustomException;

}
