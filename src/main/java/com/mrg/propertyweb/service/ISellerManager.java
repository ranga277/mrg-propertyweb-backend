/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.service;

import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.dataobject.DOSeller;
import com.mrg.propertyweb.dataobject.DOListCountResult;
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
     * @param seller
     * @return seller details
     * @throws CustomException
     */
    public DOSeller create(DOSeller seller) throws CustomException;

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
     * activate Seller
     *
     * @param sellerId
     * @return seller details
     * @throws CustomException
     */
    public DOSeller activate(String sellerId) throws CustomException;

    /**
     * deactivate Seller
     *
     * @param sellerId
     * @return seller details
     * @throws CustomException
     */
    public DOSeller deactivate(String sellerId) throws CustomException;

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
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @param deleted
     * @return seller list
     * @throws CustomException
     */
    public ArrayList<DOSeller> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending, boolean deleted) throws CustomException;

    /**
     *
     * get seller count
     *
     * @param filterData
     * @param deleted
     * @return seller count
     * @throws CustomException
     */
    public DOListCountResult count(List<DOPropertyFilter> filterData, boolean deleted) throws CustomException;

}
