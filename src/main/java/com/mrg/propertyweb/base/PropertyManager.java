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
import com.mrg.propertyweb.dataaccess.IDAOFactory;
import com.mrg.propertyweb.dbmanager.IDbFactory;
import com.mrg.propertyweb.dataobject.DOListCountResult;
import java.util.ArrayList;
import java.util.List;
import com.mrg.propertyweb.dataaccess.IDAOProperty;
import com.mrg.propertyweb.dataobject.DOActivity;
import com.mrg.propertyweb.dataobject.DOAgent;
import com.mrg.propertyweb.dataobject.DOBuyer;
import com.mrg.propertyweb.dataobject.DOPredefinedDocument;
import com.mrg.propertyweb.dataobject.DOPromotion;
import com.mrg.propertyweb.dataobject.DOProperty;
import com.mrg.propertyweb.service.IPropertyManager;
import com.mrg.propertyweb.util.DataUtil;
import com.mrg.propertyweb.util.InputValidatorUtil;

/**
 *
 * @author Suranga
 */
public class PropertyManager implements IPropertyManager {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());

    IDAOFactory daoFactory;
    IDAOProperty daoProperty;

    /**
     * Constructor
     *
     * @param db
     * @since 1.0
     */
    public PropertyManager(IDbFactory db) {
        daoFactory = new Neo4jDbDAOFactory(db);
    }

    /**
     * get Apartment Unit list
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
    public ArrayList<DOProperty> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException {

        daoProperty = daoFactory.getPropertyDAO();
        try {

            if (skip <= 0) {
                skip = 0;
            }
            if (limit <= 0) {
                limit = 20;
            }

            return daoProperty.list(skip, limit, filterData, orderFields, isDescending);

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
     * get Apartment Unit count
     *
     * @param filterData
     * @return property count
     * @throws CustomException
     */
    @Override
    public DOListCountResult count(List<DOPropertyFilter> filterData) throws CustomException {

        daoProperty = daoFactory.getPropertyDAO();
        DOListCountResult countResult = new DOListCountResult();
        try {

            countResult.setCount(daoProperty.count(filterData));

            return countResult;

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
     * set property status
     *
     * @param propertyId
     * @param status
     * @return property count
     * @throws CustomException
     */
    @Override
    public DOProperty setPropertyStatus(String propertyId, String status) throws CustomException {

        daoProperty = daoFactory.getPropertyDAO();
        try {

            if (!daoProperty.isExistsById(propertyId)) {
                throw new DoesNotExistException("Pid does not exist. pid : " + propertyId);
            }

            status = InputValidatorUtil.validateStringProperty("Status", status);
            status = status.toUpperCase();

            DOProperty property = daoProperty.getProperty(propertyId);

            boolean isValid = isValidTransition(property.getStatus(), status);

            if (!isValid) {
                throw new InvalidInputException("Action not allowed in current status.");
            }

            daoProperty.setPropertyStatus(propertyId, status);
            return daoProperty.getProperty(propertyId);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    private boolean isValidTransition(String from, String to) {
        switch (from) {
            case DataUtil.STATUS_NEW:
                return to.equals(DataUtil.STATUS_PENDING);
            case DataUtil.STATUS_PENDING:
                return to.equals(DataUtil.STATUS_READY_TO_SELL) || to.equals(DataUtil.STATUS_INACTIVE);
            case DataUtil.STATUS_READY_TO_SELL:
                return to.equals(DataUtil.STATUS_INACTIVE) || to.equals(DataUtil.STATUS_SALE_CONFIRMED);
            case DataUtil.STATUS_SALE_CONFIRMED:
                return to.equals(DataUtil.STATUS_TRANSACTION_PENDING) || to.equals(DataUtil.STATUS_BUYER_DECLINED);
            case DataUtil.STATUS_TRANSACTION_PENDING:
                return to.equals(DataUtil.STATUS_BUYER_DECLINED) || to.equals(DataUtil.STATUS_TRANSACTION_COMPLETED);
            case DataUtil.STATUS_BUYER_DECLINED:
                return to.equals(DataUtil.STATUS_READY_TO_SELL);
            case DataUtil.STATUS_TRANSACTION_COMPLETED:
                return to.equals(DataUtil.STATUS_SOLD);
            case DataUtil.STATUS_INACTIVE:
            case DataUtil.STATUS_SOLD:
                return false;
            default:
                return false;
        }
    }

    /**
     * Create Promotion
     *
     * @param pid
     * @param promotion
     * @return Promotion details
     * @throws CustomException
     */
    @Override
    public DOPromotion createPromotion(String pid, DOPromotion promotion) throws CustomException {
        daoProperty = daoFactory.getPropertyDAO();
        try {
            if (promotion == null) {
                throw new InvalidInputException("Invalid input data");
            }
            pid = InputValidatorUtil.validateStringProperty("Pid", pid);

            if (!daoProperty.isExistsById(pid)) {
                throw new DoesNotExistException("Pid does not exist. pid : " + pid);
            }

            String name = InputValidatorUtil.validateStringProperty("Name", promotion.getName());
            promotion.setName(name);

            String description = InputValidatorUtil.fillDefaultPropertyValues(promotion.getDescription());
            promotion.setDescription(description);

            String promotionId = daoProperty.createPromotion(pid, promotion);

            return daoProperty.getPromotion(pid, promotionId);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * Create Predefined Document
     *
     * @param predefinedDocument
     * @return Predefined Document details
     * @throws CustomException
     */
    @Override
    public DOPredefinedDocument createPredefinedDocument(DOPredefinedDocument predefinedDocument) throws CustomException {
        daoProperty = daoFactory.getPropertyDAO();
        try {
            if (predefinedDocument == null) {
                throw new InvalidInputException("Invalid input data");
            }

            String propertyClass = InputValidatorUtil.validateStringProperty("Property Class", predefinedDocument.getPropertyClass());
            predefinedDocument.setPropertyClass(propertyClass);

            String transactionType = InputValidatorUtil.validateStringProperty("Transaction Type", predefinedDocument.getTransactionType());
            predefinedDocument.setTransactionType(transactionType);

            String name = InputValidatorUtil.fillDefaultPropertyValues(predefinedDocument.getDocumentName());
            predefinedDocument.setDocumentName(name);

            String documentType = InputValidatorUtil.validateStringProperty("Document Type", predefinedDocument.getDocumentType());
            predefinedDocument.setDocumentType(documentType);

            String description = InputValidatorUtil.fillDefaultPropertyValues(predefinedDocument.getDocumentDescription());
            predefinedDocument.setDocumentDescription(description);

            String predefinedDocumentId = daoProperty.createPredefinedDocument(predefinedDocument);

            return daoProperty.getPredefinedDocument(predefinedDocumentId);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * Update Promotion
     *
     * @param pid
     * @param promotion
     * @return Promotion details
     * @throws CustomException
     */
    @Override
    public DOPromotion updatePromotion(String pid, DOPromotion promotion) throws CustomException {

        daoProperty = daoFactory.getPropertyDAO();
        try {

            if (promotion == null) {
                throw new InvalidInputException("Invalid input data");
            }

            pid = InputValidatorUtil.validateStringProperty("Pid", pid);

            if (!daoProperty.isExistsById(pid)) {
                throw new DoesNotExistException("Pid does not exist. pid : " + pid);
            }

            String promotionId = InputValidatorUtil.validateStringProperty("promotionId", promotion.getPromotionId());
            promotion.setPromotionId(promotionId);

            if (!daoProperty.isExistsByPromotionId(pid, promotionId)) {
                throw new DoesNotExistException("promotionId does not exist. promotionId : " + promotionId);
            }

            String name = InputValidatorUtil.validateStringProperty("Name", promotion.getName());
            promotion.setName(name);

            String description = InputValidatorUtil.fillDefaultPropertyValues(promotion.getDescription());
            promotion.setDescription(description);

            daoProperty.updatePromotion(pid, promotion);

            return daoProperty.getPromotion(pid, promotionId);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * get Promotion details
     *
     * @param pid
     * @param promotionId
     * @return property details
     * @throws CustomException
     */
    @Override
    public DOPromotion getPromotion(String pid, String promotionId) throws CustomException {

        daoProperty = daoFactory.getPropertyDAO();
        try {

            pid = InputValidatorUtil.validateStringProperty("Pid", pid);

            if (!daoProperty.isExistsById(pid)) {
                throw new DoesNotExistException("Pid does not exist. pid : " + pid);
            }

            promotionId = InputValidatorUtil.validateStringProperty("promotionId", promotionId);

            if (!daoProperty.isExistsByPromotionId(pid, promotionId)) {
                throw new DoesNotExistException("promotionId does not exist. promotionId : " + promotionId);
            }

            return daoProperty.getPromotion(pid, promotionId);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * delete Promotion
     *
     * @param pid
     * @param promotionId
     * @throws CustomException
     */
    @Override
    public void deletePromotion(String pid, String promotionId) throws CustomException {

        daoProperty = daoFactory.getPropertyDAO();
        try {

            pid = InputValidatorUtil.validateStringProperty("Pid", pid);

            if (!daoProperty.isExistsById(pid)) {
                throw new DoesNotExistException("Pid does not exist. pid : " + pid);
            }

            promotionId = InputValidatorUtil.validateStringProperty("promotionId", promotionId);

            if (!daoProperty.isExistsByPromotionId(pid, promotionId)) {
                throw new DoesNotExistException("promotionId does not exist. promotionId : " + promotionId);
            }

            daoProperty.deletePromotion(pid, promotionId);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * get Promotion list
     *
     * @param pid
     * @return property list
     * @throws CustomException
     */
    @Override
    public ArrayList<DOPromotion> promotionList(String pid) throws CustomException {

        daoProperty = daoFactory.getPropertyDAO();
        try {

            pid = InputValidatorUtil.validateStringProperty("Pid", pid);

            if (!daoProperty.isExistsById(pid)) {
                throw new DoesNotExistException("Pid does not exist. pid : " + pid);
            }

            return daoProperty.promotionList(pid);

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
     * get promotion count
     *
     * @param pid
     * @return promotion count
     * @throws CustomException
     */
    @Override
    public DOListCountResult promotionCount(String pid) throws CustomException {

        daoProperty = daoFactory.getPropertyDAO();
        DOListCountResult countResult = new DOListCountResult();
        try {
            pid = InputValidatorUtil.validateStringProperty("Pid", pid);

            if (!daoProperty.isExistsById(pid)) {
                throw new DoesNotExistException("Pid does not exist. pid : " + pid);
            }
            countResult.setCount(daoProperty.promotionCount(pid));

            return countResult;

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    @Override
    public ArrayList<DOActivity> activityList(String pid, String promotionId) throws CustomException {
        daoProperty = daoFactory.getPropertyDAO();
        try {

            pid = InputValidatorUtil.validateStringProperty("Pid", pid);

            if (!daoProperty.isExistsById(pid)) {
                throw new DoesNotExistException("Pid does not exist. pid : " + pid);
            }
            promotionId = InputValidatorUtil.validateStringProperty("promotionId", promotionId);

            if (!daoProperty.isExistsByPromotionId(pid, promotionId)) {
                throw new DoesNotExistException("promotionId does not exist. promotionId : " + promotionId);
            }
            return daoProperty.activityList(pid, promotionId);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    @Override
    public DOActivity createActivity(String pid, String promotionId, DOActivity activity) throws CustomException {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public DOActivity updateActivity(String pid, String promotionId, DOActivity activity) throws CustomException {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public DOActivity getActivity(String pid, String promotionId, String activityId) throws CustomException {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void deleteActivity(String pid, String promotionId, String activityId) throws CustomException {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    /**
     * get Closest location details
     *
     * @param propertyClass
     * @param transactionType
     * @param longitude
     * @param latitude
     * @return property details
     * @throws CustomException
     */
    @Override
    public DOAgent getClosestLocation(String propertyClass, String transactionType, double longitude, double latitude) throws CustomException {

        daoProperty = daoFactory.getPropertyDAO();
        try {

            propertyClass = InputValidatorUtil.validateStringProperty("Property Class", propertyClass).toUpperCase();

            transactionType = InputValidatorUtil.validateStringProperty("Transaction Type", transactionType).toUpperCase();

            if (!propertyClass.equals(DataUtil.PROPERTY_CLASS_APARTMENT) && !propertyClass.equals(DataUtil.PROPERTY_CLASS_LAND) && !propertyClass.equals(DataUtil.PROPERTY_CLASS_HOUSE) && !propertyClass.equals(DataUtil.PROPERTY_CLASS_COMMERCIAL_PROPERTY)) {
                throw new InvalidInputException("Invalid Property Class.");
            }

            if (!transactionType.equals(DataUtil.TRANSACTION_TYPE_SELL) && !transactionType.equals(DataUtil.TRANSACTION_TYPE_RENT) && !transactionType.equals(DataUtil.TRANSACTION_TYPE_BOTH)) {
                throw new InvalidInputException("Invalid Transaction Type.");
            }

            return daoProperty.getClosestAgent(propertyClass, transactionType, longitude, latitude);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    @Override
    public ArrayList<DOBuyer> buyerList(String pid) throws CustomException {

        daoProperty = daoFactory.getPropertyDAO();
        try {

            pid = InputValidatorUtil.validateStringProperty("Pid", pid);

            if (!daoProperty.isExistsById(pid)) {
                throw new DoesNotExistException("Pid does not exist. pid : " + pid);
            }

            return daoProperty.buyerList(pid);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }
}
