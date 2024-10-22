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
import com.mrg.propertyweb.service.IHouseManager;
import com.mrg.propertyweb.dataobject.DOHouse;
import com.mrg.propertyweb.dataobject.DOListCountResult;
import java.util.ArrayList;
import java.util.List;
import com.mrg.propertyweb.dataaccess.IDAOHouse;

/**
 *
 * @author Suranga
 */
public class HouseManager implements IHouseManager {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());

    IDbFactory dbFactory;
    IDAOFactory daoFactory;
    IDAOHouse daoHouse;

    /**
     * Constructor
     *
     * @param db
     * @since 1.0
     */
    public HouseManager(IDbFactory db) {
        this.dbFactory = db;
        daoFactory = new Neo4jDbDAOFactory(db);
    }

    /**
     * Create House
     *
     * @param house
     * @return property details
     * @throws CustomException
     */
    @Override
    public DOHouse create(DOHouse house) throws CustomException {
        daoHouse = daoFactory.getHouseDAO();
        try {
            if (house == null) {
                throw new InvalidInputException("Invalid input data");
            }

            String type = InputValidatorUtil.validateStringProperty("pType", house.getpType().toUpperCase());
            house.setpType(type);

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

            String description = InputValidatorUtil.fillDefaultPropertyValues(house.getDescription());
            house.setDescription(description);

            if (description.length() > 500) {
                throw new InvalidInputException("Invalid Description. maximum character limit : " + 500);
            }

            String location = InputValidatorUtil.fillDefaultPropertyValues(house.getLocation());
            house.setLocation(location);

            String pid = daoHouse.create(house);

            DOHouse propertyData = daoHouse.get(pid);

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
     * Update House
     *
     * @param house
     * @return property details
     * @throws CustomException
     */
    @Override
    public DOHouse update(DOHouse house) throws CustomException {

        daoHouse = daoFactory.getHouseDAO();
        try {

            if (house == null) {
                throw new InvalidInputException("Invalid input data");
            }

            String pid = InputValidatorUtil.validateStringProperty("Pid", house.getPid());
            house.setPid(pid);

            if (!daoHouse.isExistsById(pid)) {
                throw new DoesNotExistException("Pid does not exist. pid : " + pid);
            }
            String type = InputValidatorUtil.validateStringProperty("pType", house.getpType().toUpperCase());
            house.setpType(type);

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

            String description = InputValidatorUtil.fillDefaultPropertyValues(house.getDescription());
            house.setDescription(description);

            if (description.length() > 500) {
                throw new InvalidInputException("Invalid Description. maximum character limit : " + 500);
            }

            String location = InputValidatorUtil.fillDefaultPropertyValues(house.getLocation());
            house.setLocation(location);

            daoHouse.update(house);
            DOHouse propertyData = daoHouse.get(pid);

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
     * get house details
     *
     * @param pid
     * @return property details
     * @throws CustomException
     */
    @Override
    public DOHouse get(String pid) throws CustomException {

        daoHouse = daoFactory.getHouseDAO();
        try {

            pid = InputValidatorUtil.validateStringProperty("pid", pid);

            if (!daoHouse.isExistsById(pid)) {
                throw new DoesNotExistException("Pid does not exist. pid : " + pid);
            }
            return daoHouse.get(pid);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * delete house
     *
     * @param pid
     * @return true/false deleted or not
     * @throws CustomException
     */
    @Override
    public boolean delete(String pid) throws CustomException {

        daoHouse = daoFactory.getHouseDAO();
        try {

            pid = InputValidatorUtil.validateStringProperty("Pid", pid);

            if (!daoHouse.isExistsById(pid)) {
                throw new DoesNotExistException("Pid does not exist. Pid : " + pid);
            }
            boolean result = daoHouse.delete(pid);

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
     * get house list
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
    public ArrayList<DOHouse> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException {

        daoHouse = daoFactory.getHouseDAO();
        try {

            if (skip <= 0) {
                skip = 0;
            }
            if (limit <= 0) {
                limit = 20;
            }

            return daoHouse.list(skip, limit, filterData, orderFields, isDescending);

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
     * get house count
     *
     * @param filterData
     * @return property count
     * @throws CustomException
     */
    @Override
    public DOListCountResult count(List<DOPropertyFilter> filterData) throws CustomException {

        daoHouse = daoFactory.getHouseDAO();
        DOListCountResult countResult = new DOListCountResult();
        try {

            countResult.setCount(daoHouse.count(filterData));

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
