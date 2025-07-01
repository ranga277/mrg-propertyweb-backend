/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataaccess;

import com.mrg.propertyweb.dataaccess.util.DAOCommonDataUtil;
import com.mrg.propertyweb.filters.DOPropertyFilter;
import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.exceptions.DatabaseException;
import com.mrg.propertyweb.dataaccess.util.DAODataFillUtil;
import com.mrg.propertyweb.dataobject.DOAgentCallRecording;
import com.mrg.propertyweb.dataobject.DOCommunicationTrail;
import com.mrg.propertyweb.dataobject.DODocument;
import com.mrg.propertyweb.dataobject.DOListCountResult;
import com.mrg.propertyweb.dbmanager.IDbFactory;
import com.mrg.propertyweb.filters.FilterUtil;
import com.mrg.propertyweb.util.DataUtil;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.neo4j.driver.Result;
import org.neo4j.driver.Session;
import org.neo4j.driver.Value;

/**
 *
 * @author Yohan
 */
public class DAOCommunicationTrail implements IDAOCommunicationTrail {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    IDbFactory dbFactory;

    DAOCommunicationTrail(IDbFactory db) {
        dbFactory = db;
    }

    /**
     * Communication Trail create
     *
     * @param communicationTrail
     * @return id
     * @throws CustomException
     */
    @Override
    public String create(DOCommunicationTrail communicationTrail) throws CustomException {

        try {

            String id = UUID.randomUUID().toString();

            long currentTime = Instant.now().getEpochSecond();

            Map<String, Object> params = new HashMap<>();
            params.put("communicationTrailId", id);
            params.put("type", communicationTrail.getType());
            params.put("propertyId", communicationTrail.getPropertyId());
            params.put("ownerId", communicationTrail.getOwnerId());
            params.put("ownerName", communicationTrail.getOwnerName());
            params.put("action", communicationTrail.getAction());
            params.put("comment", communicationTrail.getComment());
            params.put("actionAt", communicationTrail.getActionAt());
            params.put("referenceId", communicationTrail.getReferenceId());
            params.put("createdAt", currentTime);
            params.put("updatedAt", 0);
            params.put("deleted", false);

            String queryString = "CREATE (ct:CommunicationTrail {"
                    + "communicationTrailId:$communicationTrailId, "
                    + "type:$type, "
                    + "propertyId:$propertyId, "
                    + "ownerId:$ownerId, "
                    + "ownerName:$ownerName, "
                    + "action:$action, "
                    + "comment:$comment, "
                    + "referenceId:$referenceId, "
                    + "actionAt:$actionAt, "
                    + "createdAt:$createdAt, "
                    + "updatedAt:$updatedAt, "
                    + "deleted:$deleted"
                    + "}) WITH ct MATCH (p:Property {pid:$propertyId}) "
                    + "CREATE (p) -[:" + DAOCommonDataUtil.R_PROPERTY + "]->(ct)";
            for (DODocument attachment : communicationTrail.getAttachments()) {
                queryString += " WITH ct MATCH (at:Document {documentId: '" + attachment.getDocumentId() + "'}) CREATE (ct)-[:" + DAOCommonDataUtil.R_ATTACHMENT + "]->(at)";
            }

            String qString = queryString;

            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(qString, params);
                    return null;
                });

            }

            return id;

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    /**
     * CommunicationTrail update
     *
     * @param communicationTrail
     * @throws CustomException
     */
    @Override
    public void update(DOCommunicationTrail communicationTrail) throws CustomException {
        try {

            long currentTime = Instant.now().getEpochSecond();

            Map<String, Object> params = new HashMap<>();
            params.put("communicationTrailId", communicationTrail.getCommunicationTrailId());
            params.put("type", communicationTrail.getType());
            params.put("ownerId", communicationTrail.getOwnerId());
            params.put("ownerName", communicationTrail.getOwnerName());
            params.put("action", communicationTrail.getAction());
            params.put("comment", communicationTrail.getComment());
            params.put("actionAt", communicationTrail.getActionAt());
            params.put("updatedAt", currentTime);

            String qString = "MATCH (cm:CommunicationTrail {communicationTrailId:$communicationTrailId}) SET "
                    + "cm.type = $type, "
                    + "cm.ownerId = $ownerId, "
                    + "cm.ownerName = $ownerName, "
                    + "cm.action = $action, "
                    + "cm.comment = $comment, "
                    + "cm.actionAt = $actionAt, "
                    + "cm.updatedAt = $updatedAt "
                    + "RETURN cm";

            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(qString, params);
                    return null;
                });

                String deleteQueryDocument = "MATCH (a:CommunicationTrail {communicationTrailId: '" + communicationTrail.getCommunicationTrailId() + "'}) -[r:" + DAOCommonDataUtil.R_ATTACHMENT + "]-(d:Document) DELETE r";
                session.executeWrite(tx -> {
                    tx.run(deleteQueryDocument);
                    return null;
                });

                for (DODocument document : communicationTrail.getAttachments()) {
                    String sqlDocument = "MATCH (a:CommunicationTrail {communicationTrailId: '" + communicationTrail.getCommunicationTrailId() + "'}),(d:Document {documentId: '" + document.getDocumentId() + "'}) CREATE (a)-[r:" + DAOCommonDataUtil.R_ATTACHMENT + "]->(d)";
                    session.executeWrite(tx -> {
                        tx.run(sqlDocument);
                        return null;
                    });
                }
            }

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    /**
     * CommunicationTrail details get
     *
     * @param communicationTrailId
     * @return CommunicationTrail details
     * @throws CustomException
     */
    @Override
    public DOCommunicationTrail get(String communicationTrailId) throws CustomException {
        try {
            String queryString = "MATCH (cm:CommunicationTrail) WHERE cm.communicationTrailId = '" + communicationTrailId + "' RETURN cm";

            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    DOCommunicationTrail communicationTrail = null;
                    Result result = (Result) tx.run(queryString);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        communicationTrail = DAODataFillUtil.getCommunicationTrail(vData);
                        break;
                    }

                    if (communicationTrail != null) {

                        String queryString2 = "MATCH (a:CommunicationTrail {communicationTrailId: '" + communicationTrailId + "'}) -[:" + DAOCommonDataUtil.R_ATTACHMENT + "]-(d:Document) RETURN d";
                        Result result2 = (Result) tx.run(queryString2);
                        while (result2.hasNext()) {
                            Value vData2 = result2.next().fields().get(0).value();
                            communicationTrail.getAttachments().add(DAODataFillUtil.getDocument(vData2));
                        }
                    }
                    return communicationTrail;
                });
            }
        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    /**
     * CommunicationTrail delete
     *
     * @param communicationTrailId
     * @return deleted or not
     * @throws CustomException
     */
    @Override
    public boolean delete(String communicationTrailId) throws CustomException {
        boolean isDeleted = false;
        try {
            String queryString = "MATCH (a:CommunicationTrail {communicationTrailId:'" + communicationTrailId + "'}) SET a.deleted = true RETURN a";
            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(queryString);
                    return null;
                });
            }
            isDeleted = true;

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
        return isDeleted;
    }

    /**
     * CommunicationTrail is exists by communicationTrailId
     *
     *
     * @param communicationTrailId
     * @return isExist or not
     * @throws CustomException
     */
    @Override
    public boolean isExistsById(String communicationTrailId) throws CustomException {
        try {
            String queryString = "MATCH (a:CommunicationTrail) WHERE a.deleted = false and  a.communicationTrailId = '" + communicationTrailId + "' RETURN a";

            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    Result result = (Result) tx.run(queryString);
                    while (result.hasNext()) {
                        return true;
                    }
                    return false;
                });
            }
        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    /**
     * CommunicationTrail list
     *
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return CommunicationTrail list
     * @throws CustomException
     */
    @Override
    public ArrayList<DOCommunicationTrail> list(int skip, int limit, List<DOPropertyFilter> filterData,
            ArrayList<String> orderFields, boolean isDescending) throws CustomException {

        try {

            String label = "CommunicationTrail";
            String queryString = "MATCH (a:" + label + ") WHERE a.deleted = false ";

            String whereClause = "";
            if (filterData != null && !filterData.isEmpty()) {
                whereClause = FilterUtil.generateWhereClause("a", (ArrayList<DOPropertyFilter>) filterData);
            }
            if (!whereClause.isEmpty()) {
                queryString = queryString + " AND " + whereClause;
            }
            queryString = queryString + " RETURN a ";

            if (orderFields != null && !orderFields.isEmpty()) {
                String orderStr = String.join(",a.", orderFields);
                queryString = queryString + "ORDER BY a." + orderStr;
                if (isDescending) {
                    queryString += " DESC";
                }
            } else {
                queryString = queryString + "ORDER BY a.pid";
                if (isDescending) {
                    queryString += " DESC";
                }
            }
            queryString = queryString + " SKIP " + skip + " LIMIT " + limit;

            try (Session session = dbFactory.getSession()) {

                ArrayList<DOCommunicationTrail> list = new ArrayList<>();
                final String sql = queryString;
                return session.executeRead(tx -> {

                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        DOCommunicationTrail communicationTrail;
                        Value vData = result.next().fields().get(0).value();
                        communicationTrail = DAODataFillUtil.getCommunicationTrail(vData);
                        String queryString2 = "MATCH (a:CommunicationTrail {communicationTrailId: '" + communicationTrail.getCommunicationTrailId() + "'}) -[:" + DAOCommonDataUtil.R_ATTACHMENT + "]-(d:Document) RETURN d";
                        Result result2 = (Result) tx.run(queryString2);
                        while (result2.hasNext()) {
                            Value vData2 = result2.next().fields().get(0).value();
                            communicationTrail.getAttachments().add(DAODataFillUtil.getDocument(vData2));
                        }

                        list.add(communicationTrail);
                    }
                    return list;
                });
            }

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    /**
     * CommunicationTrail count
     *
     * @param filterData
     * @return CommunicationTrail count
     * @throws CustomException
     */
    @Override
    public int count(List<DOPropertyFilter> filterData) throws CustomException {

        try {

            String whereClause = "";
            String label = "CommunicationTrail";
            String queryString = "MATCH (a:" + label + ") WHERE a.deleted = false ";
            if (filterData != null && !filterData.isEmpty()) {
                whereClause = FilterUtil.generateWhereClause("a", (ArrayList<DOPropertyFilter>) filterData);
            }

            if (!whereClause.isEmpty()) {
                queryString = queryString + " AND " + whereClause;
            }

            queryString = queryString + " RETURN count(a) as count ";

            try (Session session = dbFactory.getSession()) {

                final String sql = queryString;
                return session.executeRead(tx -> {
                    int count = 0;
                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        count = vData.asInt();
                        break;
                    }
                    return count;
                });
            }

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }

    }

    /**
     * Property is exists
     *
     *
     * @param pid
     * @return isExist or not
     * @throws CustomException
     */
    @Override
    public boolean isPropertyExistsById(String pid) throws CustomException {
        try {
            String queryString = "MATCH (a:Property) WHERE a.pid = '" + pid + "' RETURN a";

            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    Result result = (Result) tx.run(queryString);
                    while (result.hasNext()) {
                        return true;
                    }
                    return false;
                });
            }
        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    /**
     *
     * @param propertyId
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return
     * @throws CustomException
     */
    @Override
    public ArrayList<DOCommunicationTrail> listByProperty(String propertyId, List<DOPropertyFilter> filterData,
            ArrayList<String> orderFields, boolean isDescending) throws CustomException {

        try {

            String label = "CommunicationTrail";
            String queryString = "MATCH (a:" + label + ") WHERE a.deleted = false and a.propertyId= '" + propertyId + "' ";

            String whereClause = "";
            if (filterData != null && !filterData.isEmpty()) {
                whereClause = FilterUtil.generateWhereClause("a", (ArrayList<DOPropertyFilter>) filterData);
            }
            if (!whereClause.isEmpty()) {
                queryString = queryString + " AND " + whereClause;
            }
            queryString = queryString + " RETURN a ";

            if (orderFields != null && !orderFields.isEmpty()) {
                String orderStr = String.join(",a.", orderFields);
                queryString = queryString + "ORDER BY a." + orderStr;
                if (isDescending) {
                    queryString += " DESC";
                }
            } else {
                queryString = queryString + "ORDER BY a.pid";
                if (isDescending) {
                    queryString += " DESC";
                }
            }

            try (Session session = dbFactory.getSession()) {

                ArrayList<DOCommunicationTrail> list = new ArrayList<>();
                final String sql = queryString;
                return session.executeRead(tx -> {

                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        DOCommunicationTrail communicationTrail;
                        Value vData = result.next().fields().get(0).value();
                        communicationTrail = DAODataFillUtil.getCommunicationTrail(vData);
                        String queryString2 = "MATCH (a:CommunicationTrail {communicationTrailId: '" + communicationTrail.getCommunicationTrailId() + "'}) -[:" + DAOCommonDataUtil.R_ATTACHMENT + "]-(d:Document) RETURN d";
                        Result result2 = (Result) tx.run(queryString2);
                        while (result2.hasNext()) {
                            Value vData2 = result2.next().fields().get(0).value();
                            communicationTrail.getAttachments().add(DAODataFillUtil.getDocument(vData2));
                        }

                        list.add(communicationTrail);
                    }
                    return list;
                });
            }

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    @Override
    public int countByProperty(String propertyId, List<DOPropertyFilter> filterData) throws CustomException {
        try {

            String label = "CommunicationTrail";
            String queryString = "MATCH (a:" + label + ") WHERE a.deleted = false and a.propertyId= '" + propertyId + "' ";

            String whereClause = "";
            if (filterData != null && !filterData.isEmpty()) {
                whereClause = FilterUtil.generateWhereClause("a", (ArrayList<DOPropertyFilter>) filterData);
            }
            if (!whereClause.isEmpty()) {
                queryString = queryString + " AND " + whereClause;
            }

            queryString = queryString + " RETURN count(a) as count ";

            try (Session session = dbFactory.getSession()) {

                final String sql = queryString;
                return session.executeRead(tx -> {
                    int count = 0;
                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        count = vData.asInt();
                        break;
                    }
                    return count;
                });
            }

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    /**
     * Agent Recording Upload
     *
     * @param agentCallRecording
     * @return Agent CallRecording Id
     * @throws CustomException
     */
    @Override
    public String agentRecordingUpload(DOAgentCallRecording agentCallRecording) throws CustomException {

        try {

            long currentTime = Instant.now().getEpochSecond();

            Map<String, Object> params = new HashMap<>();
            params.put("recordingId", agentCallRecording.getRecordingId());
            params.put("agentId", agentCallRecording.getAgentId());
            params.put("mobileNumber", agentCallRecording.getMobileNumber());
            params.put("contactName", agentCallRecording.getContactName());
            params.put("note", agentCallRecording.getNote());
            params.put("recording", agentCallRecording.getRecording());
            params.put("ignored", agentCallRecording.isIgnored());
            params.put("attached", false);
            params.put("callDuration", agentCallRecording.getCallDuration());
            params.put("callEndedAt", agentCallRecording.getCallEndedAt());
            params.put("createdAt", currentTime);
            params.put("deleted", false);

            String queryString = "CREATE (cr:AgentCallRecording {"
                    + "recordingId:$recordingId, "
                    + "agentId:$agentId, "
                    + "mobileNumber:$mobileNumber, "
                    + "contactName:$contactName, "
                    + "note:$note, "
                    + "recording:$recording, "
                    + "ignored:$ignored, "
                    + "attached:$attached,"
                    + "callDuration:$callDuration, "
                    + "callEndedAt:$callEndedAt, "
                    + "createdAt:$createdAt, "
                    + "deleted:$deleted"
                    + "})";

            String qString = queryString;

            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(qString, params);
                    return null;
                });

            }

            return agentCallRecording.getRecordingId();

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    /**
     * Get Agent Call Recording
     *
     * @param agentCallRecordingId
     * @return AgentCallRecording
     * @throws CustomException
     */
    @Override
    public DOAgentCallRecording getAgentCallRecording(String agentCallRecordingId) throws CustomException {
        try {
            String queryString = "MATCH (cr:AgentCallRecording) WHERE cr.recordingId = '" + agentCallRecordingId + "' RETURN cr";

            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    DOAgentCallRecording agentCallRecording = null;
                    Result result = (Result) tx.run(queryString);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        agentCallRecording = DAODataFillUtil.getAgentCallRecording(vData);
                        break;
                    }

                    return agentCallRecording;
                });
            }
        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    /**
     * Agent Call Recording List
     *
     * @param agentId
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return Agent Call Recording List
     * @throws CustomException
     */
    @Override
    public ArrayList<DOAgentCallRecording> agentCallRecordingList(String agentId, int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException {

        try {

            String label = "AgentCallRecording";
            String queryString = "MATCH (cr:" + label + ") WHERE cr.deleted = false ";

            if (!agentId.equals(DataUtil.TYPE_ALL)) {
                queryString += " and cr.agentId = '" + agentId + "' ";
            }

            String whereClause = "";
            if (filterData != null && !filterData.isEmpty()) {
                whereClause = FilterUtil.generateWhereClause("cr", (ArrayList<DOPropertyFilter>) filterData);
            }
            if (!whereClause.isEmpty()) {
                queryString = queryString + " AND " + whereClause;
            }
            queryString = queryString + " RETURN cr ";

            if (orderFields != null && !orderFields.isEmpty()) {
                String orderStr = String.join(",cr.", orderFields);
                queryString = queryString + "ORDER BY cr." + orderStr;
                if (isDescending) {
                    queryString += " DESC";
                }
            } else {
                queryString = queryString + "ORDER BY cr.recordingId";
                if (isDescending) {
                    queryString += " DESC";
                }
            }
            queryString = queryString + " SKIP " + skip + " LIMIT " + limit;

            try (Session session = dbFactory.getSession()) {

                ArrayList<DOAgentCallRecording> list = new ArrayList<>();
                final String sql = queryString;
                return session.executeRead(tx -> {

                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        DOAgentCallRecording agentCallRecording;
                        Value vData = result.next().fields().get(0).value();
                        agentCallRecording = DAODataFillUtil.getAgentCallRecording(vData);
                        list.add(agentCallRecording);
                    }
                    return list;
                });
            }

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    @Override
    public int agentCallRecordingCount(String agentId, List<DOPropertyFilter> filterData) throws CustomException {
        try {

            String label = "AgentCallRecording";
            String queryString = "MATCH (cr:" + label + ") WHERE cr.deleted = false ";

            if (!agentId.equals(DataUtil.TYPE_ALL)) {
                queryString += " and cr.agentId = '" + agentId + "' ";
            }

            String whereClause = "";
            if (filterData != null && !filterData.isEmpty()) {
                whereClause = FilterUtil.generateWhereClause("cr", (ArrayList<DOPropertyFilter>) filterData);
            }
            if (!whereClause.isEmpty()) {
                queryString = queryString + " AND " + whereClause;
            }

            queryString = queryString + " RETURN count(cr) as count ";

            try (Session session = dbFactory.getSession()) {

                final String sql = queryString;
                return session.executeRead(tx -> {
                    int count = 0;
                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        count = vData.asInt();
                        break;
                    }
                    return count;
                });
            }

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    /**
     * Is Agent Call Recording Exists
     *
     * @param agentCallRecordingId
     * @return exists
     * @throws CustomException
     */
    @Override
    public boolean isAgentCallRecordingExists(String agentCallRecordingId) throws CustomException {
        try {
            String queryString = "MATCH (cr:AgentCallRecording) WHERE cr.recordingId = '" + agentCallRecordingId + "' RETURN cr";

            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    Result result = (Result) tx.run(queryString);
                    while (result.hasNext()) {
                        return true;
                    }

                    return false;
                });
            }
        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    /**
     * Agent Call Recording Attach
     *
     * @param agentCallRecordingId
     * @param attach
     * @return attached or not
     * @throws CustomException
     */
    @Override
    public boolean agentCallRecordingAttach(String agentCallRecordingId, boolean attach, String type) throws CustomException {
        boolean isAttached = false;
        try {
            String queryString = "MATCH (cr:AgentCallRecording {recordingId:'" + agentCallRecordingId + "'}) SET cr.attached = " + attach + ", cr.type = '" + type + "' RETURN cr";
            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(queryString);
                    return null;
                });
            }
            isAttached = true;

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
        return isAttached;
    }

}
