/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.service;

import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.dataobject.DOSeller;
import com.mrg.propertyweb.dataobject.DOListCountResult;
import com.mrg.propertyweb.dataobject.DOSellerListItem;
import com.mrg.propertyweb.dataobject.DOStatusDetail;
import com.mrg.propertyweb.filters.DOPropertyFilter;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Suranga
 */
public interface ISellerManager {

    /**
     * Create Seller
     *
     * @param userId
     * @param seller
     * @return seller details
     * @throws CustomException
     */
    public DOSeller create(String userId,DOSeller seller) throws CustomException;

    /**
     * Update Seller
     *
     * @param seller
     * @return seller details
     * @throws CustomException
     */
    public DOSeller update(DOSeller seller) throws CustomException;

    /**
     * get Seller details
     *
     * @param sellerId
     * @return seller details
     * @throws CustomException
     */
    public DOSeller get(String sellerId) throws CustomException;

    /**
     * delete seller
     *
     * @param sellerId
     * @throws CustomException
     */
    public void delete(String sellerId) throws CustomException;

    /**
     * get seller list
     *
     * @param userId
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return seller list
     * @throws CustomException
     */
    public ArrayList<DOSellerListItem> list(String userId, int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException;

    /**
     *
     * get seller count
     *
     * @param userId
     * @param filterData
     * @return seller count
     * @throws CustomException
     */
    public DOListCountResult count(String userId, List<DOPropertyFilter> filterData) throws CustomException;

    /**
     * Seller set status
     *
     * @param sellerId
     * @param status
     * @throws CustomException
     */
    public void setStatus(String sellerId, String status) throws CustomException;

    /**
     *
     * @param sellerId
     * @return
     * @throws CustomException
     */
    public DOStatusDetail getStatus(String sellerId) throws CustomException;

}
