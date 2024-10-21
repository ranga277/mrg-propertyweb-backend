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
import com.mrg.propertyweb.dataobject.DOProperty;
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
public class DAOProperty implements IDAOProperty {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    IDbFactory dbFactory;

    DAOProperty(IDbFactory db) {
        dbFactory = db;
    }

    /**
     * Property create
     *
     * @param property
     * @return id
     * @throws CustomException
     */
    @Override
    public String create(DOProperty property) throws CustomException {

        try {

            String id = UUID.randomUUID().toString();

            long currentTime = Instant.now().getEpochSecond();
            String queryString = "CREATE (a:Property {propertyId:'" + id + "', type:'" + property.getType() + "', description:'" + property.getDescription() + "',location:'" + property.getLocation() + "', createdAt : " + currentTime + ", updatedAt : 0} ) RETURN a";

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
     * Property update
     *
     * @param property
     * @throws CustomException
     */
    @Override
    public void update(DOProperty property) throws CustomException {
        try {

            long currentTime = Instant.now().getEpochSecond();

            String queryString = "MATCH (a:Property {propertyId:'" + property.getPropertyId() + "'}) SET a.description = '" + property.getDescription() + "', a.location = '" + property.getLocation() + "', a.updatedAt = " + currentTime + " RETURN a";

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
     * Property details get
     *
     * @param propertyId
     * @return Property details
     * @throws CustomException
     */
    @Override
    public DOProperty get(String propertyId) throws CustomException {
        try {
            String queryString = "MATCH (a:Property) WHERE a.propertyId = '" + propertyId + "' RETURN a";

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

    /**
     * Property details get Deleted Property
     *
     * @param propertyId
     * @return Property details
     * @throws CustomException
     */
    @Override
    public DOProperty getDeletedProperty(String propertyId) throws CustomException {
        try {

            String queryString = "MATCH (a:PropertyDeleted) WHERE a.propertyId = '" + propertyId + "' RETURN a";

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

    /**
     * Property delete
     *
     * @param propertyId
     * @return deleted or not
     * @throws CustomException
     */
    @Override
    public boolean delete(String propertyId) throws CustomException {
        boolean isDeleted = false;

        try {

            String queryString = "match (a:Property {propertyId: '" + propertyId + "'}) set a :PropertyDeleted REMOVE a :Property RETURN a";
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
     * Property remove
     *
     * @param propertyId
     * @return
     * @throws CustomException
     */
    @Override
    public boolean remove(String propertyId) throws CustomException {
        boolean isDeleted = false;

        try {
            String queryString = "match (a:PropertyDeleted {propertyId: '" + propertyId + "'}) DELETE a";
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
     * Property is exists by propertyId
     *
     *
     * @param propertyId
     * @return isExist or not
     * @throws CustomException
     */
    @Override
    public boolean isExistsById(String propertyId) throws CustomException {
        try {
            String queryString = "MATCH (a:Property) WHERE a.propertyId = '" + propertyId + "' RETURN a";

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
     * Property list
     *
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @param deleted
     * @return Property list
     * @throws CustomException
     */
    @Override
    public ArrayList<DOProperty> list(int skip, int limit, List<DOPropertyFilter> filterData,
            ArrayList<String> orderFields, boolean isDescending, boolean deleted) throws CustomException {

        try {

            String label = deleted ? "PropertyDeleted" : "Property";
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
                queryString = queryString + "ORDER BY a.propertyId";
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
     * @param deleted
     * @return Property count
     * @throws CustomException
     */
    @Override
    public int count(List<DOPropertyFilter> filterData, boolean deleted) throws CustomException {

        try {

            String whereClause = "";
            String label = deleted ? "PropertyDeleted" : "Property";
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
