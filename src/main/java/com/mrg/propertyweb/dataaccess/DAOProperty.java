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
import com.mrg.propertyweb.dataobject.DOActivity;
import com.mrg.propertyweb.dataobject.DOAgent;
import com.mrg.propertyweb.dataobject.DOBuyer;
import com.mrg.propertyweb.dataobject.DOPredefinedDocument;
import com.mrg.propertyweb.dataobject.DOPromotion;
import com.mrg.propertyweb.dataobject.DOProperty;
import com.mrg.propertyweb.dbmanager.IDbFactory;
import com.mrg.propertyweb.filters.FilterUtil;
import com.mrg.propertyweb.util.DataUtil;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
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
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return ApartmentUnit list
     * @throws CustomException
     */
    @Override
    public ArrayList<DOProperty> list(int skip, int limit, List<DOPropertyFilter> filterData,
            ArrayList<String> orderFields, boolean isDescending) throws CustomException {

        try {

            String label = "Property ";
            String queryString = "MATCH (p:" + label + ") WHERE p.deleted = false ";

            String whereClause = "";
            if (filterData != null && !filterData.isEmpty()) {
                whereClause = FilterUtil.generateWhereClause("p", (ArrayList<DOPropertyFilter>) filterData);
            }
            if (!whereClause.isEmpty()) {
                queryString = queryString + " AND " + whereClause;
            }
            queryString = queryString + " RETURN p ";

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

            try (Session session = dbFactory.getSession()) {

                ArrayList<DOProperty> list = new ArrayList<>();
                final String sql = queryString;
                return session.executeRead(tx -> {
                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        list.add(DAODataFillUtil.getProperty(vData));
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
     * @param filterData
     * @return Property count
     * @throws CustomException
     */
    @Override
    public int count(List<DOPropertyFilter> filterData) throws CustomException {

        try {

            String whereClause = "";
            String label = "Property ";
            String queryString = "MATCH (p:" + label + ") WHERE p.deleted = false ";
            if (filterData != null && !filterData.isEmpty()) {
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
    public String createPromotion(String pid, DOPromotion promotion) throws CustomException {
        try {

            String id = UUID.randomUUID().toString();
            long currentTime = Instant.now().getEpochSecond();
            String qString = "MATCH (p:Property {"
                    + "pid:'" + pid + "'"
                    + "})"
                    + " CREATE (p)-[:" + DAOCommonDataUtil.R_PROMOTION + "]->"
                    + "(pr:Promotion  {"
                    + "promotionId:'" + id + "', "
                    + "pid:'" + pid + "', "
                    + "name:'" + promotion.getName() + "', "
                    + "description:'" + promotion.getDescription() + "', "
                    + "status:'" + DataUtil.STATUS_NEW + "', "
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
    public void updatePromotion(String pid, DOPromotion promotion) throws CustomException {
        try {

            long currentTime = Instant.now().getEpochSecond();

            String queryString = "MATCH (p:Promotion {promotionId:'" + promotion.getPromotionId() + "'}) SET p.name = '" + promotion.getName() + "', p.description = '" + promotion.getDescription() + "', p.updatedAt = " + currentTime + " RETURN p";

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
    public DOPromotion getPromotion(String pid, String promotionId) throws CustomException {
        try {
            String queryString = "MATCH (p:Promotion) WHERE p.deleted = false and p.pid ='" + pid + "' and  p.promotionId = '" + promotionId + "' RETURN p";

            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    DOPromotion promotion = null;
                    Result result = (Result) tx.run(queryString);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        promotion = DAODataFillUtil.getPromotion(vData);
                        break;
                    }
                    return promotion;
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
    public void deletePromotion(String pid, String promotionId) throws CustomException {
        try {
            String queryString = "MATCH (p:Promotion {promotionId:'" + promotionId + "'}) SET p.deleted = true";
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
    public boolean isExistsByPromotionId(String pid, String promotionId) throws CustomException {
        try {
            String queryString = "MATCH (p:Promotion) WHERE p.deleted = false and p.pid ='" + pid + "' and  p.promotionId = '" + promotionId + "' RETURN p.pid";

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
    public ArrayList<DOPromotion> promotionList(String pid) throws CustomException {
        try {

            String queryString = "MATCH (p:Promotion) WHERE p.deleted = false and p.pid ='" + pid + "' RETURN p ORDER BY p.pid";

            try (Session session = dbFactory.getSession()) {

                ArrayList<DOPromotion> list = new ArrayList<>();
                final String sql = queryString;
                return session.executeRead(tx -> {
                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        list.add(DAODataFillUtil.getPromotion(vData));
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
    public int promotionCount(String pid) throws CustomException {
        try {

            String queryString = "MATCH (p:Promotion) WHERE p.deleted = false and p.pid ='" + pid + "' RETURN count(p) as count";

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
    public DOAgent getClosestAgent(String propertyClass, String transactionType, double longitude, double latitude) throws CustomException {
        try {
            String queryString = "WITH point({latitude: " + latitude + ", longitude: " + longitude + "}) AS targetLocation "
                    + "MATCH (a:Agent)-[:" + DAOCommonDataUtil.R_ALLOCATE_AREA + "]->(loc:AllocateArea) "
                    + "WHERE a.propertyClass = '" + propertyClass + "' and a.transactionType = '" + transactionType + "' "
                    + "  AND a.status IN ['" + DataUtil.STATUS_ACTIVE_F_L1 + "', '" + DataUtil.STATUS_ACTIVE_F_L2 + "', '" + DataUtil.STATUS_ACTIVE + "']"
                    + "  AND point.distance(point({latitude: loc.latitude, longitude: loc.longitude}), targetLocation) <= (loc.radius * 1000) "
                    + "RETURN a, loc, point.distance(point({latitude: loc.latitude, longitude: loc.longitude}), targetLocation) AS distance "
                    + "ORDER BY distance ASC LIMIT 1";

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

            String queryString = "MATCH (br:BuyerRequirement)-[r:" + DAOCommonDataUtil.R_SHARE + "]->(p:Property{pid:'" + pid + "'}) MATCH (b:Buyer {buyerId: br.buyerId}) RETURN DISTINCT b";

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
}
