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
import com.mrg.propertyweb.service.IApartmentManager;
import com.mrg.propertyweb.dataobject.DOApartment;
import com.mrg.propertyweb.dataobject.DOListCountResult;
import java.util.ArrayList;
import java.util.List;
import com.mrg.propertyweb.dataaccess.IDAOApartment;

/**
 *
 * @author Suranga
 */
public class ApartmentManager implements IApartmentManager {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());

    IDbFactory dbFactory;
    IDAOFactory daoFactory;
    IDAOApartment daoApartment;

    /**
     * Constructor
     *
     * @param db
     * @since 1.0
     */
    public ApartmentManager(IDbFactory db) {
        this.dbFactory = db;
        daoFactory = new Neo4jDbDAOFactory(db);
    }

    /**
     * Create Apartment
     *
     * @param apartment
     * @return property details
     * @throws CustomException
     */
    @Override
    public DOApartment create(DOApartment apartment) throws CustomException {
        daoApartment = daoFactory.getApartmentDAO();
        try {
            if (apartment == null) {
                throw new InvalidInputException("Invalid input data");
            }

            String type = InputValidatorUtil.validateStringProperty("pType", apartment.getpType().toUpperCase());
            apartment.setpType(type);

            switch (type) {
                //case "SELL_HOUSE":
                //case "LET_HOUSE":
                case "SELL_APARTMENT":
                case "LET_APARTMENT":
                //case "LET_COMMERCIAL_PROPERTY":
                //case "SELL_LAND":
                    break;
                default:
                    throw new InvalidInputException("Invalid property type . type : " + type);

            }

            String description = InputValidatorUtil.fillDefaultPropertyValues(apartment.getDescription());
            apartment.setDescription(description);

            if (description.length() > 500) {
                throw new InvalidInputException("Invalid Description. maximum character limit : " + 500);
            }

            String location = InputValidatorUtil.fillDefaultPropertyValues(apartment.getLocation());
            apartment.setLocation(location);

            String pid = daoApartment.create(apartment);

            DOApartment propertyData = daoApartment.get(pid);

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
     * Update Apartment
     *
     * @param apartment
     * @return property details
     * @throws CustomException
     */
    @Override
    public DOApartment update(DOApartment apartment) throws CustomException {

        daoApartment = daoFactory.getApartmentDAO();
        try {

            if (apartment == null) {
                throw new InvalidInputException("Invalid input data");
            }

            String pid = InputValidatorUtil.validateStringProperty("Pid", apartment.getPid());
            apartment.setPid(pid);

            if (!daoApartment.isExistsById(pid)) {
                throw new DoesNotExistException("Pid does not exist. pid : " + pid);
            }

            String description = InputValidatorUtil.fillDefaultPropertyValues(apartment.getDescription());
            apartment.setDescription(description);

            if (description.length() > 500) {
                throw new InvalidInputException("Invalid Description. maximum character limit : " + 500);
            }

            String location = InputValidatorUtil.fillDefaultPropertyValues(apartment.getLocation());
            apartment.setLocation(location);

            daoApartment.update(apartment);
            DOApartment propertyData = daoApartment.get(pid);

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
     * get apartment details
     *
     * @param pid
     * @return property details
     * @throws CustomException
     */
    @Override
    public DOApartment get(String pid) throws CustomException {

        daoApartment = daoFactory.getApartmentDAO();
        try {

            pid = InputValidatorUtil.validateStringProperty("pid", pid);

            if (!daoApartment.isExistsById(pid)) {
                throw new DoesNotExistException("Pid does not exist. pid : " + pid);
            }
            return daoApartment.get(pid);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * delete apartment
     *
     * @param pid
     * @return true/false deleted or not
     * @throws CustomException
     */
    @Override
    public boolean delete(String pid) throws CustomException {

        daoApartment = daoFactory.getApartmentDAO();
        try {

            pid = InputValidatorUtil.validateStringProperty("Pid", pid);

            if (!daoApartment.isExistsById(pid)) {
                throw new DoesNotExistException("Pid does not exist. Pid : " + pid);
            }
            boolean result = daoApartment.delete(pid);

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
     * get apartment list
     *
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return property list
     * @throws CustomException
     */
    @Override
    public ArrayList<DOApartment> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException {

        daoApartment = daoFactory.getApartmentDAO();
        try {

            if (skip <= 0) {
                skip = 0;
            }
            if (limit <= 0) {
                limit = 20;
            }

            return daoApartment.list(skip, limit, filterData, orderFields, isDescending);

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
     * get apartment count
     *
     * @param filterData
     * @return property count
     * @throws CustomException
     */
    @Override
    public DOListCountResult count(List<DOPropertyFilter> filterData) throws CustomException {

        daoApartment = daoFactory.getApartmentDAO();
        DOListCountResult countResult = new DOListCountResult();
        try {

            countResult.setCount(daoApartment.count(filterData));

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
