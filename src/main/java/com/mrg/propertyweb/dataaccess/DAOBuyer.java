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
import com.mrg.propertyweb.dataobject.DOBuyer;
import com.mrg.propertyweb.dataobject.DOBuyerListItem;
import com.mrg.propertyweb.dataobject.DOBuyerRequirement;
import com.mrg.propertyweb.dataobject.DODocument;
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
 * @author Suranga
 */
public class DAOBuyer implements IDAOBuyer {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    IDbFactory dbFactory;
    Gson gson = new Gson();

    DAOBuyer(IDbFactory db) {
        dbFactory = db;
    }

    /**
     * Buyer create
     *
     * @param buyer
     * @return id
     * @throws CustomException
     */
    @Override
    public String create(DOBuyer buyer) throws CustomException {

        try {

            String id = UUID.randomUUID().toString();

            long currentTime = Instant.now().getEpochSecond();

            Map<String, Object> params = new HashMap<>();
            params.put("buyerId", id);
            params.put("salutation", buyer.getSalutation());
            params.put("fullName", buyer.getFullName());
            params.put("mobileNumber", buyer.getMobileNumber());
            params.put("sameAsMobile", buyer.isSameAsMobile());
            params.put("whatsAppNumber", buyer.getWhatsAppNumber());
            params.put("otherContactNumbers", gson.toJson(buyer.getOtherContactNumbers()));
            params.put("emails", gson.toJson(buyer.getEmails()));
            params.put("address", buyer.getAddress());
            params.put("city", buyer.getCity());
            params.put("country", buyer.getCountry());
            params.put("idNumber", buyer.getIdNumber());
            params.put("isIdNumberAvailable", buyer.isIsIdNumberAvailable());
            params.put("idType", buyer.getIdType());
            params.put("overseasNumber", gson.toJson(buyer.getOverseasNumber()));
            params.put("status", DataUtil.STATUS_REGISTERED);
            params.put("createdAt", currentTime);

            String queryString = "CREATE (a:Buyer {"
                    + "buyerId:$buyerId,"
                    + "salutation:$salutation,"
                    + "fullName: $fullName,"
                    + "mobileNumber:$mobileNumber,"
                    + "sameAsMobile:$sameAsMobile,"
                    + "whatsAppNumber:$whatsAppNumber,"
                    + "emails:$emails,"
                    + "otherContactNumbers:$otherContactNumbers,"
                    + "overseasNumber:$overseasNumber,"
                    + "address:$address,"
                    + "city:$city,"
                    + "country:$country,"
                    + "idNumber:$idNumber,"
                    + "isIdNumberAvailable:$isIdNumberAvailable,"
                    + "idType:$idType,"
                    + "status:$status,"
                    + "createdAt : $createdAt,"
                    + "updatedAt : 0"
                    + "} ) RETURN a";

            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(queryString, params);
                    return null;
                });

