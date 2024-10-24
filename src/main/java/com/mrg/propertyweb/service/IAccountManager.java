/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.service;

import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.dataobject.DOAccount;
import com.mrg.propertyweb.dataobject.DOListCountResult;
import com.mrg.propertyweb.dataobject.DOAccountLoginRequest;
import com.mrg.propertyweb.dataobject.DOAccountLoginResult;
import com.mrg.propertyweb.filters.DOPropertyFilter;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Suranga
 */
public interface IAccountManager {

    /**
     * Create Account
     *
     * @param account
     * @return account details
     * @throws CustomException
     */
    public DOAccount create(DOAccount account) throws CustomException;

    /**
     * Update Account
     *
     * @param account
     * @return account details
     * @throws CustomException
     */
    public DOAccount update(DOAccount account) throws CustomException;

    /**
     * get Account details
     *
     * @param accountId
     * @return account details
     * @throws CustomException
     */
    public DOAccount get(String accountId) throws CustomException;

    /**
     * delete account
     *
     * @param accountId
     * @return true/false deleted or not
     * @throws CustomException
     */
    public boolean delete(String accountId) throws CustomException;

    /**
     *
     * remove account
     *
     * @param accountId
     * @return true/false removed or not
     * @throws CustomException
     */
    public boolean remove(String accountId) throws CustomException;

    /**
     * get account list
     *
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @param deleted
     * @return account list
     * @throws CustomException
     */
    public ArrayList<DOAccount> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending, boolean deleted) throws CustomException;

    /**
     *
     * get account count
     *
     * @param filterData
     * @param deleted
     * @return account count
     * @throws CustomException
     */
    public DOListCountResult count(List<DOPropertyFilter> filterData, boolean deleted) throws CustomException;

    /**
     *
     * @param accountLoginRequest
     * @return
     * @throws CustomException
     */
    public DOAccountLoginResult accountLogin(DOAccountLoginRequest accountLoginRequest) throws CustomException;

    /**
     *
     * @param accountId
     * @throws CustomException
     */
    public void accountLogout(String accountId) throws CustomException;

    /**
     *
     * @param refreshToken
     * @return
     * @throws CustomException
     */
    public DOAccountLoginResult accountRefresh(String refreshToken) throws CustomException;

}
