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
     * @param seller
     * @return id
     * @throws CustomException
     */
    @Override
    public String create(DOSeller seller) throws CustomException {

        try {

            String id = UUID.randomUUID().toString();

            long currentTime = Instant.now().getEpochSecond();
            String queryString = "CREATE (a:Seller {sellerId:'" + id + "', fullName:'" + seller.getFullName() + "', primaryContactNumber:'" + seller.getPrimaryContactNumber() + "', email:'" + seller.getEmail() + "',otherContactNumbers:'" + gson.toJson(seller.getOtherContactNumbers())
                    + "',whatsAppNumber:'" + seller.getWhatsAppNumber() + "',address:'" + seller.getAddress() + "',city:'" + seller.getCity() + "',country:'" + seller.getCountry() + "',idNumber:'" + seller.getIdNumber() + "',overseasNumber:'" + seller.getOverseasNumber() + "',secondEmail:'" + seller.getSecondEmail() + "',sourceType:'" + seller.getSourceType()
                    + "', note:'" + seller.getNote() + "', remark:'" + seller.getRemark() + "', status:'" + DataUtil.STATUS_REGISTERED + "', dateOfAdvertisement : " + seller.getDateOfAdvertisement()
                    + ", directContact : " + seller.isDirectContact() + ", createdAt : " + currentTime + ", updatedAt : 0} ) RETURN a";

            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(queryString);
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

            String queryString = "MATCH (a:Seller {sellerId:'" + seller.getSellerId() + "'}) SET a.fullName = '" + seller.getFullName() + "', a.primaryContactNumber = '" + seller.getPrimaryContactNumber() + "', a.otherContactNumbers = '" + gson.toJson(seller.getOtherContactNumbers())
                    + "', a.email = '" + seller.getEmail() + "', a.whatsAppNumber = '" + seller.getWhatsAppNumber() + "', a.address = '" + seller.getAddress() + "', a.city = '" + seller.getCity() + "', a.country = '" + seller.getCountry()
                    + "', a.overseasNumber = '" + seller.getOverseasNumber() + "', a.secondEmail = '" + seller.getSecondEmail() + "', a.sourceType = '" + seller.getSourceType()
                    + "', a.idNumber = '" + seller.getIdNumber() + "', a.note = '" + seller.getNote() + "', a.remark = '" + seller.getRemark() + "', a.dateOfAdvertisement = " + seller.getDateOfAdvertisement()
                    + ", a.directContact = " + seller.isDirectContact() + ", a.updatedAt = " + currentTime + " RETURN a";

            try (Session session = dbFactory.getSession()) {
                session.executeWrite(tx -> {
                    tx.run(queryString);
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
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return Seller list
     * @throws CustomException
     */
    @Override
    public ArrayList<DOSellerListItem> list(int skip, int limit, List<DOPropertyFilter> filterData,
            ArrayList<String> orderFields, boolean isDescending) throws CustomException {

        try {

            String label = "Seller";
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
                queryString = queryString + "ORDER BY a.sellerId";
                if (isDescending) {
                    queryString += " DESC";
                }
            }
            queryString = queryString + " SKIP " + skip + " LIMIT " + limit;

            try (Session session = dbFactory.getSession()) {

                ArrayList<DOSellerListItem> list = new ArrayList<>();
                final String sql = queryString;
                return session.executeRead(tx -> {
                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        DOSellerListItem sellerListItem = DAODataFillUtil.getSellerListItem(vData);
                        String queryString2 = "MATCH (p:Property {sellerId: '" + sellerListItem.getSellerId() + "'}) RETURN count(p) as count";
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
     * @param filterData
     * @return Seller count
     * @throws CustomException
     */
    @Override
    public int count(List<DOPropertyFilter> filterData) throws CustomException {

        try {

            String whereClause = "";
            String label = "Seller";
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
