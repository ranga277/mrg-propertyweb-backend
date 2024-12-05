/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.service;

import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.dataobject.DOAgent;
import com.mrg.propertyweb.dataobject.DOAgentListItem;
import com.mrg.propertyweb.dataobject.DOListCountResult;
import com.mrg.propertyweb.dataobject.DOStatusDetail;
import com.mrg.propertyweb.filters.DOPropertyFilter;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Suranga
 */
public interface IAgentManager {

    /**
     * Create Agent
     *
     * @param agent
     * @return agent details
     * @throws CustomException
     */
    public DOAgent create(DOAgent agent) throws CustomException;

    /**
     * Update Agent
     *
     * @param agent
     * @return agent details
     * @throws CustomException
     */
    public DOAgent update(DOAgent agent) throws CustomException;

    /**
     * get Agent details
     *
     * @param agentId
     * @return agent details
     * @throws CustomException
     */
    public DOAgent get(String agentId) throws CustomException;

    /**
     * activate Agent
     *
     * @param agentId
     * @return agent details
     * @throws CustomException
     */
    public DOAgent activate(String agentId) throws CustomException;

    /**
     * deactivate Agent
     *
     * @param agentId
     * @return agent details
     * @throws CustomException
     */
    public DOAgent deactivate(String agentId) throws CustomException;

    /**
     * delete agent
     *
     * @param agentId
     * @throws CustomException
     */
    public void delete(String agentId) throws CustomException;

    /**
     * get agent list
     *
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return agent list
     * @throws CustomException
     */
    public ArrayList<DOAgentListItem> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException;

    /**
     *
     * get agent count
     *
     * @param filterData
     * @return agent count
     * @throws CustomException
     */
    public DOListCountResult count(List<DOPropertyFilter> filterData) throws CustomException;

    
      /**
     *
     * @param agentId
     * @param status
     * @return
     * @throws CustomException
     */
    public DOAgent setStatus(String agentId, String status) throws CustomException;

    /**
     *
     * @param agentId
     * @return
     * @throws CustomException
     */
    public DOStatusDetail getStatus(String agentId) throws CustomException;
}