                for (DODocument document : buyer.getDocuments()) {
                    String sqlDocument = "MATCH (a:Buyer {buyerId: '" + id + "'}),(d:Document {documentId: '" + document.getDocumentId() + "'}) CREATE (a)-[r:" + DAOCommonDataUtil.R_DOCUMENT + "]->(d)";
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
     * Buyer update
     *
     * @param buyer
     * @throws CustomException
     */
    @Override
    public void update(DOBuyer buyer) throws CustomException {
        try {

            long currentTime = Instant.now().getEpochSecond();

            Map<String, Object> params = new HashMap<>();
            params.put("buyerId", buyer.getBuyerId());
            params.put("salutation", buyer.getSalutation());
            params.put("fullName", buyer.getFullName());
            params.put("mobileNumber", buyer.getMobileNumber());
            params.put("sameAsMobile", buyer.isSameAsMobile());
            params.put("whatsAppNumber", buyer.getWhatsAppNumber());
            params.put("otherContactNumbers", gson.toJson(buyer.getOtherContactNumbers()));
            params.put("emails", gson.toJson(buyer.getEmails()));
            params.put("address", buyer.getAddress());
            params.put("city", buyer.getCity());
            params.put("country", buyer.getCountry());
            params.put("idNumber", buyer.getIdNumber());
            params.put("isIdNumberAvailable", buyer.isIsIdNumberAvailable());
            params.put("idType", buyer.getIdType());
            params.put("overseasNumber", gson.toJson(buyer.getOverseasNumber()));
            params.put("updatedAt", currentTime);

            String queryString = "MATCH (a:Buyer {buyerId:$buyerId}) SET "
                    + "a.salutation = $salutation,"
                    + "a.fullName = $fullName,"
                    + "a.mobileNumber = $mobileNumber,"
                    + "a.sameAsMobile = $sameAsMobile,"
                    + "a.whatsAppNumber = $whatsAppNumber,"
                    + "a.emails = $emails,"
                    + "a.otherContactNumbers = $otherContactNumbers,"
                    + "a.overseasNumber = $overseasNumber,"
                    + "a.address = $address,"
                    + "a.city = $city,"
                    + "a.country = $country,"
                    + "a.idNumber = $idNumber,"
                    + "a.isIdNumberAvailable = $isIdNumberAvailable,"
                    + "a.idType = $idType,"
                    + "a.updatedAt = $updatedAt"
                    + " RETURN a";

            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(queryString, params);
                    return null;
                });

                String deleteQueryDocument = "MATCH (a:Buyer {buyerId: '" + buyer.getBuyerId() + "'}) -[r:" + DAOCommonDataUtil.R_DOCUMENT + "]-(d:Document) DELETE r";
                session.executeWrite(tx -> {
                    tx.run(deleteQueryDocument);
                    return null;
                });

                for (DODocument document : buyer.getDocuments()) {
                    String sqlDocument = "MATCH (a:Buyer {buyerId: '" + buyer.getBuyerId() + "'}),(d:Document {documentId: '" + document.getDocumentId() + "'}) CREATE (a)-[r:" + DAOCommonDataUtil.R_DOCUMENT + "]->(d)";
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
     * Buyer details get
     *
     * @param buyerId
     * @return Buyer details
     * @throws CustomException
     */
    @Override
    public DOBuyer get(String buyerId) throws CustomException {
        try {
            String queryString = "MATCH (a:Buyer) WHERE a.buyerId = '" + buyerId + "' RETURN a";

            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    DOBuyer buyer = null;
                    Result result = (Result) tx.run(queryString);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        buyer = DAODataFillUtil.getBuyer(vData);
                        break;
                    }

                    if (buyer != null) {

                        String queryString2 = "MATCH (a:Buyer {buyerId: '" + buyerId + "'}) -[:" + DAOCommonDataUtil.R_DOCUMENT + "]-(d:Document) RETURN d";
                        Result result2 = (Result) tx.run(queryString2);
                        while (result2.hasNext()) {
                            Value vData2 = result2.next().fields().get(0).value();
                            buyer.getDocuments().add(DAODataFillUtil.getDocument(vData2));
                        }
                    }

                    return buyer;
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
    public void setStatus(String buyerId, String status) throws CustomException {
        try {
            long currentTime = Instant.now().getEpochSecond();

            String queryString = "MATCH (a:Buyer {buyerId:'" + buyerId + "'}) SET a.status = '" + status + "', a.updatedAt = " + currentTime + " RETURN a";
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
     * Buyer delete
     *
     * @param buyerId
     * @throws CustomException
     */
    @Override
    public void delete(String buyerId) throws CustomException {
        try {
            String queryString = "MATCH (a:Buyer {buyerId:'" + buyerId + "'}) SET a.status = '" + DataUtil.STATUS_DELETED + "' RETURN a";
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
     * Buyer is exists by buyerId
     *
     *
     * @param buyerId
     * @return isExist or not
     * @throws CustomException
     */
    @Override
    public boolean isExistsById(String buyerId) throws CustomException {
        try {
            String queryString = "MATCH (a:Buyer) WHERE a.buyerId = '" + buyerId + "' RETURN a";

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

    public boolean isExists(String buyerId) throws CustomException {

        try {

            String queryString = "MATCH (a:BuyerDeleted) WHERE a.buyerId = '" + buyerId + "' RETURN a";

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
     * Buyer is exists by mobile number
     *
     * @param mobileNumber
     * @return is exist or not
     * @throws CustomException
     */
    @Override
    public boolean isBuyerExistsByMobileNumber(String mobileNumber) throws CustomException {

        try {

            String queryString = "MATCH (a:Buyer {mobileNumber: '" + mobileNumber + "'} ) WHERE a:Buyer RETURN a";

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
     * Buyer is exists by email
     *
     * @param email
     * @return is exist or not
     * @throws CustomException
     */
    @Override
    public boolean isBuyerExistsByEmail(String email) throws CustomException {

        try {

            String queryString = "MATCH (a:Buyer {email: '" + email + "'} ) WHERE a:Buyer RETURN a";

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
     * Buyer list
     *
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return Buyer list
     * @throws CustomException
     */
    @Override
    public ArrayList<DOBuyerListItem> list(int skip, int limit, List<DOPropertyFilter> filterData,
            ArrayList<String> orderFields, boolean isDescending) throws CustomException {

        try {

            String label = "Buyer";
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
                queryString = queryString + "ORDER BY a.buyerId";
                if (isDescending) {
                    queryString += " DESC";
                }
            }
            queryString = queryString + " SKIP " + skip + " LIMIT " + limit;

            try (Session session = dbFactory.getSession()) {

                ArrayList<DOBuyerListItem> list = new ArrayList<>();
                final String sql = queryString;
                return session.executeRead(tx -> {
                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        list.add(DAODataFillUtil.getBuyerListItem(vData));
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
     * Buyer count
     *
     * @param filterData
     * @return Buyer count
     * @throws CustomException
     */
    @Override
    public int count(List<DOPropertyFilter> filterData) throws CustomException {

        try {

            String whereClause = "";
            String label = "Buyer";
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
    public String getStatus(String buyerId) throws CustomException {
        try {
            String queryString = "MATCH (b:Buyer) WHERE b.buyerId = '" + buyerId + "' RETURN b";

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
    public ArrayList<DOBuyerRequirement> buyerRequirementList(String buyerId, int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException {
        try {

            String queryString = "MATCH (a:BuyerRequirement) WHERE a.buyerId ='" + buyerId + "' and a.deleted = false ";

            String whereClause = "";
            if (filterData != null && !filterData.isEmpty()) {
                whereClause = FilterUtil.generateWhereClause("a", (ArrayList<DOPropertyFilter>) filterData);
            }
            if (!whereClause.isEmpty()) {
                queryString = queryString + " and " + whereClause;
            }
            queryString = queryString + " RETURN a ";

            if (orderFields != null && !orderFields.isEmpty()) {
                String orderStr = String.join(",a.", orderFields);
                queryString = queryString + "ORDER BY a." + orderStr;
                if (isDescending) {
                    queryString += " DESC";
                }
            } else {
                queryString = queryString + "ORDER BY a.buyerRequirementId";
                if (isDescending) {
                    queryString += " DESC";
                }
            }

            if (limit > 0) {
                queryString = queryString + " SKIP " + skip + " LIMIT " + limit;
            }

            try (Session session = dbFactory.getSession()) {

                ArrayList<DOBuyerRequirement> list = new ArrayList<>();
                final String sql = queryString;
                return session.executeRead(tx -> {

                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        list.add(DAODataFillUtil.getBuyerRequirement(vData));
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
    public int buyerRequirementCount(String buyerId, List<DOPropertyFilter> filterData) throws CustomException {
        try {

            String whereClause = "";

            String queryString = "MATCH (a:BuyerRequirement) WHERE a.buyerId ='" + buyerId + "' and a.deleted = false ";

            if (filterData != null && !filterData.isEmpty()) {
                whereClause = FilterUtil.generateWhereClause("a", (ArrayList<DOPropertyFilter>) filterData);
            }

            if (!whereClause.isEmpty()) {
                queryString = queryString + " and " + whereClause;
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
    public DOBuyerRequirement getBuyerRequirement(String buyerRequirementId) throws CustomException {
        try {
            String queryString = "MATCH (a:BuyerRequirement)  WHERE a.buyerRequirementId ='" + buyerRequirementId + "' and a.deleted = false RETURN a";
            try (Session session = dbFactory.getSession()) {

                final String sql = queryString;
                return session.executeRead(tx -> {
                    DOBuyerRequirement buyerRequirement = null;
                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        buyerRequirement = DAODataFillUtil.getBuyerRequirement(vData);
                        break;
                    }
                    return buyerRequirement;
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
    public boolean isShare(String buyerRequirementId, String pid) throws CustomException {
        try {

            String queryString = "MATCH (br:BuyerRequirement {buyerRequirementId: '" + buyerRequirementId + "'}) -[" + DAOCommonDataUtil.R_SHARE + "]-> (p:Property) WHERE p.deleted = false and p.pid = '" + pid + "' RETURN p";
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
    public void share(String buyerRequirementId, ArrayList<String> propertyIds) throws CustomException {

        try {

            try (Session session = dbFactory.getSession()) {
                for (String propertyId : propertyIds) {
                    String queryString = "MATCH (br:BuyerRequirement {buyerRequirementId: '" + buyerRequirementId + "'}),(p:Property {pid: '" + propertyId + "'}) CREATE (br)-[r:" + DAOCommonDataUtil.R_SHARE + " {state: '" + DataUtil.STATUS_NEW + "'}]->(p)";
                    session.executeWrite(tx -> {
                        tx.run(queryString);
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

    @Override
    public void shareInterest(String buyerRequirementId, String pid, boolean interest) throws CustomException {
        try {
            String shareInterestState = interest ? DataUtil.STATUS_INTERESTED : DataUtil.STATUS_NOT_INTERESTED;
            try (Session session = dbFactory.getSession()) {

                String queryString = "MATCH (br:BuyerRequirement {buyerRequirementId: '" + buyerRequirementId + "'}) -[r:" + DAOCommonDataUtil.R_SHARE + "]-> (p:Property) WHERE p.deleted = false and p.pid = '" + pid + "' SET r.state = '" + shareInterestState + "'";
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

}
