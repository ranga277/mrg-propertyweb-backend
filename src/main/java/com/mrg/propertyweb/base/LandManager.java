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
import com.mrg.propertyweb.service.ILandManager;
import com.mrg.propertyweb.dataobject.DOLand;
import com.mrg.propertyweb.dataobject.DOListCountResult;
import java.util.ArrayList;
import java.util.List;
import com.mrg.propertyweb.dataaccess.IDAOLand;

/**
 *
 * @author Suranga
 */
public class LandManager implements ILandManager {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());

    IDbFactory dbFactory;
    IDAOFactory daoFactory;
    IDAOLand daoLand;

    /**
     * Constructor
     *
     * @param db
     * @since 1.0
     */
    public LandManager(IDbFactory db) {
        this.dbFactory = db;
        daoFactory = new Neo4jDbDAOFactory(db);
    }

    /**
     * Create Land
     *
     * @param land
     * @return property details
     * @throws CustomException
     */
    @Override
    public DOLand create(DOLand land) throws CustomException {
        daoLand = daoFactory.getLandDAO();
        try {
            if (land == null) {
                throw new InvalidInputException("Invalid input data");
            }

            String type = InputValidatorUtil.validateStringProperty("pType", land.getpType().toUpperCase());
            land.setpType(type);

            switch (type) {
                //case "SELL_HOUSE":
                //case "LET_HOUSE":
                //case "SELL_APARTMENT":
                //case "LET_APARTMENT":
                //case "LET_COMMERCIAL_PROPERTY":
                case "SELL_LAND":
                    break;
                default:
                    throw new InvalidInputException("Invalid property type . type : " + type);

            }

            String description = InputValidatorUtil.fillDefaultPropertyValues(land.getDescription());
            land.setDescription(description);

            if (description.length() > 500) {
                throw new InvalidInputException("Invalid Description. maximum character limit : " + 500);
            }

            String location = InputValidatorUtil.fillDefaultPropertyValues(land.getLocation());
            land.setLocation(location);

            String pid = daoLand.create(land);

            DOLand propertyData = daoLand.get(pid);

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
     * Update Land
     *
     * @param land
     * @return property details
     * @throws CustomException
     */
    @Override
    public DOLand update(DOLand land) throws CustomException {

        daoLand = daoFactory.getLandDAO();
        try {

            if (land == null) {
                throw new InvalidInputException("Invalid input data");
            }

            String pid = InputValidatorUtil.validateStringProperty("Pid", land.getPid());
            land.setPid(pid);

            if (!daoLand.isExistsById(pid)) {
                throw new DoesNotExistException("Pid does not exist. pid : " + pid);
            }

            String description = InputValidatorUtil.fillDefaultPropertyValues(land.getDescription());
            land.setDescription(description);

            if (description.length() > 500) {
                throw new InvalidInputException("Invalid Description. maximum character limit : " + 500);
            }

            String location = InputValidatorUtil.fillDefaultPropertyValues(land.getLocation());
            land.setLocation(location);

            daoLand.update(land);
            DOLand propertyData = daoLand.get(pid);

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
     * get land details
     *
     * @param pid
     * @return property details
     * @throws CustomException
     */
    @Override
    public DOLand get(String pid) throws CustomException {

        daoLand = daoFactory.getLandDAO();
        try {

            pid = InputValidatorUtil.validateStringProperty("pid", pid);

            if (!daoLand.isExistsById(pid)) {
                throw new DoesNotExistException("Pid does not exist. pid : " + pid);
            }
            return daoLand.get(pid);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * delete land
     *
     * @param pid
     * @return true/false deleted or not
     * @throws CustomException
     */
    @Override
    public boolean delete(String pid) throws CustomException {

        daoLand = daoFactory.getLandDAO();
        try {

            pid = InputValidatorUtil.validateStringProperty("Pid", pid);

            if (!daoLand.isExistsById(pid)) {
                throw new DoesNotExistException("Pid does not exist. Pid : " + pid);
            }
            boolean result = daoLand.delete(pid);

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
     * get land list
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
    public ArrayList<DOLand> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException {

        daoLand = daoFactory.getLandDAO();
        try {

            if (skip <= 0) {
                skip = 0;
            }
            if (limit <= 0) {
                limit = 20;
            }

            return daoLand.list(skip, limit, filterData, orderFields, isDescending);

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
     * get land count
     *
     * @param filterData
     * @return property count
     * @throws CustomException
     */
    @Override
    public DOListCountResult count(List<DOPropertyFilter> filterData) throws CustomException {

        daoLand = daoFactory.getLandDAO();
        DOListCountResult countResult = new DOListCountResult();
        try {

            countResult.setCount(daoLand.count(filterData));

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
