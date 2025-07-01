/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.service;

import com.mrg.propertyweb.dataobject.DOAgentCallRecording;
import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.dataobject.DOCommunicationTrail;
import com.mrg.propertyweb.dataobject.DOListCountResult;
import com.mrg.propertyweb.filters.DOPropertyFilter;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Yohan
 */
public interface ICommunicationTrailManager {

    /**
     * Create Communication Trail
     *
     * @param communicationTrail
     * @return Communication Trail details
     * @throws CustomException
     */
    public DOCommunicationTrail create(DOCommunicationTrail communicationTrail) throws CustomException;

    /**
     * Update Communication Trail
     *
     * @param communicationTrail
     * @return CommunicationTrail details
     * @throws CustomException
     */
    public DOCommunicationTrail update(DOCommunicationTrail communicationTrail) throws CustomException;

    /**
     * get Communication Trail details
     *
     * @param communicationTrailId
     * @return CommunicationTrail details
     * @throws CustomException
     */
    public DOCommunicationTrail get(String communicationTrailId) throws CustomException;

    /**
     * delete Communication Trail
     *
     * @param communicationTrailId
     * @throws CustomException
     */
    public void delete(String communicationTrailId) throws CustomException;

    /**
     * get Communication Trail list
     *
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return CommunicationTrail list
     * @throws CustomException
     */
    public ArrayList<DOCommunicationTrail> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException;

    /**
     *
     * get CommunicationTrail count
     *
     * @param filterData
     * @return CommunicationTrail count
     * @throws CustomException
     */
    public DOListCountResult count(List<DOPropertyFilter> filterData) throws CustomException;

    /**
     * get CommunicationTrail list by property Id
     *
     * @param propertyId
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return
     * @throws CustomException
     */
    public ArrayList<DOCommunicationTrail> listByProperty(String propertyId, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException;

    /**
     * get CommunicationTrail count by property Id
     *
     * @param propertyId
     * @param filterData
     * @return
     * @throws CustomException
     */
    public DOListCountResult countByProperty(String propertyId, List<DOPropertyFilter> filterData) throws CustomException;

    /**
     * Agent Recording Upload
     *
     * @param callRecording
     * @param uploadedFileName
     * @param contentType
     * @param fileName
     * @return AgentCallRecording
     * @throws CustomException
     */
    public DOAgentCallRecording agentRecordingUpload(DOAgentCallRecording callRecording, String uploadedFileName, String contentType, String fileName) throws CustomException;

    /**
     * Agent Recording List
     *
     * @param agentId
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return Agent Recording List
     * @throws CustomException
     */
    public ArrayList<DOAgentCallRecording> agentRecordingList(String agentId,int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException;

    /**
     * get Recording count by Agent Id
     *
     * @param agentId
     * @param filterData
     * @return
     * @throws CustomException
     */
    public DOListCountResult agentRecordingCount(String agentId, List<DOPropertyFilter> filterData) throws CustomException;

    /**
     * Agent Recording Attach
     *
     * @param recordingId
     * @param attach
     * @param type
     * @return Agent Recording
     * @throws CustomException
     */
    public DOAgentCallRecording agentRecordingAttach(String recordingId, boolean attach, String type) throws CustomException;
}
