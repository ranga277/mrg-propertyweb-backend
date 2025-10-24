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

import com.mrg.propertyweb.dataobject.DOActivity;
import com.mrg.propertyweb.dataobject.DOAgent;
import com.mrg.propertyweb.dataobject.DOBuyer;
import com.mrg.propertyweb.dataobject.DOPredefinedDocument;
import com.mrg.propertyweb.dataobject.DOProperty;
import com.mrg.propertyweb.dataobject.DOStaffTaskLabel;
import com.mrg.propertyweb.dataobject.DOTask;
import com.mrg.propertyweb.dataobject.DOTaskLabel;
import com.mrg.propertyweb.dataobject.DOWorkflow;
import com.mrg.propertyweb.dbmanager.IDbFactory;
import com.mrg.propertyweb.filters.AdvancedFilterUtil;
import com.mrg.propertyweb.filters.FilterOperator;
import com.mrg.propertyweb.filters.FilterUtil;
import com.mrg.propertyweb.util.DataUtil;
//import io.vertx.core.json.JsonObject;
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
public class DAOProperty implements IDAOProperty {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    IDbFactory dbFactory;
    Gson gson = new Gson();

    DAOProperty(IDbFactory db) {
        dbFactory = db;
    }

    /**
     * Property is exists by pid
     *
     *
     * @param pid
     * @return isExist or not
     * @throws CustomException
     */
    @Override
    public boolean isExistsById(String pid) throws CustomException {
        try {
            String queryString = "MATCH (p:Property ) WHERE p.deleted = false and  p.pid = '" + pid + "' RETURN p";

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
     * @return
     * @throws CustomException
     */
    @Override
    public boolean isExistsByPropertyId(String propertyId) throws CustomException {
        try {
            String queryString = "MATCH (p:Property ) WHERE p.deleted = false and  p.propertyId = '" + propertyId + "' RETURN p";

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
     * Property get
     *
     *
     * @param pid
     * @return property
     * @throws CustomException
     */
    @Override
    public DOProperty getProperty(String pid) throws CustomException {
        try {
            String queryString = "MATCH (p:Property ) WHERE p.deleted = false and  p.pid = '" + pid + "' RETURN p";

            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    DOProperty property = null;
                    Result result = (Result) tx.run(queryString);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        property = DAODataFillUtil.getProperty(vData);
                        break;
                    }
                    return property;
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
    public void setPropertyStatus(String pid, String status) throws CustomException {
        try {

            long currentTime = Instant.now().getEpochSecond();

            String queryString = "MATCH (p:Property {pid:'" + pid + "'}) SET p.status = '" + status + "', p.updatedAt = " + currentTime + " CREATE (ps:PropertyState{propertyId :'" + pid + "', currentStatus:p.status, changedState:'" + status + "', createdAt:" + currentTime + "}) RETURN p";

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

    /**
     * Property list
     *
     * @param userId
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return ApartmentUnit list
     * @throws CustomException
     */
    @Override
    public ArrayList<DOProperty> list(String userId, int skip, int limit, List<DOPropertyFilter> filterData,
            ArrayList<String> orderFields, boolean isDescending) throws CustomException {

        try {

            String label = "Property ";
            String queryString = "MATCH (p:" + label + ") MATCH (p)-[" + DAOCommonDataUtil.R_SELLER + "]->(s:Seller) WHERE p.deleted = false ";

            String whereClause = "";
            if (filterData != null && !filterData.isEmpty()) {
                for (DOPropertyFilter f : filterData) {
                    if (f.getOperator() == FilterOperator.CUSTOM && f.getValue() != null) {
                        if (f.getProperty() != null && f.getProperty().equals("own") && (boolean) f.getValue()) {
                            queryString = queryString + " AND (p.sellAgentId = '" + userId + "' OR p.rentAgentId = '" + userId + "') ";
                            break;
                        }
                    }
                }
                whereClause = FilterUtil.generateWhereClause("p", (ArrayList<DOPropertyFilter>) filterData);
            }
            if (!whereClause.isEmpty()) {
                queryString = queryString + " AND " + whereClause;
            }
            queryString = queryString + " RETURN p,s ";

            if (orderFields != null && !orderFields.isEmpty()) {
                String orderStr = String.join(",p.", orderFields);
                queryString = queryString + "ORDER BY p." + orderStr;
                if (isDescending) {
                    queryString += " DESC";
                }
            } else {
                queryString = queryString + "ORDER BY p.pid";
                if (isDescending) {
                    queryString += " DESC";
                }
            }
            queryString = queryString + " SKIP " + skip + " LIMIT " + limit;

            System.out.println("---------------------------------------queryString---------------------------------------------------------------");
            System.out.println(queryString);
            System.out.println("---------------------------------------end---------------------------------------------------------------");

            try (Session session = dbFactory.getSession()) {

                ArrayList<DOProperty> list = new ArrayList<>();
                final String sql = queryString;
                return session.executeRead(tx -> {
                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        org.neo4j.driver.Record record = result.next();
                        Value propertyValue = record.get("p");
                        Value sellerValue = record.get("s");
                        DOProperty property = DAODataFillUtil.getProperty(propertyValue);

                        if (!sellerValue.isNull()) {
                            property.setSellerName(sellerValue.get("fullName").asString());
                            property.setSellerType(sellerValue.get("type").asString());
                            property.setSellerMobile(sellerValue.get("primaryContactNumber").asString());
                            property.setSellerSalutation(sellerValue.get("salutation").asString());
                        }

                        list.add(property);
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
     * Property count
     *
     * @param userId
     * @param filterData
     * @return Property count
     * @throws CustomException
     */
    @Override
    public int count(String userId, List<DOPropertyFilter> filterData) throws CustomException {

        try {

            String whereClause = "";
            String label = "Property ";
            String queryString = "MATCH (p:" + label + ") WHERE p.deleted = false ";
            if (filterData != null && !filterData.isEmpty()) {

                for (DOPropertyFilter f : filterData) {
                    if (f.getOperator() == FilterOperator.CUSTOM && f.getValue() != null) {
                        if (f.getProperty() != null && f.getProperty().equals("own") && (boolean) f.getValue()) {
                            queryString = queryString + " AND (p.sellAgentId = '" + userId + "' OR p.rentAgentId = '" + userId + "') ";
                            break;
                        }
                    }
                }

                whereClause = FilterUtil.generateWhereClause("p", (ArrayList<DOPropertyFilter>) filterData);
            }

            if (!whereClause.isEmpty()) {
                queryString = queryString + " AND " + whereClause;
            }

            queryString = queryString + " RETURN count(p) as count ";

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
    public String createPredefinedDocument(DOPredefinedDocument predefinedDocument) throws CustomException {
        try {

            String id = UUID.randomUUID().toString();
            long currentTime = Instant.now().getEpochSecond();
            String qString = "CREATE (pd:PredefinedDocument  {"
                    + "predefinedDocumentId:'" + id + "', "
                    + "propertyClass:'" + predefinedDocument.getPropertyClass() + "', "
                    + "transactionType:'" + predefinedDocument.getTransactionType() + "', "
                    + "documentName:'" + predefinedDocument.getDocumentName() + "', "
                    + "documentType:'" + predefinedDocument.getDocumentType() + "', "
                    + "documentDescription:'" + predefinedDocument.getDocumentDescription() + "', "
                    + "createdAt:" + currentTime
                    + "})";

            final String queryString = qString;
            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(queryString);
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

    @Override
    public DOPredefinedDocument getPredefinedDocument(String predefinedDocumentId) throws CustomException {
        try {
            String queryString = "MATCH (pd:PredefinedDocument) WHERE pd.predefinedDocumentId ='" + predefinedDocumentId + "' RETURN pd ";

            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    DOPredefinedDocument predefinedDocument = null;
                    Result result = (Result) tx.run(queryString);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        predefinedDocument = DAODataFillUtil.getPredefinedDocument(vData);
                        break;
                    }
                    return predefinedDocument;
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
    public ArrayList<DOPredefinedDocument> predefinedDocumentListByClassAndType(String propertyClass, String transactionType) throws CustomException {
        try {

            String queryString = "MATCH (pd:PredefinedDocument) WHERE pd.propertyClass ='" + propertyClass + "' AND pd.transactionType ='" + transactionType + "' RETURN pd";

            try (Session session = dbFactory.getSession()) {

                ArrayList<DOPredefinedDocument> list = new ArrayList<>();
                final String sql = queryString;
                return session.executeRead(tx -> {
                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        list.add(DAODataFillUtil.getPredefinedDocument(vData));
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
    public ArrayList<DOActivity> activityList(String pid, String promotionId) throws CustomException {
        try {

            String queryString = "MATCH (a:Activity) WHERE a.deleted = false and a.pid ='" + pid + "' and a.promotionId = '" + promotionId + "' RETURN a ORDER BY a.activityId";

            try (Session session = dbFactory.getSession()) {

                ArrayList<DOActivity> list = new ArrayList<>();
                final String sql = queryString;
                return session.executeRead(tx -> {
                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        list.add(DAODataFillUtil.getActivity(vData));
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
    public String createActivity(String pid, String promotionId, DOActivity activity) throws CustomException {
        try {

            String id = UUID.randomUUID().toString();
            long currentTime = Instant.now().getEpochSecond();
            String qString = "MATCH (p:Property {"
                    + "pid:'" + pid + "'"
                    + "})"
                    + " CREATE (p)-[:" + DAOCommonDataUtil.R_ACTIVITY + "]->"
                    + "(a:Activity  {"
                    + "activityId:'" + id + "', "
                    + "pid:'" + pid + "', "
                    + "promotionId:'" + promotionId + "', "
                    + "name:'" + activity.getName() + "', "
                    + "description:'" + activity.getDescription() + "', "
                    + "status:'" + DataUtil.STATUS_REGISTERED + "', "
                    + "createdAt:" + currentTime + ", "
                    + "updatedAt:0, "
                    + "deleted:false"
                    + "})";

            final String queryString = qString;
            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(queryString);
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

    @Override
    public void updateActivity(String pid, String promotionId, DOActivity activity) throws CustomException {
        try {

            long currentTime = Instant.now().getEpochSecond();

            String queryString = "MATCH (a:Activity {activityId:'" + activity.getActivityId() + "'}) SET a.name = '" + activity.getName() + "', a.description = '" + activity.getDescription() + "', a.updatedAt = " + currentTime + " RETURN a";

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
    public DOActivity getActivity(String pid, String promotionId, String activityId) throws CustomException {
        try {
            String queryString = "MATCH (a:Activity) WHERE a.deleted = false and a.pid ='" + pid + "' and  a.promotionId = '" + promotionId + "' and  a.activityId = '" + activityId + "' RETURN a";

            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    DOActivity activity = null;
                    Result result = (Result) tx.run(queryString);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        activity = DAODataFillUtil.getActivity(vData);
                        break;
                    }
                    return activity;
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
    public void deleteActivity(String pid, String promotionId, String activityId) throws CustomException {
        try {
            String queryString = "MATCH (a:Activity {activityId:'" + activityId + "'}) SET a.deleted = true";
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
    public boolean isExistsByActivityId(String pid, String promotionId, String activityId) throws CustomException {
        try {
            String queryString = "MATCH (a:Activity) WHERE a.deleted = false and a.pid ='" + pid + "' and  a.promotionId = '" + promotionId + "' and  a.activityId = '" + activityId + "' RETURN a.pid";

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

    @Override
    public DOAgent getClosestAgent(String propertyClass, String transactionType, String province, String district, String dsDivision, double price, String categoryStr) throws CustomException {
        try {
            /*
            String queryString = "WITH point({latitude: " + 0 + ", longitude: " + 0 + "}) AS targetLocation "
                    + "MATCH (a:Agent)-[:" + DAOCommonDataUtil.R_ALLOCATE_AREA + "]->(loc:AllocateArea) "
                    + "WHERE a.propertyClass = '" + propertyClass + "' and a.transactionType = '" + transactionType + "' "
                    + "  AND a.status IN ['" + DataUtil.STATUS_ACTIVE_F_L1 + "', '" + DataUtil.STATUS_ACTIVE_F_L2 + "', '" + DataUtil.STATUS_ACTIVE + "']"
                    + "  AND point.distance(point({latitude: loc.latitude, longitude: loc.longitude}), targetLocation) <= (loc.radius * 1000) "
                    + "RETURN a, loc, point.distance(point({latitude: loc.latitude, longitude: loc.longitude}), targetLocation) AS distance "
                    + "ORDER BY distance ASC LIMIT 1";*/

            String queryString = "MATCH (a:Agent) WITH a, apoc.convert.fromJsonList(a.allocateAreasSearch) AS allocateAreasSearch  WHERE "
                    + " a.propertyClass = '" + propertyClass + "' AND"
                    + " a.transactionType = '" + transactionType + "' AND"
                    + " a.status IN ['" + DataUtil.STATUS_ACTIVE_F_L1 + "', '" + DataUtil.STATUS_ACTIVE_F_L2 + "', '" + DataUtil.STATUS_ACTIVE + "'] AND"
                    + " a.priceRangeMax >=" + price + " AND"
                    + " a.priceRangeMin <=" + price + " AND"
                    + " ANY(ca IN " + categoryStr + " WHERE ca IN a.categories) AND"
                    + " (a.wholeCountry = true OR ANY(ar IN allocateAreasSearch WHERE ar.province = '" + province + "' AND (ar.district = '" + district + "' OR ar.district = '*') AND (ar.dsDivision = '" + dsDivision + "' OR ar.dsDivision = '*')))"
                    + " RETURN a LIMIT 1";

            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    DOAgent agent = new DOAgent();
                    Result result = (Result) tx.run(queryString);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        agent = DAODataFillUtil.getAgent(vData);
                        break;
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
    public void setStatus(String pid, String status) throws CustomException {
        try {
            long currentTime = Instant.now().getEpochSecond();

            String queryString = "MATCH (a:Property {pid:'" + pid + "'}) SET a.status = '" + status + "', a.updatedAt = " + currentTime + " RETURN a";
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
    public String getStatus(String pid) throws CustomException {
        try {
            String queryString = "MATCH (a:Property) WHERE a.pid = '" + pid + "' RETURN a";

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

    @Override
    public ArrayList<DOBuyer> buyerList(String pid) throws CustomException {
        try {

            String queryString = "MATCH (br:BuyerRequirement{deleted:false})-[r:" + DAOCommonDataUtil.R_SHARE + "]->(p:Property{pid:'" + pid + "'}) MATCH (b:Buyer {buyerId: br.buyerId}) RETURN DISTINCT b";

            try (Session session = dbFactory.getSession()) {

                ArrayList<DOBuyer> list = new ArrayList<>();
                final String sql = queryString;
                return session.executeRead(tx -> {
                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        list.add(DAODataFillUtil.getBuyer(vData));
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
    public String addWorkflow(String userId, DOWorkflow workflow) throws CustomException {
        try {

            String id = UUID.randomUUID().toString();

            long currentTime = Instant.now().getEpochSecond();

            Map<String, Object> params = new HashMap<>();

            params.put("id", id);
            params.put("pid", workflow.getPid());
            params.put("buyerId", workflow.getBuyerId());
            params.put("sellerId", workflow.getSellerId());
            params.put("name", workflow.getName());
            params.put("data", gson.toJson(workflow.getData()));
            params.put("createdAt", currentTime);
            params.put("createdBy", userId);
            params.put("updatedAt", 0);
            params.put("updatedBy", "");

            String queryString = "CREATE (w:Workflow{"
                    + "id:$id,"
                    + "pid:$pid,"
                    + "buyerId:$buyerId,"
                    + "sellerId:$sellerId,"
                    + "name:$name,"
                    + "data:$data,"
                    + "createdAt:$createdAt,"
                    + "createdBy:$createdBy,"
                    + "updatedAt:$updatedAt,"
                    + "updatedBy:$updatedBy"
                    + "} )";

            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(queryString, params);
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

    @Override
    public void updateWorkflow(String userId, DOWorkflow workflow) throws CustomException {
        try {

            long currentTime = Instant.now().getEpochSecond();
            Map<String, Object> params = new HashMap<>();
            params.put("id", workflow.getId());
            params.put("data", gson.toJson(workflow.getData()));
            params.put("updatedAt", currentTime);
            params.put("updatedBy", userId);

            String qString = "MATCH (wf:Workflow {id:$id}) SET "
                    + "wf.data = $data, "
                    + "wf.updatedAt = $updatedAt, "
                    + "wf.updatedBy = $updatedBy";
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

    @Override
    public boolean isExistsWorkflow(String id) throws CustomException {
        try {
            String queryString = "MATCH (wf:Workflow) WHERE wf.id ='" + id + "' RETURN wf.id";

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

    @Override
    public boolean isExistsWorkflow(String id, String pid, String buyerId) throws CustomException {
        try {
            String queryString = "MATCH (wf:Workflow) WHERE wf.id ='" + id + "' and wf.pid = '" + pid + "' and wf.buyerId = '" + buyerId + "' RETURN wf.id";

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

    @Override
    public DOWorkflow getWorkflow(String id) throws CustomException {
        try {

            Map<String, Object> params = new HashMap<>();
            params.put("id", id);
            String queryString = "MATCH (wf:Workflow) WHERE wf.id = $id  RETURN wf";
            try (Session session = dbFactory.getSession()) {
                final String sql = queryString;
                return session.executeRead(tx -> {
                    DOWorkflow workflow = null;
                    Result result = (Result) tx.run(sql, params);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        workflow = DAODataFillUtil.getWorkflow(vData);
                        break;
                    }
                    return workflow;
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
    public void deleteWorkflow(String id) throws CustomException {
        try {

            Map<String, Object> params = new HashMap<>();
            params.put("id", id);
            String queryString = "MATCH (wf:Workflow) WHERE wf.id = $id  DELETE wf";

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

    @Override
    public ArrayList<DOWorkflow> getWorkflowList(String pid, String buyerId, String name) throws CustomException {
        try {

            Map<String, Object> params = new HashMap<>();
            params.put("pid", pid);
            params.put("buyerId", buyerId);
            params.put("name", name);
            String queryString = "MATCH (wf:Workflow) WHERE wf.pid = $pid and wf.buyerId = $buyerId";
            if (!name.isEmpty()) {
                queryString = queryString + " and wf.name = $name";
            }
            queryString = queryString + " RETURN wf ORDER BY wf.createdAt";

            try (Session session = dbFactory.getSession()) {
                final String sql = queryString;
                return session.executeRead(tx -> {
                    ArrayList<DOWorkflow> list = new ArrayList<>();
                    Result result = (Result) tx.run(sql, params);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        DOWorkflow workflow = DAODataFillUtil.getWorkflow(vData);
                        list.add(workflow);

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

    public String createTask(DOTask task) throws CustomException {
        try {
            long currentTime = Instant.now().getEpochSecond();
            String id = UUID.randomUUID().toString();

            Map<String, Object> params = new HashMap<>();
            params.put("taskId", id);
            params.put("pid", task.getPid());
            params.put("tid", task.getTid());
            params.put("taskName", task.getTaskName());
            params.put("taskAssignee", task.getTaskAssignee());
            params.put("taskAssignor", task.getTaskAssignor());
            params.put("taskAssignDate", task.getTaskAssignDate());
            params.put("taskEndDate", task.getTaskEndDate());
            params.put("taskAction", task.getTaskAction());
            params.put("taskComment", task.getTaskComment());
            params.put("taskAssigneeComment", task.getTaskAssigneeComment());
            params.put("createEvent", task.isCreateEvent());
            params.put("calendar", task.getCalendar());
            params.put("eventStartAt", task.getEventStartAt());
            params.put("isAllDay", task.isIsAllDay());
            params.put("location", task.getLocation());
            params.put("locationLatitude", task.getLocationLatitude());
            params.put("locationLongitude", task.getLocationLongitude());
            params.put("eventNote", task.getEventNote());
            params.put("createdAt", currentTime);
            params.put("updatedAt", currentTime);
            params.put("deleted", false);
            params.put("parentTaskId", task.getParentTaskId());

            // Create task node
            String qString = "CREATE (t:Task {"
                    + "taskId:$taskId, "
                    + "tid:$tid, "
                    + "pid:$pid, "
                    + "taskName:$taskName, "
                    + "taskAssignee:$taskAssignee, "
                    + "taskAssignor:$taskAssignor, "
                    + "taskAssignDate:$taskAssignDate, "
                    + "taskEndDate:$taskEndDate, "
                    + "taskAction:$taskAction, "
                    + "taskComment:$taskComment, "
                    + "taskAssigneeComment:$taskAssigneeComment, "
                    + "createEvent:$createEvent, "
                    + "calendar:$calendar, "
                    + "eventStartAt:$eventStartAt, "
                    + "parentTaskId:$parentTaskId, "
                    + "isAllDay:$isAllDay, "
                    + "location:$location, "
                    + "locationLatitude:$locationLatitude, "
                    + "locationLongitude:$locationLongitude, "
                    + "eventNote:$eventNote, "
                    + "deleted:$deleted, "
                    + "createdAt:$createdAt, "
                    + "updatedAt:$updatedAt "
                    + "})";

            // Labels
            if (task.getLabelList() != null && !task.getLabelList().isEmpty()) {
                for (DOTaskLabel label : task.getLabelList()) {
                    String labelValue = label.getLabel();
                    String colorValue = label.getColor();


                    String cleanedLabel = labelValue.trim();
                    String cleanedColor = colorValue.trim();

                    qString += " CREATE (t)-[:HAS_LABEL]->(:Label {label:'" + cleanedLabel.replace("'", "\\'")
                            + "', color:'" + cleanedColor + "'})";
                }
            
        }

        final String createTaskQuery = qString;

        try (Session session = dbFactory.getSession()) {
            session.executeWrite(tx -> {
                tx.run(createTaskQuery, params);
                String linkToPropertyQuery = " MATCH (p:Property {pid: $pid})  MATCH (t:Task {taskId: $taskId})  CREATE (p)-[:HAS_TASK]->(t) ;";
                tx.run(linkToPropertyQuery, params);

                // If it is a subtask, link it to parent
                if (task.getParentTaskId() != null && !task.getParentTaskId().isEmpty()) {
                    String relationQuery = "MATCH (p:Task {taskId:$parentTaskId}), (t:Task {taskId:$taskId}) "
                            + "CREATE (p)-[:HAS_SUBTASK]->(t)";
                    tx.run(relationQuery, params);
                }

                return null;
            });
        }

        return id;
    }
    catch (CustomException ex

    
        ) {
            throw ex;
    }
    catch (Exception ex

    
        ) {
            logger.error(ex.getMessage(), ex);
        throw new DatabaseException(ex.getMessage());
    }
}

@Override
        public DOTask getTask(String id) throws CustomException {
        try {

            Map<String, Object> params = new HashMap<>();
            params.put("id", id);
            String queryString = "MATCH (t:Task) WHERE t.taskId = $id  RETURN t";
            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    DOTask task = null;

                    Result result = tx.run(queryString, params);
                    if (result.hasNext()) {
                        Value vTask = result.next().fields().get(0).value();
                        task = DAODataFillUtil.getTask(vTask);
                    }
                    if (task != null) {

                        String propertyQueryString = "MATCH (p:Property)-[:HAS_TASK]-(t:Task {taskId:'" + task.getTaskId() + "'}) RETURN p ";
                        Result propertQueryResult = (Result) tx.run(propertyQueryString);
                        while (propertQueryResult.hasNext()) {
                            Value vData = propertQueryResult.next().fields().get(0).value();
//                            task.setPid(vData.get("pid").isNull() ? null : vData.get("pid").asString());
                            task.setPropertyClass(vData.get("propertyClass").isNull() ? null : vData.get("propertyClass").asString());

                        }
                        String labelQueryString = "MATCH (t:Task {taskId:'" + task.getTaskId() + "'}) -[:HAS_LABEL]-(l:Label) RETURN l ";
                        Result labelQueryResult = (Result) tx.run(labelQueryString);
                        while (labelQueryResult.hasNext()) {
                            Value vData = labelQueryResult.next().fields().get(0).value();
                            task.getLabelList().add(DAODataFillUtil.getLabel(vData));
                        }
                        String subTaskQuery = "MATCH (t:Task {taskId:'" + task.getTaskId() + "'})-[:HAS_SUBTASK]->(s:Task) RETURN s";
                        Result subTaskQueryResult = tx.run(subTaskQuery);
                        while (subTaskQueryResult.hasNext()) {
                            Value vSub = subTaskQueryResult.next().fields().get(0).value();
                            DOTask subTask = DAODataFillUtil.getTask(vSub);

                            String subLabelQuery = "MATCH (s:Task {taskId:'" + subTask.getTaskId() + "'})-[:HAS_LABEL]->(l:Label) RETURN l";
                            Result subLabelResult = tx.run(subLabelQuery);
                            while (subLabelResult.hasNext()) {
                                Value vLabel = subLabelResult.next().fields().get(0).value();
                                subTask.getLabelList().add(DAODataFillUtil.getLabel(vLabel));
                            }

                            task.getSubTasks().add(subTask);
                        }

                    }

                    return task;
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
        public boolean isTaskExistsById(String id) throws CustomException {
        try {
            String queryString = "MATCH (t:Task ) WHERE t.taskId = '" + id + "' AND coalesce(t.deleted, false)= false RETURN t";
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

    @Override
        public String updateTask(DOTask task) throws CustomException {
        try {
            long currentTime = Instant.now().getEpochSecond();

            Map<String, Object> params = new HashMap<>();
            params.put("taskId", task.getTaskId());
            params.put("pid", task.getPid());
            params.put("taskName", task.getTaskName());
            params.put("taskAssignee", task.getTaskAssignee());
            params.put("taskAssignor", task.getTaskAssignor());
            params.put("taskAssignDate", task.getTaskAssignDate());
            params.put("taskEndDate", task.getTaskEndDate());
            params.put("taskAction", task.getTaskAction());
            params.put("taskComment", task.getTaskComment());
            params.put("taskAssigneeComment", task.getTaskAssigneeComment());
            params.put("createEvent", task.isCreateEvent());
            params.put("calendar", task.getCalendar());
            params.put("eventStartAt", task.getEventStartAt());
            params.put("updatedAt", currentTime);
            params.put("parentTaskId", task.getParentTaskId());
            params.put("isAllDay", task.isIsAllDay());
            params.put("location", task.getLocation());
            params.put("locationLatitude", task.getLocationLatitude());
            params.put("locationLongitude", task.getLocationLongitude());
            params.put("eventNote", task.getEventNote());

            String deleteQString = "MATCH (t:Task {taskId:$taskId}) OPTIONAL MATCH (t) -[r:HAS_LABEL]->(l:Label) DELETE r ";

            String qString = "MATCH (t:Task {taskId:$taskId})"
                    + "SET t.taskName=$taskName , "//                  "
                    + "t.taskName=$taskName, "
                    + "t.taskAssignee=$taskAssignee, "
                    + "t.taskAssignor=$taskAssignor, "
                    + "t.taskAssignDate=$taskAssignDate, "
                    + "t.taskEndDate=$taskEndDate, "
                    + "t.taskAction=$taskAction, "
                    + "t.taskComment=$taskComment, "
                    + "t.taskAssigneeComment=$taskAssigneeComment, "
                    + "t.createEvent=$createEvent, "
                    + "t.calendar=$calendar, "
                    + "t.parentTaskId=$parentTaskId, "
                    + "t.eventStartAt=$eventStartAt, "
                    + "t.isAllDay=$isAllDay, "
                    + "t.location=$location, "
                    + "t.locationLatitude=$locationLatitude, "
                    + "t.locationLongitude=$locationLongitude, "
                    + "t.eventNote=$eventNote, "
                    + "t.updatedAt=$updatedAt ";

            if (task.getLabelList() != null && !task.getLabelList().isEmpty()) {
                // Original, raw input

                for (DOTaskLabel label : task.getLabelList()) {
                    String labelValue = label.getLabel();
                    String colorValue = label.getColor();


                    String cleanedLabel = labelValue.trim();
                    String cleanedColor = colorValue.trim();

                    qString += " CREATE (t)-[:HAS_LABEL]->(:Label {label:'" + cleanedLabel.replace("'", "\\'")
                            + "', color:'" + cleanedColor + "'})";
                }
            }

            final String queryString = qString;
            logger.debug("--------------------------count query----------------------------------");
            logger.debug(queryString);
            logger.debug("---------------------------------------------------------------------------");

            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(deleteQString, params);
                    return null;
                });

                session.executeWrite(tx -> {
                    tx.run(queryString, params);
                    return null;
                });
            }

            return task.getTaskId();
        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new DatabaseException(ex.getMessage());
        }
    }

    @Override
        public ArrayList<DOTask> getTaskList(int skip, int limit, List<DOPropertyFilter> filterData,
            ArrayList<String> orderFields, boolean isDescending) throws CustomException {
        try {
//            String label = "Task";
//            String queryString = "MATCH (t:" + label + ")";
            String queryString = "MATCH (t:Task) "
                    + "OPTIONAL MATCH (t)-[:HAS_LABEL]->(l:Label) "
                    + "OPTIONAL MATCH (p:Property)-[:HAS_TASK]->(t) "
                    + "WITH t, l, p WHERE";

            String whereClause = "";
            if (filterData != null && !filterData.isEmpty()) {
                whereClause = AdvancedFilterUtil.generateWhereClause((ArrayList<DOPropertyFilter>) filterData);
            }
            if (!whereClause.isEmpty()) {
                queryString = queryString + " " + whereClause + " AND";
            }

            queryString = queryString + " coalesce(t.deleted, false)= false RETURN DISTINCT t  ";

            if (orderFields != null && !orderFields.isEmpty()) {
                String orderStr = String.join(",", orderFields);
                queryString = queryString + "ORDER BY " + orderStr;
                if (isDescending) {
                    queryString += " DESC";
                }
            } else {
                queryString = queryString + "ORDER BY t.createdAt";
                if (isDescending) {
                    queryString += " DESC";
                }
            }

            queryString = queryString + " SKIP " + skip + " LIMIT " + limit;

            logger.debug("--------------------------query-----------------------------------------");
            logger.debug(queryString);
            logger.debug("---------------------------------------------------------------------------");

            try (Session session = dbFactory.getSession()) {
                final String sql = queryString;
                return session.executeRead(tx -> {
                    ArrayList<DOTask> taskList = new ArrayList<>();

                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        Value vTask = result.next().fields().get(0).value();
                        DOTask task = DAODataFillUtil.getTask(vTask);

                        if (task != null) {

                            String propertyQueryString = "MATCH (p:Property)-[:HAS_TASK]-(t:Task {taskId:'" + task.getTaskId() + "'}) RETURN p ";
                            Result propertQueryResult = (Result) tx.run(propertyQueryString);
                            while (propertQueryResult.hasNext()) {
                                Value vData = propertQueryResult.next().fields().get(0).value();
//                                task.setPid(vData.get("pid").isNull() ? null : vData.get("pid").asString());
                                task.setPropertyClass(vData.get("propertyClass").isNull() ? null : vData.get("propertyClass").asString());

                            }
                            String labelQueryString = "MATCH (t:Task {taskId:$taskId})-[:HAS_LABEL]-(l:Label) RETURN l";
                            Map<String, Object> params = new HashMap<>();
                            params.put("taskId", task.getTaskId());

                            Result labelResult = tx.run(labelQueryString, params);
                            while (labelResult.hasNext()) {
                                Value vData = labelResult.next().fields().get(0).value();
                                task.getLabelList().add(DAODataFillUtil.getLabel(vData));
                            }

                            String subTaskQuery = "MATCH (t:Task {taskId:'" + task.getTaskId() + "'})-[:HAS_SUBTASK]->(s:Task) RETURN s";
                            Result subTaskResult = tx.run(subTaskQuery);
                            while (subTaskResult.hasNext()) {
                                Value vSub = subTaskResult.next().fields().get(0).value();
                                DOTask subTask = DAODataFillUtil.getTask(vSub);

                                String subLabelQuery = "MATCH (s:Task {taskId:'" + subTask.getTaskId() + "'})-[:HAS_LABEL]->(l:Label) RETURN l";
                                Result subLabelResult = tx.run(subLabelQuery);
                                while (subLabelResult.hasNext()) {
                                    Value vLabel = subLabelResult.next().fields().get(0).value();
                                    subTask.getLabelList().add(DAODataFillUtil.getLabel(vLabel));
                                }

                                task.getSubTasks().add(subTask);
                            }

                            taskList.add(task);
                        }
                    }
                    return taskList;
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
        public int getTaskCount(List<DOPropertyFilter> filterData) throws CustomException {
        try {
//            String label = "Task";
//            String queryString = "MATCH (t:" + label + ")";

            String queryString = "MATCH (t:Task) "
                    + "OPTIONAL MATCH (t)-[:HAS_LABEL]->(l:Label) "
                    + "OPTIONAL MATCH (p:Property)-[:HAS_TASK]->(t) "
                    + "WITH t, l, p WHERE";

            String whereClause = "";
            if (filterData != null && !filterData.isEmpty()) {
                whereClause = AdvancedFilterUtil.generateWhereClause((ArrayList<DOPropertyFilter>) filterData);
            }
            if (!whereClause.isEmpty()) {
                queryString = queryString + " " + whereClause + " AND";
            }

            queryString = queryString + " coalesce(t.deleted, false)= false RETURN count(DISTINCT t) as count ";
            logger.debug("--------------------------query-----------------------------------------");
            logger.debug(queryString);
            logger.debug("---------------------------------------------------------------------------");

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
                    System.out.println("count," + count);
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

//    @Override
//    public boolean deleteTask(String taskId) throws CustomException {
//        boolean isDeleted = false;
//
//        try {
//            String queryString = "MATCH (t:Task {taskId: $taskId})-[:HAS_LABEL]->(l:Label) DETACH DELETE t, l";
//            Map<String, Object> params = new HashMap<>();
//            params.put("taskId", taskId);
//
//            try (Session session = dbFactory.getSession()) {
//                session.executeWrite(tx -> {
//                    tx.run(queryString, params);
//                    return null;
//                });
//            }
//            isDeleted = true;
//        } catch (CustomException ex) {
//            throw ex;
//        } catch (Exception ex) {
//            logger.error(ex.getMessage());
//            throw new DatabaseException(ex.getMessage());
//        }
//        return isDeleted;
//    }
    @Override
        public boolean deleteTask(String taskId) throws CustomException {
        boolean isDeleted = false;

        try {
            String queryString = "MATCH (t:Task {taskId:$taskId}) OPTIONAL MATCH (t)-[:HAS_SUBTASK*]->(sub) SET t.deleted = true, sub.deleted = true RETURN t";
            Map<String, Object> params = new HashMap<>();
            params.put("taskId", taskId);

            try (Session session = dbFactory.getSession()) {
                isDeleted = session.executeWrite(tx -> {
                    Result result = tx.run(queryString, params);
                    return result.hasNext();
                });
            }

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
        return isDeleted;
    }

    @Override
        public String addStaffTaskLabel(DOStaffTaskLabel staffTaskLabel) throws CustomException {
        try {
            long currentTime = Instant.now().getEpochSecond();
            Map<String, Object> params = new HashMap<>();

            params.put("staffId", staffTaskLabel.getStaffId());
            params.put("labels", gson.toJson(staffTaskLabel.getLabels()));
            params.put("createdAt", currentTime);
            params.put("updatedAt", currentTime);

            String queryString = "CREATE (s:StaffTaskLabel {staffId: $staffId, labels: $labels, createdAt: $createdAt, updatedAt: $updatedAt }) RETURN s";

            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(queryString, params);
                    return null;
                });

            }

            return staffTaskLabel.getStaffId();

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new DatabaseException(ex.getMessage());
        }
    }

    @Override
        public String updateStaffTaskLabel(DOStaffTaskLabel staffTaskLabel) throws CustomException {
        try {
            Map<String, Object> params = new HashMap<>();
            long currentTime = Instant.now().getEpochSecond();
            params.put("staffId", staffTaskLabel.getStaffId());
            params.put("labels", gson.toJson(staffTaskLabel.getLabels()));
            params.put("updatedAt", currentTime);

            String qString = "MATCH (s:StaffTaskLabel {staffId: $staffId}) SET s.labels = $labels, s.updatedAt=$updatedAt  RETURN s";

            final String queryString = qString;
            logger.debug("--------------------------count query----------------------------------");
            logger.debug(queryString);
            logger.debug("---------------------------------------------------------------------------");

            try (Session session = dbFactory.getSession()) {

                session.executeWrite(tx -> {
                    tx.run(queryString, params);
                    return null;
                });
            }
            return staffTaskLabel.getStaffId();

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new DatabaseException(ex.getMessage());
        }
    }

    @Override
        public DOStaffTaskLabel getStaffTaskLabel(String id) throws CustomException {
        try {

            Map<String, Object> params = new HashMap<>();
            params.put("staffId", id);
            String queryString = "MATCH (s:StaffTaskLabel {staffId: $staffId}) RETURN s";
            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    DOStaffTaskLabel staffTaskLabel = null;

                    Result result = tx.run(queryString, params);
                    if (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        staffTaskLabel = DAODataFillUtil.getstaffTaskLabel(vData);

                    }

                    return staffTaskLabel;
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
        public ArrayList<DOStaffTaskLabel> getStaffTaskLabelList(int skip, int limit) throws CustomException {
        try {

            String queryString = "MATCH (s:StaffTaskLabel) RETURN  s";

            queryString = queryString + " ORDER BY s.createdAt " + " SKIP " + skip + " LIMIT " + limit;

            logger.debug("--------------------------query-----------------------------------------");
            logger.debug(queryString);
            logger.debug("---------------------------------------------------------------------------");

            try (Session session = dbFactory.getSession()) {
                final String sql = queryString;
                return session.executeRead(tx -> {
                    ArrayList<DOStaffTaskLabel> staffTaskLabelList = new ArrayList<>();

                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        DOStaffTaskLabel staffTaskLabel = DAODataFillUtil.getstaffTaskLabel(vData);

                        staffTaskLabelList.add(staffTaskLabel);

                    }
                    return staffTaskLabelList;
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
        public int getStaffTaskLabelCount() throws CustomException {
        try {

            String queryString = "MATCH (s:StaffTaskLabel) RETURN count(DISTINCT s) as count";

            logger.debug("--------------------------query-----------------------------------------");
            logger.debug(queryString);
            logger.debug("---------------------------------------------------------------------------");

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
                    System.out.println("count," + count);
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
        public void deleteStaffTaskLabel(String id) throws CustomException {
        try {
            Map<String, Object> params = new HashMap<>();

            params.put("staffId", id);

            String qString = "MATCH (s:StaffTaskLabel {staffId: $staffId}) DETACH DELETE s";

            final String queryString = qString;
            logger.debug("--------------------------count query----------------------------------");
            logger.debug(queryString);
            logger.debug("---------------------------------------------------------------------------");

            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(queryString, params);
                    return null;
                });

            }

        } catch (CustomException ex) {
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new DatabaseException(ex.getMessage());
        }
    }

    @Override
        public boolean isStaffTaskLabelStaffId(String id) throws CustomException {
        try {
            String queryString = "MATCH (s:StaffTaskLabel ) WHERE s.staffId = '" + id + "' RETURN  s";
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

}
