/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataaccess;

import com.google.gson.Gson;
import com.mrg.propertyweb.dataaccess.util.DAOCommonDataUtil;
import com.mrg.propertyweb.filters.DOPropertyFilter;
import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.exceptions.DatabaseException;
import com.mrg.propertyweb.dataaccess.util.DAODataFillUtil;
import com.mrg.propertyweb.dataobject.DOAgent;
import com.mrg.propertyweb.dataobject.DOAgentListItem;
import com.mrg.propertyweb.dataobject.DODocument;
import com.mrg.propertyweb.dbmanager.IDbFactory;
import com.mrg.propertyweb.filters.FilterUtil;
import com.mrg.propertyweb.util.DataUtil;
import com.mrg.propertyweb.util.JsonUtil;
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
 * @author Suranga
 */
public class DAOAgent implements IDAOAgent {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    IDbFactory dbFactory;
    Gson gson;

    DAOAgent(IDbFactory db) {
        dbFactory = db;
        gson = new Gson();
    }

    /**
     * Agent create
     *
     * @param agent
     * @return id
     * @throws CustomException
     */
    @Override
    public String create(DOAgent agent) throws CustomException {

        try {

            String id = UUID.randomUUID().toString();
            String allocateAreasSearchStr = JsonUtil.getAllocateAreasSearch(agent.getAllocateAreas().toString());

            long currentTime = Instant.now().getEpochSecond();

            Map<String, Object> params = new HashMap<>();
            params.put("agentId", id);
            params.put("salutation", agent.getSalutation());
            params.put("fullName", agent.getFullName());
            params.put("emails", gson.toJson(agent.getEmails()));
            params.put("mobileNumber", agent.getMobileNumber());
            params.put("sameAsMobile", agent.isSameAsMobile());
            params.put("whatsAppNumber", agent.getWhatsAppNumber());
            params.put("otherContactNumbers", gson.toJson(agent.getOtherContactNumbers()));
            params.put("address", agent.getAddress());
            params.put("propertyClass", agent.getPropertyClass());
            params.put("categories", agent.getCategories());
            params.put("transactionType", agent.getTransactionType());
            params.put("idNumber", agent.getIdNumber());
            params.put("idType", agent.getIdType());
            params.put("priceRangeMin", agent.getPriceRangeMin());
            params.put("priceRangeMax", agent.getPriceRangeMax());
            params.put("wholeCountry", agent.isWholeCountry());
            params.put("allocateAreas", gson.toJson(agent.getAllocateAreas()));
            params.put("allocateAreasSearch", allocateAreasSearchStr);
            params.put("staff", false);
            params.put("fieldOfficer", agent.isFieldOfficer());
            params.put("status", DataUtil.STATUS_REGISTERED);
            params.put("createdAt", currentTime);

            String queryString = "CREATE (a:Agent {"
                    + "agentId:$agentId,"
                    + "salutation:$salutation,"
                    + "fullName:$fullName,"
                    + "emails:$emails,"
                    + "mobileNumber:$mobileNumber,"
                    + "sameAsMobile:$sameAsMobile,"
                    + "whatsAppNumber:$whatsAppNumber,"
                    + "otherContactNumbers:$otherContactNumbers,"
                    + "address:$address,"
                    + "idNumber:$idNumber,"
                    + "idType:$idType,"
                    + "propertyClass:$propertyClass,"
                    + "categories:$categories,"
                    + "transactionType:$transactionType,"
                    + "status:$status,"
                    + "priceRangeMin:$priceRangeMin,"
                    + "priceRangeMax:$priceRangeMax,"
                    + "wholeCountry:$wholeCountry,"
                    + "allocateAreas:$allocateAreas,"
                    + "allocateAreasSearch:$allocateAreasSearch,"
                    + "staff:$staff,"
                    + "fieldOfficer:$fieldOfficer,"
                    + "createdAt:$createdAt,"
                    + "updatedAt:0} )";

            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(queryString, params);
                    return null;
                });

//                for (DOLocation allocateArea : agent.getAllocateAreas()) {
//                    String allocateAreaId = UUID.randomUUID().toString();
//                    String sqlAllocateArea = "MATCH (a:Agent {agentId: '" + id + "'}) CREATE (a)-[:" + DAOCommonDataUtil.R_ALLOCATE_AREA + "]->(z:AllocateArea  {allocateAreaId:'" + allocateAreaId + "', longitude:" + allocateArea.getLongitude() + ", latitude:" + allocateArea.getLatitude()
//                            + ", radius:" + allocateArea.getRadius() + ",cities:" + gson.toJson(allocateArea.getCities()) + "} )";
//                    session.executeWrite(tx -> {
//                        tx.run(sqlAllocateArea);
//                        return null;
//                    });
//                }
                for (DODocument document : agent.getDocuments()) {
                    String sqlDocument = "MATCH (a:Agent {agentId: '" + id + "'}),(d:Document {documentId: '" + document.getDocumentId() + "'}) CREATE (a)-[r:" + DAOCommonDataUtil.R_DOCUMENT + "]->(d)";
                    session.executeWrite(tx -> {
                        tx.run(sqlDocument);
                        return null;
                    });
                }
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
     * Agent update
     *
     * @param agent
     * @throws CustomException
     */
    @Override
    public void update(DOAgent agent) throws CustomException {
        try {

            long currentTime = Instant.now().getEpochSecond();
            String allocateAreasSearchStr = JsonUtil.getAllocateAreasSearch(agent.getAllocateAreas().toString());

            Map<String, Object> params = new HashMap<>();
            params.put("agentId", agent.getAgentId());
            params.put("salutation", agent.getSalutation());
            params.put("fullName", agent.getFullName());
            params.put("emails", gson.toJson(agent.getEmails()));
            params.put("mobileNumber", agent.getMobileNumber());
            params.put("sameAsMobile", agent.isSameAsMobile());
            params.put("whatsAppNumber", agent.getWhatsAppNumber());
            params.put("otherContactNumbers", gson.toJson(agent.getOtherContactNumbers()));
            params.put("address", agent.getAddress());
            params.put("propertyClass", agent.getPropertyClass());
            params.put("categories", agent.getCategories());
            params.put("transactionType", agent.getTransactionType());
            params.put("idNumber", agent.getIdNumber());
            params.put("idType", agent.getIdType());
            params.put("priceRangeMin", agent.getPriceRangeMin());
            params.put("priceRangeMax", agent.getPriceRangeMax());
            params.put("wholeCountry", agent.isWholeCountry());
            params.put("allocateAreas", gson.toJson(agent.getAllocateAreas()));
            params.put("allocateAreasSearch", allocateAreasSearchStr);
            params.put("fieldOfficer", agent.isFieldOfficer());
            params.put("updatedAt", currentTime);

            String deleteQString = "MATCH (a:Agent {agentId:'" + agent.getAgentId() + "'})"
                    + " OPTIONAL MATCH (a) -[r:" + DAOCommonDataUtil.R_DOCUMENT + "]-(d:Document)"
                    + " DELETE r";

            String queryString = "MATCH (a:Agent {agentId:$agentId}) SET "
                    + "a.salutation = $salutation,"
                    + "a.fullName = $fullName,"
                    + "a.mobileNumber = $mobileNumber,"
                    + "a.emails = $emails,"
                    + "a.whatsAppNumber= $whatsAppNumber,"
                    + "a.sameAsMobile= $sameAsMobile,"
                    + "a.otherContactNumbers= $otherContactNumbers,"
                    + "a.idNumber = $idNumber,"
                    + "a.idType = $idType,"
                    + "a.address = $address,"
                    + "a.propertyClass = $propertyClass,"
                    + "a.categories = $categories,"
                    + "a.transactionType = $transactionType,"
                    + "a.priceRangeMin = $priceRangeMin,"
                    + "a.priceRangeMax = $priceRangeMax,"
                    + "a.wholeCountry = $wholeCountry,"
                    + "a.allocateAreas = $allocateAreas,"
                    + "a.allocateAreasSearch = $allocateAreasSearch,"
                    + "a.fieldOfficer = $fieldOfficer,"
                    + "a.updatedAt = $updatedAt"
                    + " RETURN a";

            try (Session session = dbFactory.getSession()) {

                session.executeWrite(tx -> {
                    tx.run(deleteQString);
                    return null;
                });

                session.executeWrite(tx -> {
                    tx.run(queryString, params);
                    return null;
                });

//                for (DOLocation allocateArea : agent.getAllocateAreas()) {
//                    String allocateAreaId = UUID.randomUUID().toString();
//                    String sqlAllocateArea = "MATCH (a:Agent {agentId: '" + agent.getAgentId() + "'}) CREATE (a)-[:" + DAOCommonDataUtil.R_ALLOCATE_AREA + "]->(z:AllocateArea  {allocateAreaId:'" + allocateAreaId + "', longitude:" + allocateArea.getLongitude() + ", latitude:" + allocateArea.getLatitude()
//                            + ", radius:" + allocateArea.getRadius() + ",cities:" + gson.toJson(allocateArea.getCities()) + "} )";
//                    session.executeWrite(tx -> {
//                        tx.run(sqlAllocateArea);
//                        return null;
//                    });
//                }
                for (DODocument document : agent.getDocuments()) {
                    String sqlDocument = "MATCH (a:Agent {agentId: '" + agent.getAgentId() + "'}),(d:Document {documentId: '" + document.getDocumentId() + "'}) CREATE (a)-[r:" + DAOCommonDataUtil.R_DOCUMENT + "]->(d)";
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
     * Agent details get
     *
     * @param agentId
     * @return Agent details
     * @throws CustomException
     */
    @Override
    public DOAgent get(String agentId) throws CustomException {
        try {
            String queryString = "MATCH (a:Agent) WHERE a.agentId = '" + agentId + "' OPTIONAL MATCH (c:Account) WHERE c.accountId = a.agentId RETURN a,c";

            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    DOAgent agent = null;
                    Result result = (Result) tx.run(queryString);
                    while (result.hasNext()) {
                        org.neo4j.driver.Record record = result.next();
                        Value vData = record.get("a");
                        Value vAccount = record.get("c");
                        agent = DAODataFillUtil.getAgent(vData);
                        if (!vAccount.isNull()) {
                            agent.setHasAccount(true);
                        }
                        break;
                    }
                    if (agent != null) {
//                        String queryString2 = "MATCH (a:Agent {agentId: '" + agentId + "'}) -[:" + DAOCommonDataUtil.R_ALLOCATE_AREA + "]-(z:AllocateArea) RETURN z";
//                        Result result2 = (Result) tx.run(queryString2);
//                        while (result2.hasNext()) {
//                            Value vData2 = result2.next().fields().get(0).value();
//                            agent.getAllocateAreas().add(DAODataFillUtil.getLocation(vData2));
//                        }

                        String queryString3 = "MATCH (a:Agent {agentId: '" + agentId + "'}) -[:" + DAOCommonDataUtil.R_DOCUMENT + "]-(d:Document) RETURN d";
                        Result result3 = (Result) tx.run(queryString3);
                        while (result3.hasNext()) {
                            Value vData3 = result3.next().fields().get(0).value();
                            agent.getDocuments().add(DAODataFillUtil.getDocument(vData3));
                        }
                    }

                    return agent;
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
    public void activate(String agentId) throws CustomException {
        try {
            String queryString = "MATCH (a:Agent {agentId:'" + agentId + "'}) SET a.status = '" + DataUtil.STATUS_ACTIVE + "' RETURN a";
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
    public void deactivate(String agentId) throws CustomException {
        try {
            String queryString = "MATCH (a:Agent {agentId:'" + agentId + "'}) SET a.status = '" + DataUtil.STATUS_INACTIVE + "' RETURN a";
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
     * Agent delete
     *
     * @param agentId
     * @throws CustomException
     */
    @Override
    public void delete(String agentId) throws CustomException {
        try {
            String queryString = "MATCH (a:Agent {agentId:'" + agentId + "'}) SET a.status = '" + DataUtil.STATUS_DELETED + "' RETURN a";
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
     * Agent is exists by agentId
     *
     *
     * @param agentId
     * @return isExist or not
     * @throws CustomException
     */
    @Override
    public boolean isExistsById(String agentId) throws CustomException {
        try {
            String queryString = "MATCH (a:Agent) WHERE a.agentId = '" + agentId + "' RETURN a";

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

    public boolean isExists(String agentId) throws CustomException {

        try {

            String queryString = "MATCH (a:AgentDeleted) WHERE a.agentId = '" + agentId + "' RETURN a";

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
     * Agent is exists by mobile number
     *
     * @param mobileNumber
     * @return is exist or not
     * @throws CustomException
     */
    @Override
    public boolean isExistsByMobileNumber(String mobileNumber) throws CustomException {

        try {

            String queryString = "MATCH (a:Agent {mobileNumber: '" + mobileNumber + "'} ) WHERE a:Agent RETURN a";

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
     * Agent is exists by email
     *
     * @param email
     * @return is exist or not
     * @throws CustomException
     */
    @Override
    public boolean isExistsByEmail(String email) throws CustomException {

        try {

            String queryString = "MATCH (a:Agent {email: '" + email + "'} ) WHERE a:Agent RETURN a";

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
     * Agent is exists by Id Number
     *
     * @param idNumber
     * @return is exist or not
     * @throws CustomException
     */
    @Override
    public boolean isExistsByIdNumber(String idNumber) throws CustomException {

        try {

            String queryString = "MATCH (a:Agent {idNumber: '" + idNumber + "'} ) WHERE a:Agent RETURN a";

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
     * Agent list
     *
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return Agent list
     * @throws CustomException
     */
    @Override
    public ArrayList<DOAgentListItem> list(int skip, int limit, List<DOPropertyFilter> filterData,
            ArrayList<String> orderFields, boolean isDescending) throws CustomException {

        try {

            String label = "Agent";
            String queryString = "MATCH (a:" + label + ") ";

            String whereClause = "";
            if (filterData != null && !filterData.isEmpty()) {
                whereClause = FilterUtil.generateWhereClause("a", (ArrayList<DOPropertyFilter>) filterData);
            }
            if (!whereClause.isEmpty()) {
                queryString = queryString + " WHERE " + whereClause;
            }
            queryString = queryString + "  OPTIONAL MATCH (c:Account) WHERE c.accountId = a.agentId RETURN a,c ";

            if (orderFields != null && !orderFields.isEmpty()) {
                String orderStr = String.join(",a.", orderFields);
                queryString = queryString + "ORDER BY a." + orderStr;
                if (isDescending) {
                    queryString += " DESC";
                }
            } else {
                queryString = queryString + "ORDER BY a.agentId";
                if (isDescending) {
                    queryString += " DESC";
                }
            }
            queryString = queryString + " SKIP " + skip + " LIMIT " + limit;

            try (Session session = dbFactory.getSession()) {

                ArrayList<DOAgentListItem> list = new ArrayList<>();
                final String sql = queryString;
                return session.executeRead(tx -> {

                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        org.neo4j.driver.Record record = result.next();
                        Value vData = record.get("a");
                        Value vAccount = record.get("c");
                        DOAgentListItem agent = DAODataFillUtil.getAgentListItem(vData);
                        if (!vAccount.isNull()) {
                            agent.setHasAccount(true);
                        }
                        list.add(agent);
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
     * Agent count
     *
     * @param filterData
     * @return Agent count
     * @throws CustomException
     */
    @Override
    public int count(List<DOPropertyFilter> filterData) throws CustomException {

        try {

            String whereClause = "";
            String label = "Agent";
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

    @Override
    public void setStatus(String agentId, String status) throws CustomException {
        try {
            long currentTime = Instant.now().getEpochSecond();

            String queryString = "MATCH (a:Agent {agentId:'" + agentId + "'}) SET a.status = '" + status + "', a.updatedAt = " + currentTime + " RETURN a";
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
    public String getStatus(String agentId) throws CustomException {
        try {
            String queryString = "MATCH (a:Agent) WHERE a.agentId = '" + agentId + "' RETURN a";

            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    String sellerStatus = null;
                    Result result = (Result) tx.run(queryString);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        sellerStatus = vData.get("status").asString();
                        break;
                    }
                    return sellerStatus;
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
