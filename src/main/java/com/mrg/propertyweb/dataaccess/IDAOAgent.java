/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataaccess;

import com.mrg.propertyweb.filters.DOPropertyFilter;
import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.dataobject.DOAgent;
import com.mrg.propertyweb.dataobject.DOAgentListItem;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Suranga
 */
public interface IDAOAgent {

    public String create(DOAgent agent) throws CustomException;

    public void update(DOAgent agent) throws CustomException;

    public DOAgent get(String agentId) throws CustomException;

    public void activate(String agentId) throws CustomException;

    public void deactivate(String agentId) throws CustomException;

    public void delete(String agentId) throws CustomException;

    public boolean isExistsById(String agentId) throws CustomException;

    public boolean isExistsByEmail(String email) throws CustomException;

    public boolean isExistsByMobileNumber(String mobileNumber) throws CustomException;

    public boolean isExistsByIdNumber(String idNumber) throws CustomException;

    public ArrayList<DOAgentListItem> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException;

    public int count(List<DOPropertyFilter> filterData) throws CustomException;

    public void setStatus(String sellerId, String status) throws CustomException;

    public String getStatus(String sellerId) throws CustomException;

}
