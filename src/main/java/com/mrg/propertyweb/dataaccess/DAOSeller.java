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
import com.mrg.propertyweb.dataobject.DODocument;
import com.mrg.propertyweb.dataobject.DOSeller;
import com.mrg.propertyweb.dataobject.DOSellerListItem;
import com.mrg.propertyweb.dbmanager.IDbFactory;
import com.mrg.propertyweb.filters.FilterOperator;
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
public class DAOSeller implements IDAOSeller {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    Gson gson = new Gson();
    IDbFactory dbFactory;

    DAOSeller(IDbFactory db) {
        dbFactory = db;
    }

    /**
     * Seller create
     *
     * @param userId
     * @param seller
     * @return id
     * @throws CustomException
     */
    @Override
    public String create(String userId, DOSeller seller) throws CustomException {

        try {

            String id = seller.getSellerId();
            if (id.isEmpty()) {
                id = UUID.randomUUID().toString();
            }
            //String id = UUID.randomUUID().toString();

            long currentTime = Instant.now().getEpochSecond();

            Map<String, Object> params = new HashMap<>();
            params.put("sellerId", id);
            params.put("type", seller.getType());
            params.put("salutation", seller.getSalutation());
            params.put("authorizedPerson", seller.getAuthorizedPerson());
            params.put("fullName", seller.getFullName());
            params.put("primaryContactNumber", seller.getPrimaryContactNumber());
            params.put("sameAsMobile", seller.isSameAsMobile());
            params.put("whatsAppNumber", seller.getWhatsAppNumber());
            params.put("otherContactNumbers", gson.toJson(seller.getOtherContactNumbers()));
            params.put("emails", gson.toJson(seller.getEmails()));
            params.put("address", seller.getAddress());
            params.put("city", seller.getCity());
            params.put("country", seller.getCountry());
            params.put("idNumber", seller.getIdNumber());
            params.put("idType", seller.getIdType());
            params.put("overseasNumber", gson.toJson(seller.getOverseasNumber()));
            params.put("sourceType", seller.getSourceType());
            params.put("sourceData", gson.toJson(seller.getSourceData()));
            params.put("note", seller.getNote());
            params.put("remark", seller.getRemark());
            params.put("isIdNumberAvailable", seller.isIsIdNumberAvailable());
            params.put("dateOfAdvertisement", seller.getDateOfAdvertisement());
            params.put("directContact", seller.isDirectContact());
            params.put("broker", seller.isBroker());
            params.put("status", DataUtil.STATUS_REGISTERED);
            params.put("createdAt", currentTime);
            params.put("createdBy", userId);
            String queryString = "CREATE (a:Seller {"
                    + "sellerId:$sellerId,"
                    + "type:$type,"
                    + "salutation:$salutation,"
                    + "authorizedPerson:$authorizedPerson,"
                    + "fullName:$fullName,"
                    + "primaryContactNumber:$primaryContactNumber,"
                    + "sameAsMobile:$sameAsMobile,"
                    + "emails:$emails,"
                    + "otherContactNumbers:$otherContactNumbers,"
                    + "whatsAppNumber:$whatsAppNumber,"
                    + "address:$address,"
                    + "city:$city,"
                    + "country:$country,"
                    + "idNumber:$idNumber,"
                    + "idType:$idType,"
                    + "overseasNumber:$overseasNumber,"
                    + "sourceType:$sourceType,"
                    + "sourceData:$sourceData,"
                    + "note:$note,"
                    + "remark:$remark,"
                    + "isIdNumberAvailable:$isIdNumberAvailable,"
                    + "status:$status,"
                    + "dateOfAdvertisement:$dateOfAdvertisement,"
                    + "directContact :$directContact,"
                    + "broker :$broker,"
                    + "createdAt :$createdAt,"
                    + "createdBy :$createdBy,"
                    + "updatedAt : 0} ) RETURN a";

            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(queryString, params);
                    return null;
                });

