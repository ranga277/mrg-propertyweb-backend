/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.dataaccess;

import com.google.gson.Gson;
import com.mrg.propertyweb.filters.DOPropertyFilter;
import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.exceptions.DatabaseException;
import com.mrg.propertyweb.dataaccess.util.DAODataFillUtil;
import com.mrg.propertyweb.dataobject.DOSeller;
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
            String queryString = "CREATE (a:Seller {sellerId:'" + id + "', fullName:'" + seller.getFullName() + "', primaryContactNumber:'" + seller.getPrimaryContactNumber() + "', email:'" + seller.getEmail() + "',contactNumbers:'" + gson.toJson(seller.getContactNumbers())
                    + "',whatsAppNumber:'" + seller.getWhatsAppNumber() + "',address:'" + seller.getAddress() + "',overseasNumber:'" + seller.getOverseasNumber() + "',secondEmail:'" + seller.getSecondEmail() + "',sourceType:'" + seller.getSourceType()
                    + "', note:'" + seller.getNote() + "', remark:'" + seller.getRemark() + "', absoluteOwnerName:'" + seller.getAbsoluteOwnerName() + "', status:'" + DataUtil.STATUS_ACTIVE + "', dateOfAdvertisement : " + seller.getDateOfAdvertisement()
                    + ", directContact : " + seller.isDirectContact() + ", absoluteOwner : " + seller.isAbsoluteOwner() + ", createdAt : " + currentTime + ", updatedAt : 0} ) RETURN a";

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

            String queryString = "MATCH (a:Seller {sellerId:'" + seller.getId() + "'}) SET a.fullName = '" + seller.getFullName() + "', a.primaryContactNumber = '" + seller.getPrimaryContactNumber() + "', a.contactNumbers = '" + gson.toJson(seller.getContactNumbers())
                    + "', a.email = '" + seller.getEmail() + "', a.whatsAppNumber = '" + seller.getWhatsAppNumber() + "', a.address = '" + seller.getAddress()
                    + "', a.overseasNumber = '" + seller.getOverseasNumber() + "', a.secondEmail = '" + seller.getSecondEmail() + "', a.sourceType = '" + seller.getSourceType()
                    + "', a.note = '" + seller.getNote() + "', a.remark = '" + seller.getRemark() + "', a.absoluteOwnerName = '" + seller.getAbsoluteOwnerName() + "', a.dateOfAdvertisement = " + seller.getDateOfAdvertisement()
                    + ", a.directContact = " + seller.isDirectContact() + ", a.absoluteOwner = " + seller.isAbsoluteOwner() + ", a.updatedAt = " + currentTime + " RETURN a";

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
    public void activate(String sellerId) throws CustomException {
        try {
            String queryString = "MATCH (a:Seller {sellerId:'" + sellerId + "'}) SET a.status = '" + DataUtil.STATUS_ACTIVE + "' RETURN a";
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
    public void deactivate(String sellerId) throws CustomException {
        try {
            String queryString = "MATCH (a:Seller {sellerId:'" + sellerId + "'}) SET a.status = '" + DataUtil.STATUS_INACTIVE + "' RETURN a";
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
    public ArrayList<DOSeller> list(int skip, int limit, List<DOPropertyFilter> filterData,
            ArrayList<String> orderFields, boolean isDescending) throws CustomException {

        try {

            String label = "Seller";
            String queryString = "MATCH (a:" + label + ") ";

            String whereClause = "";
            if (filterData != null && filterData.size() > 0) {
                whereClause = FilterUtil.generateWhereClause("a", (ArrayList<DOPropertyFilter>) filterData);
            }
            if (!whereClause.isEmpty()) {
                queryString = queryString + " WHERE " + whereClause;
            }
            queryString = queryString + " RETURN a ";

            if (orderFields != null && orderFields.size() > 0) {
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

                ArrayList<DOSeller> list = new ArrayList<>();
                final String sql = queryString;
                return session.executeRead(tx -> {

                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        list.add(DAODataFillUtil.getSeller(vData));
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
            if (filterData != null && filterData.size() > 0) {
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

}
