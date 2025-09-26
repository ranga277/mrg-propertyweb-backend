/*
 * To change this license header, choose License Headers in ApartmentProject Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.base;

import com.google.gson.JsonObject;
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
                case "HOUSE_LIVING_AND_COMMON_AREAS":
                case "HOUSE_BEDROOMS_AND_BATHROOMS":
                case "HOUSE_KITCHEN_AND_DINING":
                case "HOUSE_LAUNDRY_AND_STORAGE":
                case "HOUSE_STAFF_AND_SERVICE_QUARTERS":
                case "HOUSE_SECURITY_AND_SAFETY":
                case "HOUSE_UTILITY_AND_TECHNOLOGY":
                case "HOUSE_ADDITIONAL_FEATURES":
                case "PROMOTION_PAPER_NAMES":
                case "PROMOTION_PAPER_ADSIZES":
                case "PROMOTION_SITE_NAMES":
                case "PROMOTION_WEB_ADSIZES":
                case "PROMOTION_PLATFORM_NAMES":
                case "PROMOTION_SOCIAL_MEDIA_ADSIZES":
                case "PROMOTION_ONSITE_BANNER_ADSIZES":
                case "PROMOTION_ONSITE_HOARDING_ADSIZES":
                case "PROMOTION_BROCHURE_ADSIZES":
                case "PROMOTION_ONSITE_SIGN_BOARD_ADSIZES":
                case "LAND_BOUNDARIES":
                case "LAND_UTILITIES_AND_INFRASTRUCTURE":
                case "INVENTORY_LOCATION":
                case "PROMOTION_SOCIAL_MEDIA_DEMOGRAPHICS":
                case "PROMOTION_BROCHURE_TARGET_AUDIENCE":
                case "PROMOTION_EFLYER_CARRIER":
                case "PROMOTION_WEB_PROMOTION_ADSIZES":
                case "PROMOTION_WEB_PROMOTION_SITE_NAMES":
                case "HOUSE_ADDITIONAL_DOCUMENTS":
                case "LAND_ADDITIONAL_DOCUMENTS":
                case "APARTMENT_ADDITIONAL_DOCUMENTS":
                case "CA_TYPE_LIST":
                case "SIGNED_CA_TYPE_LIST":
                case "TASK_LABELS":
                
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
                case "HOUSE_LIVING_AND_COMMON_AREAS":
                case "HOUSE_BEDROOMS_AND_BATHROOMS":
                case "HOUSE_KITCHEN_AND_DINING":
                case "HOUSE_LAUNDRY_AND_STORAGE":
                case "HOUSE_STAFF_AND_SERVICE_QUARTERS":
                case "HOUSE_SECURITY_AND_SAFETY":
                case "HOUSE_UTILITY_AND_TECHNOLOGY":
                case "HOUSE_ADDITIONAL_FEATURES":
                case "PROMOTION_PAPER_NAMES":
                case "PROMOTION_PAPER_ADSIZES":
                case "PROMOTION_SITE_NAMES":
                case "PROMOTION_WEB_ADSIZES":
                case "PROMOTION_PLATFORM_NAMES":
                case "PROMOTION_SOCIAL_MEDIA_ADSIZES":
                case "PROMOTION_ONSITE_BANNER_ADSIZES":
                case "PROMOTION_ONSITE_HOARDING_ADSIZES":
                case "PROMOTION_BROCHURE_ADSIZES":
                case "PROMOTION_ONSITE_SIGN_BOARD_ADSIZES":
                case "HOUSE_OUTDOOR_AND_INFRASTRUCTURE":
                case "LAND_BOUNDARIES":
                case "LAND_UTILITIES_AND_INFRASTRUCTURE":
                case "AGREEMENT_TEMPLATE":
                case "PROPERTY_SELECTION_CRITERIA_DOC":
                case "DATA_VERIFICATION_PROCESS_DOC":
                case "COMPANY_INTRODUCTION_CRITERIA_DOC":
                case "INVENTORY_LOCATION":
                case "AGREEMENT_CLAUSE":
                case "PROMOTION_SOCIAL_MEDIA_DEMOGRAPHICS":
                case "PROMOTION_BROCHURE_TARGET_AUDIENCE":
                case "PROMOTION_EFLYER_CARRIER":
                case "INVENTORY_INFORMATION_DOC":
                case "USER_GUIDE_DOC":
                case "LEASE_AGREEMENT_APPOINTMENT_TEMPLATE":
                case "OFFER_SHEET_EMAIL_BODY":
                case "POST_TRANSACTION_FOLLOW_UP_EMAIL_TEMPLATE":
                case "COMMERCIAL_LEASE_AGREEMENT_CLAUSE_SECTION_ONE":
                case "COMMERCIAL_LEASE_AGREEMENT_CLAUSE_SECTION_TWO":
                case "COMMERCIAL_LEASE_AGREEMENT_CLAUSE_SECTION_THREE":
                case "RESIDENTIAL_LEASE_AGREEMENT_CLAUSE_SECTION_ONE":
                case "RESIDENTIAL_LEASE_AGREEMENT_CLAUSE_SECTION_TWO":
                case "RESIDENTIAL_LEASE_AGREEMENT_CLAUSE_SECTION_THREE":
                case "PROMOTION_WEB_PROMOTION_ADSIZES":
                case "PROMOTION_WEB_PROMOTION_SITE_NAMES":
                case "INVOICE_DOCUMENT":
                case "COMMISSION_AGREEMENT_PROTOCOL":
                case "RENTAL_CA_WITHIN_THE_AREA":
                case "RENTAL_CA_OUTSTATION":
                case "SELL_CA_WITHIN_THE_AREA":
                case "SELL_CA_OUTSTATION":
                case "SELL_POST_TRANSACTION_FOLLOW_UP_EMAIL_TEMPLATE":
                case "SELL_COMMERCIAL_LEASE_AGREEMENT_CLAUSE_SECTION_ONE":
                case "SELL_COMMERCIAL_LEASE_AGREEMENT_CLAUSE_SECTION_TWO":
                case "SELL_COMMERCIAL_LEASE_AGREEMENT_CLAUSE_SECTION_THREE":
                case "SELL_RESIDENTIAL_LEASE_AGREEMENT_CLAUSE_SECTION_ONE":
                case "SELL_RESIDENTIAL_LEASE_AGREEMENT_CLAUSE_SECTION_TWO":
                case "SELL_RESIDENTIAL_LEASE_AGREEMENT_CLAUSE_SECTION_THREE":
                case "HOUSE_ADDITIONAL_DOCUMENTS":
                case "LAND_ADDITIONAL_DOCUMENTS":
                case "APARTMENT_ADDITIONAL_DOCUMENTS":
                case "CA_TYPE_LIST":
                case "SIGNED_CA_TYPE_LIST":
                case "TASK_LABELS":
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

    @Override
    public JsonObject objectCreate(String type, JsonObject data) throws CustomException {
        daoCommon = daoFactory.getCommonDAO();
        try {
            type = InputValidatorUtil.validateStringProperty("Type", type);

            switch (type) {
                case "HOUSE_OUTDOOR_AND_INFRASTRUCTURE":
                case "AGREEMENT_TEMPLATE":
                case "PROPERTY_SELECTION_CRITERIA_DOC":
                case "DATA_VERIFICATION_PROCESS_DOC":
                case "COMPANY_INTRODUCTION_CRITERIA_DOC":
                case "AGREEMENT_CLAUSE":
                case "INVENTORY_INFORMATION_DOC":
                case "USER_GUIDE_DOC":
                case "LEASE_AGREEMENT_APPOINTMENT_TEMPLATE":
                case "OFFER_SHEET_EMAIL_BODY":
                case "POST_TRANSACTION_FOLLOW_UP_EMAIL_TEMPLATE":
                case "COMMERCIAL_LEASE_AGREEMENT_CLAUSE_SECTION_ONE":
                case "COMMERCIAL_LEASE_AGREEMENT_CLAUSE_SECTION_TWO":
                case "COMMERCIAL_LEASE_AGREEMENT_CLAUSE_SECTION_THREE":
                case "RESIDENTIAL_LEASE_AGREEMENT_CLAUSE_SECTION_ONE":
                case "RESIDENTIAL_LEASE_AGREEMENT_CLAUSE_SECTION_TWO":
                case "RESIDENTIAL_LEASE_AGREEMENT_CLAUSE_SECTION_THREE":
                case "INVOICE_DOCUMENT":
                case "COMMISSION_AGREEMENT_PROTOCOL":
                case "RENTAL_CA_WITHIN_THE_AREA":
                case "RENTAL_CA_OUTSTATION":
                case "SELL_CA_WITHIN_THE_AREA":
                case "SELL_CA_OUTSTATION":
                case "SELL_POST_TRANSACTION_FOLLOW_UP_EMAIL_TEMPLATE":
                case "SELL_COMMERCIAL_LEASE_AGREEMENT_CLAUSE_SECTION_ONE":
                case "SELL_COMMERCIAL_LEASE_AGREEMENT_CLAUSE_SECTION_TWO":
                case "SELL_COMMERCIAL_LEASE_AGREEMENT_CLAUSE_SECTION_THREE":
                case "SELL_RESIDENTIAL_LEASE_AGREEMENT_CLAUSE_SECTION_ONE":
                case "SELL_RESIDENTIAL_LEASE_AGREEMENT_CLAUSE_SECTION_TWO":
                case "SELL_RESIDENTIAL_LEASE_AGREEMENT_CLAUSE_SECTION_THREE":
                    break;
                default:
                    throw new InvalidInputException("Invalid type . type : " + type);

            }

            String name = InputValidatorUtil.validateStringProperty("Name", data.get("name").getAsString());
            type = type.toLowerCase();

            if (daoCommon.isExists(type, name)) {
                throw new AlreadyExistException("Already Exist. Name : " + name);
            }
            daoCommon.objectCreate(type, name, data);

            return data;

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    @Override
    public JsonObject objectUpdate(String type, JsonObject data) throws CustomException {
        daoCommon = daoFactory.getCommonDAO();
        try {
            type = InputValidatorUtil.validateStringProperty("Type", type);

            switch (type) {
                case "HOUSE_OUTDOOR_AND_INFRASTRUCTURE":
                case "AGREEMENT_TEMPLATE":
                case "PROPERTY_SELECTION_CRITERIA_DOC":
                case "DATA_VERIFICATION_PROCESS_DOC":
                case "COMPANY_INTRODUCTION_CRITERIA_DOC":
                case "AGREEMENT_CLAUSE":
                case "INVENTORY_INFORMATION_DOC":
                case "USER_GUIDE_DOC":
                case "LEASE_AGREEMENT_APPOINTMENT_TEMPLATE":
                case "OFFER_SHEET_EMAIL_BODY":
                case "POST_TRANSACTION_FOLLOW_UP_EMAIL_TEMPLATE":
                case "COMMERCIAL_LEASE_AGREEMENT_CLAUSE_SECTION_ONE":
                case "COMMERCIAL_LEASE_AGREEMENT_CLAUSE_SECTION_TWO":
                case "COMMERCIAL_LEASE_AGREEMENT_CLAUSE_SECTION_THREE":
                case "RESIDENTIAL_LEASE_AGREEMENT_CLAUSE_SECTION_ONE":
                case "RESIDENTIAL_LEASE_AGREEMENT_CLAUSE_SECTION_TWO":
                case "RESIDENTIAL_LEASE_AGREEMENT_CLAUSE_SECTION_THREE":
                case "INVOICE_DOCUMENT":
                case "COMMISSION_AGREEMENT_PROTOCOL":
                case "RENTAL_CA_WITHIN_THE_AREA":
                case "RENTAL_CA_OUTSTATION":
                case "SELL_CA_WITHIN_THE_AREA":
                case "SELL_CA_OUTSTATION":
                case "SELL_POST_TRANSACTION_FOLLOW_UP_EMAIL_TEMPLATE":
                case "SELL_COMMERCIAL_LEASE_AGREEMENT_CLAUSE_SECTION_ONE":
                case "SELL_COMMERCIAL_LEASE_AGREEMENT_CLAUSE_SECTION_TWO":
                case "SELL_COMMERCIAL_LEASE_AGREEMENT_CLAUSE_SECTION_THREE":
                case "SELL_RESIDENTIAL_LEASE_AGREEMENT_CLAUSE_SECTION_ONE":
                case "SELL_RESIDENTIAL_LEASE_AGREEMENT_CLAUSE_SECTION_TWO":
                case "SELL_RESIDENTIAL_LEASE_AGREEMENT_CLAUSE_SECTION_THREE":
                    break;
                default:
                    throw new InvalidInputException("Invalid type . type : " + type);

            }

            String name = InputValidatorUtil.validateStringProperty("Name", data.get("name").getAsString());
            type = type.toLowerCase();

            if (!daoCommon.isExists(type, name)) {
                throw new DoesNotExistException("Does Not Exist. Name : " + name);
            }

            daoCommon.objectUpdate(type, name, data);

            return data;

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    @Override
    public ArrayList<JsonObject> objectList(String type) throws CustomException {
        daoCommon = daoFactory.getCommonDAO();
        try {
            type = InputValidatorUtil.validateStringProperty("Type", type);

            type = type.toLowerCase();

            return daoCommon.objectList(type);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    @Override
    public JsonObject objectDetail(String type, String name) throws CustomException {
        daoCommon = daoFactory.getCommonDAO();
        try {
            type = InputValidatorUtil.validateStringProperty("Type", type);
            switch (type) {
                case "HOUSE_OUTDOOR_AND_INFRASTRUCTURE":
                case "AGREEMENT_TEMPLATE":
                case "PROPERTY_SELECTION_CRITERIA_DOC":
                case "DATA_VERIFICATION_PROCESS_DOC":
                case "COMPANY_INTRODUCTION_CRITERIA_DOC":
                case "AGREEMENT_CLAUSE":
                case "INVENTORY_INFORMATION_DOC":
                case "USER_GUIDE_DOC":
                case "LEASE_AGREEMENT_APPOINTMENT_TEMPLATE":
                case "OFFER_SHEET_EMAIL_BODY":
                case "POST_TRANSACTION_FOLLOW_UP_EMAIL_TEMPLATE":
                case "COMMERCIAL_LEASE_AGREEMENT_CLAUSE_SECTION_ONE":
                case "COMMERCIAL_LEASE_AGREEMENT_CLAUSE_SECTION_TWO":
                case "COMMERCIAL_LEASE_AGREEMENT_CLAUSE_SECTION_THREE":
                case "RESIDENTIAL_LEASE_AGREEMENT_CLAUSE_SECTION_ONE":
                case "RESIDENTIAL_LEASE_AGREEMENT_CLAUSE_SECTION_TWO":
                case "RESIDENTIAL_LEASE_AGREEMENT_CLAUSE_SECTION_THREE":
                case "INVOICE_DOCUMENT":
                case "COMMISSION_AGREEMENT_PROTOCOL":
                case "RENTAL_CA_WITHIN_THE_AREA":
                case "RENTAL_CA_OUTSTATION":
                case "SELL_CA_WITHIN_THE_AREA":
                case "SELL_CA_OUTSTATION":
                case "SELL_POST_TRANSACTION_FOLLOW_UP_EMAIL_TEMPLATE":
                case "SELL_COMMERCIAL_LEASE_AGREEMENT_CLAUSE_SECTION_ONE":
                case "SELL_COMMERCIAL_LEASE_AGREEMENT_CLAUSE_SECTION_TWO":
                case "SELL_COMMERCIAL_LEASE_AGREEMENT_CLAUSE_SECTION_THREE":
                case "SELL_RESIDENTIAL_LEASE_AGREEMENT_CLAUSE_SECTION_ONE":
                case "SELL_RESIDENTIAL_LEASE_AGREEMENT_CLAUSE_SECTION_TWO":
                case "SELL_RESIDENTIAL_LEASE_AGREEMENT_CLAUSE_SECTION_THREE":
                    break;
                default:
                    throw new InvalidInputException("Invalid type . type : " + type);

            }
            name = InputValidatorUtil.validateStringProperty("Name", name);

            type = type.toLowerCase();

            if (!daoCommon.isExists(type, name)) {
                throw new DoesNotExistException("Does Not Exist. Name : " + name);
            }
            return daoCommon.objectDetail(type, name);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

}
