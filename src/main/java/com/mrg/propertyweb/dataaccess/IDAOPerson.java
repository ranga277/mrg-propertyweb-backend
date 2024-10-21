/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataaccess;

import com.mrg.propertyweb.filters.DOPropertyFilter;
import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.dataobject.DOPerson;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Suranga
 */
public interface IDAOPerson {

    public String create(DOPerson person) throws CustomException;

    public void update(DOPerson person) throws CustomException;

    public DOPerson get(String personId) throws CustomException;

    public DOPerson getDeletedPerson(String personId) throws CustomException;

    public DOPerson getByPhoneNumber(String phoneNumber) throws CustomException;

    public boolean delete(String personId) throws CustomException;

    public boolean remove(String personId) throws CustomException;

    public boolean isExistsById(String personId) throws CustomException;

    public boolean isExistsByDeletedId(String personId) throws CustomException;

    public boolean isPersonExistsByEmail(String email) throws CustomException;

    public boolean isPersonExistsByPhoneNumber(String phoneNumber) throws CustomException;

    public ArrayList<DOPerson> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending, boolean deleted) throws CustomException;

    public int count(List<DOPropertyFilter> filterData, boolean deleted) throws CustomException;

}
