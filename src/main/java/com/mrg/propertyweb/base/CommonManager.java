/*
 * To change this license header, choose License Headers in ApartmentProject Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.base;

import com.mrg.propertyweb.exceptions.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.mrg.propertyweb.dataaccess.Neo4jDbDAOFactory;
import com.mrg.propertyweb.util.InputValidatorUtil;
import com.mrg.propertyweb.dataaccess.IDAOFactory;
import com.mrg.propertyweb.dbmanager.IDbFactory;
import java.util.ArrayList;
import com.mrg.propertyweb.dataaccess.IDAOCommon;
import com.mrg.propertyweb.service.ICommonManager;

/**
 *
 * @author Suranga
 */
public class CommonManager implements ICommonManager {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());

    IDAOFactory daoFactory;
    IDAOCommon daoCommon;

    /**
     * Constructor
     *
     * @param db
     * @since 1.0
     */
    public CommonManager(IDbFactory db) {
        daoFactory = new Neo4jDbDAOFactory(db);
    }

    @Override
    public String create(String type, String name) throws CustomException {
        daoCommon = daoFactory.getCommonDAO();
        try {
            type = InputValidatorUtil.validateStringProperty("Type", type);

            switch (type) {
                case "APARTMENT_PROJECT_COMMON_FACILITIES":
                case "APARTMENT_PROJECT_RECREATIONAL_FACILITIES":
                case "SELLER_CONTACT_SOURCE":
                case "HOUSE_INDOOR_FEATURES":
                case "HOUSE_OTHER_AMENITIES":
                case "HOUSE_SPORTING_AND_RECREATIONAL":
                case "HOUSE_ADDRESS_TOWNS":
                    break;
                default:
                    throw new InvalidInputException("Invalid type . type : " + type);

            }

            name = InputValidatorUtil.validateStringProperty("Name", name);

            type = type.toLowerCase();

            if (daoCommon.isExists(type, name)) {
                throw new AlreadyExistException("Already Exist. Name : " + name);
            }
            daoCommon.create(type, name);

            return name;

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }

    }

    @Override
    public ArrayList<String> list(String type) throws CustomException {
        daoCommon = daoFactory.getCommonDAO();
        try {
            type = InputValidatorUtil.validateStringProperty("Type", type);

            type = type.toLowerCase();

            return daoCommon.list(type);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    @Override
    public void delete(String type, String name) throws CustomException {
        daoCommon = daoFactory.getCommonDAO();
        try {
            type = InputValidatorUtil.validateStringProperty("Type", type);
            switch (type) {
                case "APARTMENT_PROJECT_COMMON_FACILITIES":
                case "APARTMENT_PROJECT_RECREATIONAL_FACILITIES":
                case "SELLER_CONTACT_SOURCE":
                case "HOUSE_INDOOR_FEATURES":
                case "HOUSE_OTHER_AMENITIES":
                case "HOUSE_SPORTING_AND_RECREATIONAL":
                case "HOUSE_ADDRESS_TOWNS":
                    break;
                default:
                    throw new InvalidInputException("Invalid type . type : " + type);

            }
            name = InputValidatorUtil.validateStringProperty("Name", name);

            type = type.toLowerCase();

            if (!daoCommon.isExists(type, name)) {
                throw new DoesNotExistException("Does Not Exist. Name : " + name);
            }
            daoCommon.delete(type, name);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

}
