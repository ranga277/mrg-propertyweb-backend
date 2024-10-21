/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.base;

import com.mrg.propertyweb.filters.DOPropertyFilter;
import com.mrg.propertyweb.exceptions.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.mrg.propertyweb.dataaccess.Neo4jDbDAOFactory;
import com.mrg.propertyweb.util.InputValidatorUtil;
import com.mrg.propertyweb.dataaccess.IDAOFactory;
import com.mrg.propertyweb.dbmanager.IDbFactory;
import com.mrg.propertyweb.service.IPropertyManager;
import com.mrg.propertyweb.dataaccess.IDAOProperty;
import com.mrg.propertyweb.dataobject.DOProperty;
import com.mrg.propertyweb.dataobject.DOListCountResult;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Suranga
 */
public class PropertyManager implements IPropertyManager {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());

    IDbFactory dbFactory;
    IDAOFactory daoFactory;
    IDAOProperty daoProperty;

    /**
     * Constructor
     *
     * @param db
     * @since 1.0
     */
    public PropertyManager(IDbFactory db) {
        this.dbFactory = db;
        daoFactory = new Neo4jDbDAOFactory(db);
    }

    /**
     * Create Property
     *
     * @param property
     * @return property details
     * @throws CustomException
     */
    @Override
    public DOProperty create(DOProperty property) throws CustomException {
        daoProperty = daoFactory.getPropertyDAO();
        try {
            if (property == null) {
                throw new InvalidInputException("Invalid input data");
            }

            String type = InputValidatorUtil.validateStringProperty("Type", property.getType().toUpperCase());
            property.setType(type);

            switch (type) {
                case "SELL_HOUSE":
                case "LET_HOUSE":
                case "SELL_APARTMENT":
                case "LET_APARTMENT":
                case "LET_COMMERCIAL_PROPERTY":
                case "SELL_LAND":
                    break;
                default:
                    throw new InvalidInputException("Invalid property type . type : " + type);

            }

            String description = InputValidatorUtil.fillDefaultPropertyValues(property.getDescription());
            property.setDescription(description);

            if (description.length() > 500) {
                throw new InvalidInputException("Invalid Full Name. maximum character limit : " + 24);
            }

            String location = InputValidatorUtil.fillDefaultPropertyValues(property.getLocation());
            property.setLocation(location);

            String propertyId = daoProperty.create(property);

            DOProperty propertyData = daoProperty.get(propertyId);

            return propertyData;

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * Update Property
     *
     * @param property
     * @return property details
     * @throws CustomException
     */
    @Override
    public DOProperty update(DOProperty property) throws CustomException {

        daoProperty = daoFactory.getPropertyDAO();
        try {

            if (property == null) {
                throw new InvalidInputException("Invalid input data");
            }

            String propertyId = InputValidatorUtil.validateStringProperty("Property Id", property.getPropertyId());
            property.setPropertyId(propertyId);

            if (!daoProperty.isExistsById(property.getPropertyId())) {
                throw new DoesNotExistException("Property does not exist. Property Id : " + property.getPropertyId());
            }
            String type = InputValidatorUtil.validateStringProperty("Type", property.getType().toUpperCase());
            property.setType(type);

            switch (type) {
                case "SELL_HOUSE":
                case "LET_HOUSE":
                case "SELL_APARTMENT":
                case "LET_APARTMENT":
                case "LET_COMMERCIAL_PROPERTY":
                case "SELL_LAND":
                    break;
                default:
                    throw new InvalidInputException("Invalid property type . type : " + type);

            }

            String description = InputValidatorUtil.fillDefaultPropertyValues(property.getDescription());
            property.setDescription(description);

            if (description.length() > 500) {
                throw new InvalidInputException("Invalid Full Name. maximum character limit : " + 24);
            }

            String location = InputValidatorUtil.fillDefaultPropertyValues(property.getLocation());
            property.setLocation(location);

            daoProperty.update(property);
            DOProperty propertyData = daoProperty.get(propertyId);

            return propertyData;

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * get Property details
     *
     * @param propertyId
     * @return property details
     * @throws CustomException
     */
    @Override
    public DOProperty get(String propertyId) throws CustomException {

        daoProperty = daoFactory.getPropertyDAO();
        try {

            propertyId = InputValidatorUtil.validateStringProperty("Property Id", propertyId);

            if (!daoProperty.isExistsById(propertyId)) {
                throw new DoesNotExistException("Property Id does not exist. Property Id : " + propertyId);
            }
            return daoProperty.get(propertyId);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * delete property
     *
     * @param propertyId
     * @return true/false deleted or not
     * @throws CustomException
     */
    @Override
    public boolean delete(String propertyId) throws CustomException {

        daoProperty = daoFactory.getPropertyDAO();
        try {

            propertyId = InputValidatorUtil.validateStringProperty("Property Id", propertyId);

            if (!daoProperty.isExistsById(propertyId)) {
                throw new DoesNotExistException("Property Id does not exist. Property Id : " + propertyId);
            }
            boolean result = daoProperty.delete(propertyId);

            return result;

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     *
     * remove property
     *
     * @param propertyId
     * @return true/false removed or not
     * @throws CustomException
     */
    @Override
    public boolean remove(String propertyId) throws CustomException {

        daoProperty = daoFactory.getPropertyDAO();

        try {

            propertyId = InputValidatorUtil.validateStringProperty("Property Id", propertyId);

            DOProperty propertyResult = daoProperty.getDeletedProperty(propertyId);
            if (propertyResult == null) {
                throw new DoesNotExistException("Property Id does not exist. Property Id : " + propertyId);
            }

            boolean result = daoProperty.remove(propertyId);

            return result;

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * get property list
     *
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @param deleted
     * @return property list
     * @throws CustomException
     */
    @Override
    public ArrayList<DOProperty> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending, boolean deleted) throws CustomException {

        daoProperty = daoFactory.getPropertyDAO();
        try {

            if (skip <= 0) {
                skip = 0;
            }
            if (limit <= 0) {
                limit = 20;
            }

            return daoProperty.list(skip, limit, filterData, orderFields, isDescending, deleted);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     *
     * get property count
     *
     * @param filterData
     * @param deleted
     * @return property count
     * @throws CustomException
     */
    @Override
    public DOListCountResult count(List<DOPropertyFilter> filterData, boolean deleted) throws CustomException {

        daoProperty = daoFactory.getPropertyDAO();
        DOListCountResult countResult = new DOListCountResult();
        try {

            countResult.setCount(daoProperty.count(filterData, deleted));

            return countResult;

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

}
