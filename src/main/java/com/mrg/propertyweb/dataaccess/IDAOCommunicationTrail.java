/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataaccess;

import com.mrg.propertyweb.dataobject.DOAgentCallRecording;
import com.mrg.propertyweb.filters.DOPropertyFilter;
import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.dataobject.DOCommunicationTrail;
import com.mrg.propertyweb.dataobject.DOListCountResult;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Yohan
 */
public interface IDAOCommunicationTrail {

    public String create(DOCommunicationTrail communicationTrail) throws CustomException;

    public void update(DOCommunicationTrail communicationTrail) throws CustomException;

    public DOCommunicationTrail get(String CommunicationTrailId) throws CustomException;

    public boolean delete(String CommunicationTrailId) throws CustomException;

    public boolean isExistsById(String CommunicationTrailId) throws CustomException;

    public ArrayList<DOCommunicationTrail> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException;

    public int count(List<DOPropertyFilter> filterData) throws CustomException;

    public boolean isPropertyExistsById(String pid) throws CustomException;

    public ArrayList<DOCommunicationTrail> listByProperty(String propertyId, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException;

    public String agentRecordingUpload(DOAgentCallRecording agentCallRecording) throws CustomException;

    public DOAgentCallRecording getAgentCallRecording(String agentCallRecordingId) throws CustomException;

    public ArrayList<DOAgentCallRecording> agentCallRecordingList(String agentId, int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException;

    public boolean isAgentCallRecordingExists(String agentCallRecordingId) throws CustomException;

    public boolean agentCallRecordingAttach(String agentCallRecordingId, boolean attach, String type) throws CustomException;

    public int countByProperty(String propertyId, List<DOPropertyFilter> filterData) throws CustomException;

    public int agentCallRecordingCount(String agentId, List<DOPropertyFilter> filterData) throws CustomException;

}
