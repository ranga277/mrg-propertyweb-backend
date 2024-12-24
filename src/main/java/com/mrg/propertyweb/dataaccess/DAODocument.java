/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataaccess;

import com.mrg.propertyweb.filters.DOPropertyFilter;
import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.exceptions.DatabaseException;
import com.mrg.propertyweb.dataaccess.util.DAODataFillUtil;
import com.mrg.propertyweb.dataobject.DODocument;
import com.mrg.propertyweb.dbmanager.IDbFactory;
import com.mrg.propertyweb.filters.FilterUtil;
import com.mrg.propertyweb.util.DataUtil;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.neo4j.driver.Result;
import org.neo4j.driver.Session;
import org.neo4j.driver.Value;

/**
 *
 * @author Suranga
 */
public class DAODocument implements IDAODocument {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    IDbFactory dbFactory;

    DAODocument(IDbFactory db) {
        dbFactory = db;
    }

    /**
     * Document create
     *
     * @param document
     * @return id
     * @throws CustomException
     */
    @Override
    public String create(DODocument document) throws CustomException {

        try {

            long currentTime = Instant.now().getEpochSecond();
            Map<String, Object> params = new HashMap<>();
            params.put("documentId", document.getDocumentId());
            params.put("referenceId", document.getReferenceId());
            params.put("remark", document.getRemark());
            params.put("name", document.getName());
            params.put("description", document.getDescription());
            params.put("type", document.getType());
            params.put("status", DataUtil.STATUS_NEW);
            params.put("accepted", false);
            params.put("received", document.isReceived());
            params.put("predefined", document.isPredefined());
            params.put("mediaType", document.getMediaType());
            params.put("sortIndex", document.getSortIndex());
            params.put("createdAt", currentTime);
            params.put("updatedAt", 0);

            String qString = "CREATE (a:Document {"
                    + "documentId:$documentId, "
                    + "referenceId:$referenceId, "
                    + "remark:$remark, "
                    + "name:$name, "
                    + "description:$description, "
                    + "type:$type, "
                    + "status:$status, "
                    + "accepted:$accepted, "
                    + "received:$received, "
                    + "predefined:$predefined, "
                    + "mediaType:$mediaType, "
                    + "sortIndex:$sortIndex, "
                    + "createdAt:$createdAt, "
                    + "updatedAt:$updatedAt} ) RETURN a";

            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(qString, params);
                    return null;
                });
            }

            return document.getDocumentId();

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    /**
     * Document update
     *
     * @param document
     * @throws CustomException
     */
    @Override
    public void update(DODocument document) throws CustomException {
        try {

            long currentTime = Instant.now().getEpochSecond();

            Map<String, Object> params = new HashMap<>();
            params.put("documentId", document.getDocumentId());
            params.put("referenceId", document.getReferenceId());
            params.put("remark", document.getRemark());
            params.put("name", document.getName());
            params.put("description", document.getDescription());
            params.put("type", document.getType());
            params.put("mediaType", document.getMediaType());
            params.put("sortIndex", document.getSortIndex());
            params.put("updatedAt", currentTime);

            String qString = "MATCH (a:Document {documentId:$documentId}) SET "
                    + "a.name = $name, "
                    + "a.description = $description, "
                    + "a.remark = $remark, "
                    + "a.type = $type, "
                    + "a.mediaType = $mediaType, "
                    + "a.referenceId = $referenceId, "
                    + "a.sortIndex = $sortIndex, "
                    + "a.updatedAt = $updatedAt RETURN a";

            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(qString, params);
                    return null;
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
     * Document accept
     *
     * @param documentId
     * @throws CustomException
     */
    @Override
    public void accept(String documentId) throws CustomException {
        try {

            long currentTime = Instant.now().getEpochSecond();

            String queryString = "MATCH (a:Document {documentId:'" + documentId + "'}) SET a.accepted = true , a.status = '" + DataUtil.STATUS_ACCEPTED + "', a.updatedAt = " + currentTime + " RETURN a";

            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(queryString);
                    return null;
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
     * Document reject
     *
     * @param documentId
     * @param remark
     * @throws CustomException
     */
    @Override
    public void reject(String documentId, String remark) throws CustomException {
        try {

            long currentTime = Instant.now().getEpochSecond();

            Map<String, Object> params = new HashMap<>();
            params.put("documentId", documentId);
            params.put("remark", remark);
            params.put("status", DataUtil.STATUS_REJECTED);
            params.put("currentTime", currentTime);

            String queryString = "MATCH (a:Document {documentId: $documentId}) "
                    + "SET a.accepted = false, "
                    + "a.remark = $remark, "
                    + "a.status = $status, "
                    + "a.updatedAt = $currentTime "
                    + "RETURN a";

            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(queryString, params);
                    return null;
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
     * Document details get
     *
     * @param documentId
     * @return Document details
     * @throws CustomException
     */
    @Override
    public DODocument get(String documentId) throws CustomException {
        try {
            String queryString = "MATCH (a:Document) WHERE a.documentId = '" + documentId + "' RETURN a";

            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    DODocument document = null;
                    Result result = (Result) tx.run(queryString);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        document = DAODataFillUtil.getDocument(vData);
                        break;
                    }
                    return document;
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
     * Document details get by reference Id
     *
     * @param referenceId
     * @return Document details
     * @throws CustomException
     */
    @Override
    public DODocument getByReferenceId(String referenceId) throws CustomException {
        try {

            String queryString = "MATCH (a:Document) WHERE a.referenceId = '" + referenceId + "' RETURN a";

            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    DODocument document = null;
                    Result result = (Result) tx.run(queryString);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        document = DAODataFillUtil.getDocument(vData);
                        break;
                    }
                    return document;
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
     * Document delete
     *
     * @param documentId
     * @throws CustomException
     */
    @Override
    public void delete(String documentId) throws CustomException {

        try {

            String queryString = "MATCH (a:Document {documentId: '" + documentId + "'}) DETACH DELETE a";
            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(queryString);
                    return null;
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
     * Document is exists by documentId
     *
     *
     * @param documentId
     * @return isExist or not
     * @throws CustomException
     */
    @Override
    public boolean isExistsById(String documentId) throws CustomException {
        try {
            String queryString = "MATCH (a:Document) WHERE a.documentId = '" + documentId + "' RETURN a";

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
     * Document is exists by referenceId
     *
     * @param referenceId
     * @return is exist or not
     * @throws CustomException
     */
    @Override
    public boolean isExistsByReferenceId(String referenceId) throws CustomException {

        try {

            String queryString = "MATCH (a:Document {referenceId: '" + referenceId + "'} ) WHERE a:Document RETURN a";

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
     * Document list
     *
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return Document list
     * @throws CustomException
     */
    @Override
    public ArrayList<DODocument> list(int skip, int limit, List<DOPropertyFilter> filterData,
            ArrayList<String> orderFields, boolean isDescending) throws CustomException {

        try {

            String label = "Document";
            String queryString = "MATCH (a:" + label + ") ";

            String whereClause = "";
            if (filterData != null && !filterData.isEmpty()) {
                whereClause = FilterUtil.generateWhereClause("a", (ArrayList<DOPropertyFilter>) filterData);
            }
            if (!whereClause.isEmpty()) {
                queryString = queryString + " WHERE " + whereClause;
            }
            queryString = queryString + " RETURN a ";

            if (orderFields != null && !orderFields.isEmpty()) {
                String orderStr = String.join(",a.", orderFields);
                queryString = queryString + "ORDER BY a." + orderStr;
                if (isDescending) {
                    queryString += " DESC";
                }
            } else {
                queryString = queryString + "ORDER BY a.documentId";
                if (isDescending) {
                    queryString += " DESC";
                }
            }
            queryString = queryString + " SKIP " + skip + " LIMIT " + limit;

            try (Session session = dbFactory.getSession()) {

                ArrayList<DODocument> list = new ArrayList<>();
                final String sql = queryString;
                return session.executeRead(tx -> {

                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        list.add(DAODataFillUtil.getDocument(vData));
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
     * Document count
     *
     * @param filterData
     * @return Document count
     * @throws CustomException
     */
    @Override
    public int count(List<DOPropertyFilter> filterData) throws CustomException {

        try {

            String whereClause = "";
            String label = "Document";
            String queryString = "MATCH (a:" + label + ") ";
            if (filterData != null && !filterData.isEmpty()) {
                whereClause = FilterUtil.generateWhereClause("a", (ArrayList<DOPropertyFilter>) filterData);
            }

            if (!whereClause.isEmpty()) {
                queryString = queryString + " WHERE " + whereClause;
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
     * Document receive
     *
     * @param documentId
     * @param mediaType
     * @throws CustomException
     */
    @Override
    public void receive(String documentId, String mediaType) throws CustomException {
        try {

            long currentTime = Instant.now().getEpochSecond();

            Map<String, Object> params = new HashMap<>();
            params.put("documentId", documentId);
            params.put("mediaType", mediaType);
            params.put("status", DataUtil.STATUS_NEW);
            params.put("currentTime", currentTime);

            String queryString = "MATCH (a:Document {documentId: $documentId}) "
                    + "SET a.received = true, "
                    + "a.mediaType = $mediaType, "
                    + "a.remark = '', "
                    + "a.status = $status, "
                    + "a.updatedAt = $currentTime "
                    + "RETURN a";

            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(queryString, params);
                    return null;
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
     * Document reject
     *
     * @param documentId
     * @param sortIndex
     * @throws CustomException
     */
    @Override
    public void setSortIndex(String documentId, int sortIndex) throws CustomException {
        try {

            long currentTime = Instant.now().getEpochSecond();

            String queryString = "MATCH (a:Document {documentId:'" + documentId + "'}) SET a.sortIndex =" + sortIndex + " , a.updatedAt = " + currentTime + " RETURN a";

            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(queryString);
                    return null;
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
    public void setDocumentStatus(String documentId, String status) throws CustomException {
        try {
            long currentTime = Instant.now().getEpochSecond();
            String queryString = "MATCH (d:Document {documentId:'" + documentId + "'}) SET d.status = '" + status + "', d.updatedAt = " + currentTime + " CREATE (ds:DocumentState{ documentId: '" + documentId + "', currentState: d.status, changedState: '" + status + "', createdAt: " + currentTime + "}) RETURN d";
            System.out.println(queryString);
            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(queryString);
                    return null;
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
    public void clear(String documentId) throws CustomException {
        try {

            long currentTime = Instant.now().getEpochSecond();

            Map<String, Object> params = new HashMap<>();
            params.put("documentId", documentId);
            params.put("status", DataUtil.STATUS_NEW);
            params.put("currentTime", currentTime);

            String queryString = "MATCH (a:Document {documentId: $documentId}) "
                    + "SET a.accepted = false,"
                    + "a.received = false,"
                    + "a.status = $status,"
                    + "a.updatedAt = $currentTime "
                    + "RETURN a";

            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(queryString, params);
                    return null;
                });
            }

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

}
