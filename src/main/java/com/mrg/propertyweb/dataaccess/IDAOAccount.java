/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataaccess;

import com.mrg.propertyweb.filters.DOPropertyFilter;
import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.dataobject.DOAccount;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Suranga
 */
public interface IDAOAccount {

    public void create(DOAccount account) throws CustomException;

    public void updateRoles(DOAccount account) throws CustomException;

    public void changePassword(DOAccount account) throws CustomException;

    public DOAccount get(String accountId) throws CustomException;

    public DOAccount getDeletedAccount(String accountId) throws CustomException;

    public void delete(String accountId) throws CustomException;

    public void activate(String accountId) throws CustomException;

    public void deactivate(String accountId) throws CustomException;

    public boolean isExistsById(String accountId) throws CustomException;

    public boolean isAccountExistsByUsername(String username) throws CustomException;

    public ArrayList<DOAccount> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending, boolean deleted) throws CustomException;

    public int count(List<DOPropertyFilter> filterData, boolean deleted) throws CustomException;

    public String getPasswordByUserName(String username) throws CustomException;

    public DOAccount getAccountByUserName(String username) throws CustomException;

}
