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
import com.mrg.propertyweb.dataobject.DOPerson;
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
public class DAOPerson implements IDAOPerson {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    IDbFactory dbFactory;

    DAOPerson(IDbFactory db) {
        dbFactory = db;
    }

    /**
     * Person create
     *
     * @param person
     * @return id
     * @throws CustomException
     */
    @Override
    public String create(DOPerson person) throws CustomException {

        try {

            String id = UUID.randomUUID().toString();

            long currentTime = Instant.now().getEpochSecond();
            String queryString = "CREATE (a:Person {personId:'" + id + "', type:'" + person.getType() + "', fullName:'" + person.getFullName() + "',phoneNumber:'" + person.getPhoneNumber() + "',email:'" + person.getEmail() + "', createdAt : " + currentTime + ", updatedAt : 0} ) RETURN a";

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
     * Person update
     *
     * @param person
     * @throws CustomException
     */
    @Override
    public void update(DOPerson person) throws CustomException {
        try {

            long currentTime = Instant.now().getEpochSecond();

            String queryString = "MATCH (a:Person {personId:'" + person.getPersonId() + "'}) SET a.fullName = '" + person.getFullName() + "', a.phoneNumber = '" + person.getPhoneNumber() + "', a.email = '" + person.getEmail() + "', a.updatedAt = " + currentTime + " RETURN a";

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
     * Person details get
     *
     * @param personId
     * @return Person details
     * @throws CustomException
     */
    @Override
    public DOPerson get(String personId) throws CustomException {
        try {
            String queryString = "MATCH (a:Person) WHERE a.personId = '" + personId + "' RETURN a";

            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    DOPerson person = null;
                    Result result = (Result) tx.run(queryString);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        person = DAODataFillUtil.getPerson(vData);
                        break;
                    }
                    return person;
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
     * Person details get Deleted Person
     *
     * @param personId
     * @return Person details
     * @throws CustomException
     */
    @Override
    public DOPerson getDeletedPerson(String personId) throws CustomException {
        try {

            String queryString = "MATCH (a:PersonDeleted) WHERE a.personId = '" + personId + "' RETURN a";

            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    DOPerson person = null;
                    Result result = (Result) tx.run(queryString);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        person = DAODataFillUtil.getPerson(vData);
                        break;
                    }
                    return person;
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
     * Person details get by phone number
     *
     * @param phoneNumber
     * @return Person details
     * @throws CustomException
     */
    @Override
    public DOPerson getByPhoneNumber(String phoneNumber) throws CustomException {
        try {

            String queryString = "MATCH (a:Person) WHERE a.phoneNumber = '" + phoneNumber + "' RETURN a";

            try (Session session = dbFactory.getSession()) {
                return session.executeRead(tx -> {
                    DOPerson person = null;
                    Result result = (Result) tx.run(queryString);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        person = DAODataFillUtil.getPerson(vData);
                        break;
                    }
                    return person;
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
     * Person delete
     *
     * @param personId
     * @return deleted or not
     * @throws CustomException
     */
    @Override
    public boolean delete(String personId) throws CustomException {
        boolean isDeleted = false;

        try {

            String queryString = "match (a:Person {personId: '" + personId + "'}) set a :PersonDeleted REMOVE a :Person RETURN a";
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
     * Person remove
     *
     * @param personId
     * @return
     * @throws CustomException
     */
    @Override
    public boolean remove(String personId) throws CustomException {
        boolean isDeleted = false;

        try {
            String queryString = "match (a:PersonDeleted {personId: '" + personId + "'}) DELETE a";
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
     * Person is exists by personId
     *
     *
     * @param personId
     * @return isExist or not
     * @throws CustomException
     */
    @Override
    public boolean isExistsById(String personId) throws CustomException {
        try {
            String queryString = "MATCH (a:Person) WHERE a.personId = '" + personId + "' RETURN a";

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
     * Deleted Person is exists by personId
     *
     * @param personId
     * @return isExist or not
     * @throws CustomException
     */
    @Override
    public boolean isExistsByDeletedId(String personId) throws CustomException {

        try {

            String queryString = "MATCH (a:PersonDeleted) WHERE a.personId = '" + personId + "' RETURN a";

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
     * Person is exists by phone number
     *
     * @param phone
     * @return is exist or not
     * @throws CustomException
     */
    @Override
    public boolean isPersonExistsByPhoneNumber(String phone) throws CustomException {

        try {

            String queryString = "MATCH (a:Person {phoneNumber: '" + phone + "'} ) WHERE a:Person OR a:PersonDeleted RETURN a";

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
     * Person is exists by email
     *
     * @param email
     * @return is exist or not
     * @throws CustomException
     */
    @Override
    public boolean isPersonExistsByEmail(String email) throws CustomException {

        try {

            String queryString = "MATCH (a:Person {email: '" + email + "'} ) WHERE a:Person OR a:PersonDeleted RETURN a";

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
     * Person list
     *
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @param deleted
     * @return Person list
     * @throws CustomException
     */
    @Override
    public ArrayList<DOPerson> list(int skip, int limit, List<DOPropertyFilter> filterData,
            ArrayList<String> orderFields, boolean isDescending, boolean deleted) throws CustomException {

        try {

            String label = deleted ? "PersonDeleted" : "Person";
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
                queryString = queryString + "ORDER BY a.personId";
                if (isDescending) {
                    queryString += " DESC";
                }
            }
            queryString = queryString + " SKIP " + skip + " LIMIT " + limit;

            try (Session session = dbFactory.getSession()) {

                ArrayList<DOPerson> list = new ArrayList<>();
                final String sql = queryString;
                return session.executeRead(tx -> {

                    Result result = (Result) tx.run(sql);
                    while (result.hasNext()) {
                        Value vData = result.next().fields().get(0).value();
                        list.add(DAODataFillUtil.getPerson(vData));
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
     * Person count
     *
     * @param filterData
     * @param deleted
     * @return Person count
     * @throws CustomException
     */
    @Override
    public int count(List<DOPropertyFilter> filterData, boolean deleted) throws CustomException {

        try {

            String whereClause = "";
            String label = deleted ? "PersonDeleted" : "Person";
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
