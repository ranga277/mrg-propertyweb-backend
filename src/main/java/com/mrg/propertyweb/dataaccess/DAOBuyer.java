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
import com.mrg.propertyweb.dataobject.DOBuyer;
import com.mrg.propertyweb.dbmanager.IDbFactory;
import com.mrg.propertyweb.filters.FilterUtil;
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
public class DAOBuyer implements IDAOBuyer {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    IDbFactory dbFactory;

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
            String queryString = "CREATE (a:Buyer {buyerId:'" + id + "', fullName:'" + buyer.getFullName() + "', email:'" + buyer.getEmail() + "',mobileNumber:'" + buyer.getMobileNumber()
                    + "',whatsAppNumber:'" + buyer.getWhatsAppNumber() + "',address:'" + buyer.getAddress() + "',city:'" + buyer.getCity() + "',country:'" + buyer.getCountry() + "', createdAt : " + currentTime + ", updatedAt : 0} ) RETURN a";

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
     * Buyer update
     *
     * @param buyer
     * @throws CustomException
     */
    @Override
    public void update(DOBuyer buyer) throws CustomException {
        try {

            long currentTime = Instant.now().getEpochSecond();

            String queryString = "MATCH (a:Buyer {buyerId:'" + buyer.getId() + "'}) SET a.fullName = '" + buyer.getFullName() + "', a.mobileNumber = '" + buyer.getMobileNumber()
                    + "', a.email = '" + buyer.getEmail() + "', a.updatedAt = " + currentTime + " RETURN a";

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

    /**
     * Buyer details get Deleted Buyer
     *
     * @param buyerId
     * @return Buyer details
     * @throws CustomException
     */
    @Override
    public DOBuyer getDeletedBuyer(String buyerId) throws CustomException {
        try {

            String queryString = "MATCH (a:BuyerDeleted) WHERE a.buyerId = '" + buyerId + "' RETURN a";

            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    DOBuyer buyer = null;
                    Result result = (Result) tx.run(queryString);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        buyer = DAODataFillUtil.getBuyer(vData);
                        break;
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

    /**
     * Buyer details get by phone number
     *
     * @param phoneNumber
     * @return Buyer details
     * @throws CustomException
     */
    @Override
    public DOBuyer getByPhoneNumber(String phoneNumber) throws CustomException {
        try {

            String queryString = "MATCH (a:Buyer) WHERE a.phoneNumber = '" + phoneNumber + "' RETURN a";

            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    DOBuyer buyer = null;
                    Result result = (Result) tx.run(queryString);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        buyer = DAODataFillUtil.getBuyer(vData);
                        break;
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

    /**
     * Buyer delete
     *
     * @param buyerId
     * @return deleted or not
     * @throws CustomException
     */
    @Override
    public boolean delete(String buyerId) throws CustomException {
        boolean isDeleted = false;

        try {

            String queryString = "match (a:Buyer {buyerId: '" + buyerId + "'}) set a :BuyerDeleted REMOVE a :Buyer RETURN a";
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
     * Buyer remove
     *
     * @param buyerId
     * @return
     * @throws CustomException
     */
    @Override
    public boolean remove(String buyerId) throws CustomException {
        boolean isDeleted = false;

        try {
            String queryString = "match (a:BuyerDeleted {buyerId: '" + buyerId + "'}) DELETE a";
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

    /**
     * Deleted Buyer is exists by buyerId
     *
     * @param buyerId
     * @return isExist or not
     * @throws CustomException
     */
    @Override
    public boolean isExistsByDeletedId(String buyerId) throws CustomException {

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
     * Buyer is exists by phone number
     *
     * @param phone
     * @return is exist or not
     * @throws CustomException
     */
    @Override
    public boolean isBuyerExistsByPhoneNumber(String phone) throws CustomException {

        try {

            String queryString = "MATCH (a:Buyer {phoneNumber: '" + phone + "'} ) WHERE a:Buyer OR a:BuyerDeleted RETURN a";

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

            String queryString = "MATCH (a:Buyer {email: '" + email + "'} ) WHERE a:Buyer OR a:BuyerDeleted RETURN a";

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
     * @param deleted
     * @return Buyer list
     * @throws CustomException
     */
    @Override
    public ArrayList<DOBuyer> list(int skip, int limit, List<DOPropertyFilter> filterData,
            ArrayList<String> orderFields, boolean isDescending, boolean deleted) throws CustomException {

        try {

            String label = deleted ? "BuyerDeleted" : "Buyer";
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
                queryString = queryString + "ORDER BY a.buyerId";
                if (isDescending) {
                    queryString += " DESC";
                }
            }
            queryString = queryString + " SKIP " + skip + " LIMIT " + limit;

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

    /**
     * Buyer count
     *
     * @param filterData
     * @param deleted
     * @return Buyer count
     * @throws CustomException
     */
    @Override
    public int count(List<DOPropertyFilter> filterData, boolean deleted) throws CustomException {

        try {

            String whereClause = "";
            String label = deleted ? "BuyerDeleted" : "Buyer";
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