                for (DODocument document : seller.getDocuments()) {
                    String sqlDocument = "MATCH (a:Seller {sellerId: '" + id + "'}),(d:Document {documentId: '" + document.getDocumentId() + "'}) CREATE (a)-[r:" + DAOCommonDataUtil.R_DOCUMENT + "]->(d)";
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
     * Seller update
     *
     * @param seller
     * @throws CustomException
     */
    @Override
    public void update(DOSeller seller) throws CustomException {
        try {

            long currentTime = Instant.now().getEpochSecond();

            Map<String, Object> params = new HashMap<>();
            params.put("sellerId", seller.getSellerId());
            params.put("type", seller.getType());
            params.put("salutation", seller.getSalutation());
            params.put("authorizedPerson", seller.getAuthorizedPerson());
            params.put("fullName", seller.getFullName());
            params.put("primaryContactNumber", seller.getPrimaryContactNumber());
            params.put("sameAsMobile", seller.isSameAsMobile());
            params.put("whatsAppNumber", seller.getWhatsAppNumber());
            params.put("otherContactNumbers", gson.toJson(seller.getOtherContactNumbers()));
            params.put("emails", gson.toJson(seller.getEmails()));
            params.put("address", seller.getAddress());
            params.put("city", seller.getCity());
            params.put("country", seller.getCountry());
            params.put("idNumber", seller.getIdNumber());
            params.put("idType", seller.getIdType());
            params.put("overseasNumber", gson.toJson(seller.getOverseasNumber()));
            params.put("sourceType", seller.getSourceType());
            params.put("sourceData", gson.toJson(seller.getSourceData()));
            params.put("note", seller.getNote());
            params.put("remark", seller.getRemark());
            params.put("isIdNumberAvailable", seller.isIsIdNumberAvailable());
            params.put("dateOfAdvertisement", seller.getDateOfAdvertisement());
            params.put("directContact", seller.isDirectContact());
            params.put("broker", seller.isBroker());
            params.put("updatedAt", currentTime);

            String queryString = "MATCH (a:Seller {sellerId:$sellerId}) SET "
                    + "a.type = $type,"
                    + "a.salutation = $salutation,"
                    + "a.authorizedPerson = $authorizedPerson,"
                    + "a.fullName = $fullName,"
                    + "a.primaryContactNumber = $primaryContactNumber,"
                    + "a.otherContactNumbers = $otherContactNumbers,"
                    + "a.sameAsMobile = $sameAsMobile,"
                    + "a.emails = $emails,"
                    + "a.whatsAppNumber = $whatsAppNumber,"
                    + "a.address = $address,"
                    + "a.city = $city,"
                    + "a.country = $country,"
                    + "a.overseasNumber = $overseasNumber,"
                    + "a.sourceType = $sourceType,"
                    + "a.sourceData = $sourceData,"
                    + "a.idNumber = $idNumber,"
                    + "a.idType = $idType,"
                    + "a.note = $note,"
                    + "a.remark = $remark,"
                    + "a.isIdNumberAvailable = $isIdNumberAvailable,"
                    + "a.dateOfAdvertisement = $dateOfAdvertisement,"
                    + "a.directContact = $directContact,"
                    + "a.broker = $broker,"
                    + "a.updatedAt = $updatedAt"
                    + " RETURN a";

            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(queryString, params);
                    return null;
                });

                String deleteQueryDocument = "MATCH (a:Seller {sellerId: '" + seller.getSellerId() + "'}) -[r:" + DAOCommonDataUtil.R_DOCUMENT + "]-(d:Document) DELETE r";
                session.executeWrite(tx -> {
                    tx.run(deleteQueryDocument);
                    return null;
                });

                for (DODocument document : seller.getDocuments()) {
                    String sqlDocument = "MATCH (a:Seller {sellerId: '" + seller.getSellerId() + "'}),(d:Document {documentId: '" + document.getDocumentId() + "'}) CREATE (a)-[r:" + DAOCommonDataUtil.R_DOCUMENT + "]->(d)";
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
     * Seller details get
     *
     * @param sellerId
     * @return Seller details
     * @throws CustomException
     */
    @Override
    public DOSeller get(String sellerId) throws CustomException {
        try {
            String queryString = "MATCH (a:Seller) WHERE a.sellerId = '" + sellerId + "' RETURN a";

            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    DOSeller seller = null;
                    Result result = (Result) tx.run(queryString);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        seller = DAODataFillUtil.getSeller(vData);
                        break;
                    }

                    if (seller != null) {
                        String queryString2 = "MATCH (s:Seller {sellerId: '" + sellerId + "'}) -[:" + DAOCommonDataUtil.R_DOCUMENT + "]-(d:Document) RETURN d";
                        Result result2 = (Result) tx.run(queryString2);
                        while (result2.hasNext()) {
                            Value vData2 = result2.next().fields().get(0).value();
                            seller.getDocuments().add(DAODataFillUtil.getDocument(vData2));
                        }

                        String queryString3 = "MATCH (p:Property {sellerId: '" + sellerId + "'}) RETURN count(p) as count";
                        Result result3 = (Result) tx.run(queryString3);
                        while (result3.hasNext()) {
                            Value vData3 = result3.next().fields().get(0).value();
                            seller.setNoOfProperties(vData3.asInt());
                        }

                    }

                    return seller;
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
    public void setStatus(String sellerId, String status) throws CustomException {
        try {
            long currentTime = Instant.now().getEpochSecond();

            String queryString = "MATCH (a:Seller {sellerId:'" + sellerId + "'}) SET a.status = '" + status + "', a.updatedAt = " + currentTime + " RETURN a";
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
     * Seller delete
     *
     * @param sellerId
     * @throws CustomException
     */
    @Override
    public void delete(String sellerId) throws CustomException {
        try {
            String queryString = "MATCH (a:Seller {sellerId:'" + sellerId + "'}) SET a.status = '" + DataUtil.STATUS_DELETED + "' RETURN a";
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
     * Seller is exists by sellerId
     *
     *
     * @param sellerId
     * @return isExist or not
     * @throws CustomException
     */
    @Override
    public boolean isExistsById(String sellerId) throws CustomException {
        try {
            String queryString = "MATCH (a:Seller) WHERE a.sellerId = '" + sellerId + "' RETURN a";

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

    public boolean isExists(String sellerId) throws CustomException {

        try {

            String queryString = "MATCH (a:SellerDeleted) WHERE a.sellerId = '" + sellerId + "' RETURN a";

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
     * Seller is exists by mobile number
     *
     * @param primaryContactNumber
     * @return is exist or not
     * @throws CustomException
     */
    @Override
    public boolean isSellerExistsByMobileNumber(String primaryContactNumber) throws CustomException {

        try {

            String queryString = "MATCH (a:Seller {primaryContactNumber: '" + primaryContactNumber + "'} ) WHERE a:Seller RETURN a";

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
     * Seller is exists by email
     *
     * @param email
     * @return is exist or not
     * @throws CustomException
     */
    @Override
    public boolean isSellerExistsByEmail(String email) throws CustomException {

        try {

            String queryString = "MATCH (a:Seller {email: '" + email + "'} ) WHERE a:Seller RETURN a";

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
     * Seller list
     *
     * @param userId
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return Seller list
     * @throws CustomException
     */
    @Override
    public ArrayList<DOSellerListItem> list(String userId, int skip, int limit, List<DOPropertyFilter> filterData,
            ArrayList<String> orderFields, boolean isDescending) throws CustomException {
        boolean own = false;
        boolean createdByUser = false;
        try {

            String label = "Seller";
            String queryString = "MATCH (a:" + label + ") ";
            String whereClause = "";

            if (filterData != null && !filterData.isEmpty()) {

                for (DOPropertyFilter f : filterData) {
                    if (f.getOperator() == FilterOperator.CUSTOM && f.getValue() != null) {
                        if (f.getProperty() != null && f.getProperty().equals("own") && (boolean) f.getValue()) {
                            own = true;
                        }
                        if (f.getProperty() != null && f.getProperty().equals("createdBy") && f.getValue() != null) {
                            createdByUser = true;
                        }
                    }
                }

                whereClause = FilterUtil.generateWhereClause("a", (ArrayList<DOPropertyFilter>) filterData);

            }
            if (own) {
                if (!whereClause.isEmpty()) {
                    queryString = "MATCH (a:Seller) OPTIONAL MATCH (a)-[R_SELLER]-(p:Property) WHERE (p.sellAgentId = '" + userId + "' OR p.rentAgentId = '" + userId + "') AND " + whereClause;
                } else {
                    queryString = "MATCH (a:Seller) OPTIONAL MATCH (a)-[R_SELLER]-(p:Property) WHERE (p.sellAgentId = '" + userId + "' OR p.rentAgentId = '" + userId + "') ";
                }
            } else {
                if (!whereClause.isEmpty()) {
                    queryString = queryString + " WHERE " + whereClause;
                }
            }

            queryString = queryString + " RETURN DISTINCT a ";

            if (orderFields != null && !orderFields.isEmpty()) {
                String orderStr = String.join(",a.", orderFields);
                queryString = queryString + "ORDER BY a." + orderStr;
                if (isDescending) {
                    queryString += " DESC";
                }
            } else {
                queryString = queryString + "ORDER BY a.sellerId";
                if (isDescending) {
                    queryString += " DESC";
                }
            }
            queryString = queryString + " SKIP " + skip + " LIMIT " + limit;

            System.out.println("---------------------------------------Seller list query String---------------------------------------------------------------");
            System.out.println(queryString);
            System.out.println("---------------------------------------end---------------------------------------------------------------");

            try (Session session = dbFactory.getSession()) {

                ArrayList<DOSellerListItem> list = new ArrayList<>();
                final String sql = queryString;
                final boolean isOwn = own;
                final boolean isCreatedByUser = createdByUser;
                return session.executeRead(tx -> {
                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        DOSellerListItem sellerListItem = DAODataFillUtil.getSellerListItem(vData);
                        String wClause = "";
                        if (isOwn) {
                            wClause = " WHERE (p.sellAgentId = '" + userId + "' OR p.rentAgentId = '" + userId + "')";
                            if (isCreatedByUser) {
                                wClause = " AND p.createdBy = '" + userId + "' AND p.status = 'REGISTERED'";
                            }
                        } else {
                            if (isCreatedByUser) {
                                wClause = " WHERE p.createdBy = '" + userId + "' AND p.status = 'REGISTERED'";
                            }
                        }

                        String queryString2 = "MATCH (p:Property {sellerId: '" + sellerListItem.getSellerId() + "'})" + wClause + " RETURN count(p) as count";

//                        if (isOwn) {
//                            queryString2 = "MATCH (p:Property {sellerId: '" + sellerListItem.getSellerId() + "'}) WHERE (p.sellAgentId = '" + userId + "' OR p.rentAgentId = '" + userId + "') RETURN count(p) as count";
//                        }
                        Result result2 = (Result) tx.run(queryString2);
                        while (result2.hasNext()) {
                            Value vData2 = result2.next().fields().get(0).value();
                            sellerListItem.setNoOfProperties(vData2.asInt());
                        }
                        list.add(sellerListItem);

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
     * Seller count
     *
     * @param userId
     * @param filterData
     * @return Seller count
     * @throws CustomException
     */
    @Override
    public int count(String userId, List<DOPropertyFilter> filterData) throws CustomException {

        try {

            String whereClause = "";
            String label = "Seller";
            String queryString = "MATCH (a:" + label + ") ";
            boolean own = false;
            if (filterData != null && !filterData.isEmpty()) {

                for (DOPropertyFilter f : filterData) {
                    if (f.getOperator() == FilterOperator.CUSTOM && f.getValue() != null) {
                        if (f.getProperty() != null && f.getProperty().equals("own") && (boolean) f.getValue()) {
                            own = true;
                            break;
                        }
                    }
                }
                whereClause = FilterUtil.generateWhereClause("a", (ArrayList<DOPropertyFilter>) filterData);
            }

            if (own) {
                if (!whereClause.isEmpty()) {
                    queryString = "MATCH (a:Seller) OPTIONAL MATCH (a)-[R_SELLER]-(p:Property) WHERE (p.sellAgentId = '" + userId + "' OR p.rentAgentId = '" + userId + "' OR a.createdBy = '" + userId + "') AND " + whereClause;
                } else {
                    queryString = "MATCH (a:Seller) OPTIONAL MATCH (a)-[R_SELLER]-(p:Property) WHERE (p.sellAgentId = '" + userId + "' OR p.rentAgentId = '" + userId + "') ";
                }
            } else {
                if (!whereClause.isEmpty()) {
                    queryString = queryString + " WHERE " + whereClause;
                }
            }

            queryString = queryString + " RETURN count(DISTINCT a) as count ";

            System.out.println("---------------------------------------Seller count query String---------------------------------------------------------------");
            System.out.println(queryString);
            System.out.println("---------------------------------------end---------------------------------------------------------------");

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
    public String getStatus(String sellerId) throws CustomException {
        try {
            String queryString = "MATCH (a:Seller) WHERE a.sellerId = '" + sellerId + "' RETURN a";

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
