/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.base;

import com.google.gson.Gson;
import com.mrg.propertyweb.dataaccess.IDAOApartmentBuyer;
import com.mrg.propertyweb.filters.DOPropertyFilter;
import com.mrg.propertyweb.exceptions.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.mrg.propertyweb.dataaccess.Neo4jDbDAOFactory;
import com.mrg.propertyweb.util.InputValidatorUtil;
import com.mrg.propertyweb.dataaccess.IDAOFactory;
import com.mrg.propertyweb.dbmanager.IDbFactory;
import com.mrg.propertyweb.service.IBuyerManager;
import com.mrg.propertyweb.dataaccess.IDAOBuyer;
import com.mrg.propertyweb.dataaccess.IDAODocument;
import com.mrg.propertyweb.dataobject.DOApartmentBuyerRequirement;
import com.mrg.propertyweb.dataobject.DOBuyer;
import com.mrg.propertyweb.dataobject.DOBuyerListItem;
import com.mrg.propertyweb.dataobject.DOBuyerRequirement;
import com.mrg.propertyweb.dataobject.DOBuyerRequirementShare;
import com.mrg.propertyweb.dataobject.DODocument;
import com.mrg.propertyweb.dataobject.DOListCountResult;
import com.mrg.propertyweb.dataobject.DOProperty;
import com.mrg.propertyweb.util.DataUtil;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Suranga
 */
public class BuyerManager implements IBuyerManager {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());

    IDAOFactory daoFactory;
    IDAOBuyer daoBuyer;
    Gson gson;

    /**
     * Constructor
     *
     * @param db
     * @since 1.0
     */
    public BuyerManager(IDbFactory db) {
        daoFactory = new Neo4jDbDAOFactory(db);
        gson = new Gson();
    }

    /**
     * Create Buyer
     *
     * @param buyer
     * @return buyer details
     * @throws CustomException
     */
    @Override
    public DOBuyer create(DOBuyer buyer) throws CustomException {

        daoBuyer = daoFactory.getBuyerDAO();
        IDAODocument daoDocument = daoFactory.getDocumentDAO();
        try {
            if (buyer == null) {
                throw new InvalidInputException("Invalid input data");
            }

            String fullName = InputValidatorUtil.validateStringProperty("Full Name", buyer.getFullName());
            buyer.setFullName(fullName);

            if (fullName.length() > 24) {
                throw new InvalidInputException("Invalid Full Name. maximum character limit : " + 24);
            }
            String mobileNumber = InputValidatorUtil.validateStringProperty("Mobile Number", buyer.getMobileNumber());
            buyer.setMobileNumber(mobileNumber);

            String whatsAppNumber = InputValidatorUtil.validateStringProperty("WhatsApp Number", buyer.getWhatsAppNumber());
            buyer.setWhatsAppNumber(whatsAppNumber);

            String email = InputValidatorUtil.validateStringProperty("Email", buyer.getEmail());
            buyer.setEmail(email);

            String address = InputValidatorUtil.validateStringProperty("Address", buyer.getAddress());
            buyer.setAddress(address);

            String city = InputValidatorUtil.validateStringProperty("City", buyer.getCity());
            buyer.setCity(city);

            String country = InputValidatorUtil.validateStringProperty("Country", buyer.getCountry());
            buyer.setCountry(country);

            String idNumber = InputValidatorUtil.fillDefaultPropertyValues(buyer.getIdNumber());
            buyer.setIdNumber(idNumber);

            if (daoBuyer.isBuyerExistsByMobileNumber(mobileNumber)) {
                throw new AlreadyExistException("MobileNumber already exist. MobileNumber : " + mobileNumber);
            }

            if (!InputValidatorUtil.isValidEmail(email)) {
                throw new InvalidInputException("Invalid Email. Email : " + email);
            }

            if (daoBuyer.isBuyerExistsByEmail(email)) {
                throw new AlreadyExistException("Email already exist. Email : " + email);
            }

            ArrayList<DODocument> documents = buyer.getDocuments();
            if (documents == null || documents.isEmpty()) {
                //throw new InvalidInputException("Invalid input data. document ids are Empty.");
            } else {
                for (DODocument document : documents) {
                    String documentId = InputValidatorUtil.validateStringProperty("Document Id", document.getDocumentId());
                    document.setDocumentId(documentId);

                    if (!daoDocument.isExistsById(documentId)) {
                        throw new DoesNotExistException("Document Id does not exist. Document Id : " + documentId);
                    }
                }
            }

            String buyerId = daoBuyer.create(buyer);

            DOBuyer buyerData = daoBuyer.get(buyerId);

            return buyerData;

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * Update Buyer
     *
     * @param buyer
     * @return buyer details
     * @throws CustomException
     */
    @Override
    public DOBuyer update(DOBuyer buyer) throws CustomException {

        daoBuyer = daoFactory.getBuyerDAO();
        IDAODocument daoDocument = daoFactory.getDocumentDAO();
        try {

            if (buyer == null) {
                throw new InvalidInputException("Invalid input data");
            }

            String buyerId = InputValidatorUtil.validateStringProperty("Buyer Id", buyer.getBuyerId());
            buyer.setBuyerId(buyerId);

            DOBuyer buyerResult = daoBuyer.get(buyerId);

            if (buyerResult == null) {
                throw new DoesNotExistException("Buyer does not exist. Buyer Id : " + buyerId);
            }

            String mobileNumber = InputValidatorUtil.fillDefaultPropertyValues(buyer.getMobileNumber());
            buyer.setMobileNumber(mobileNumber);

            String fullName = InputValidatorUtil.validateStringProperty("Full Name", buyer.getFullName());
            buyer.setFullName(fullName);

            if (fullName.length() > 24) {
                throw new InvalidInputException("Invalid Full Name. maximum character limit : " + 24);
            }

            String email = InputValidatorUtil.fillDefaultPropertyValues(buyer.getEmail());
            buyer.setEmail(email);

            if (!buyerResult.getMobileNumber().equals(mobileNumber)) {
                if (daoBuyer.isBuyerExistsByMobileNumber(mobileNumber)) {
                    throw new AlreadyExistException("MobileNumber already exist. MobileNumber : " + mobileNumber);
                }
            }

            if (!buyerResult.getEmail().equals(email)) {
                if (!InputValidatorUtil.isValidEmail(email)) {
                    throw new InvalidInputException("Invalid Email. Email : " + email);
                }

                if (daoBuyer.isBuyerExistsByEmail(email)) {
                    throw new AlreadyExistException("Email already exist. Email : " + email);
                }
            }

            String idNumber = InputValidatorUtil.fillDefaultPropertyValues(buyer.getIdNumber());
            buyer.setIdNumber(idNumber);

            ArrayList<DODocument> documents = buyer.getDocuments();
            if (documents == null || documents.isEmpty()) {
                throw new InvalidInputException("Invalid input data. document ids are Empty.");
            } else {
                for (DODocument document : documents) {
                    String documentId = InputValidatorUtil.validateStringProperty("Document Id", document.getDocumentId());
                    document.setDocumentId(documentId);

                    if (!daoDocument.isExistsById(documentId)) {
                        throw new DoesNotExistException("Document Id does not exist. Document Id : " + documentId);
                    }
                }
            }

            daoBuyer.update(buyer);
            DOBuyer buyerData = daoBuyer.get(buyerId);

            return buyerData;

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * get Buyer details
     *
     * @param buyerId
     * @return buyer details
     * @throws CustomException
     */
    @Override
    public DOBuyer get(String buyerId) throws CustomException {

        daoBuyer = daoFactory.getBuyerDAO();
        try {

            buyerId = InputValidatorUtil.validateStringProperty("Buyer Id", buyerId);

            if (!daoBuyer.isExistsById(buyerId)) {
                throw new DoesNotExistException("Buyer Id does not exist. Buyer Id : " + buyerId);
            }
            return daoBuyer.get(buyerId);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * activate Buyer
     *
     * @param buyerId
     * @return buyer details
     * @throws CustomException
     */
    @Override
    public DOBuyer activate(String buyerId) throws CustomException {

        daoBuyer = daoFactory.getBuyerDAO();
        try {

            buyerId = InputValidatorUtil.validateStringProperty("Buyer Id", buyerId);

            DOBuyer buyerResult = daoBuyer.get(buyerId);

            if (buyerResult == null) {
                throw new DoesNotExistException("Buyer does not exist. Buyer Id : " + buyerId);
            }
            if (buyerResult.getStatus().equals(DataUtil.STATUS_ACTIVE)) {
                throw new AlreadyExistException("Buyer is already active. Buyer Id : " + buyerId);
            }
            if (buyerResult.getStatus().equals(DataUtil.STATUS_DELETED)) {
                throw new DoesNotExistException("Buyer is already deleted. Buyer Id : " + buyerId);
            }

            daoBuyer.activate(buyerId);

            return daoBuyer.get(buyerId);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * deactivate Buyer
     *
     * @param buyerId
     * @return buyer details
     * @throws CustomException
     */
    @Override
    public DOBuyer deactivate(String buyerId) throws CustomException {

        daoBuyer = daoFactory.getBuyerDAO();
        try {

            buyerId = InputValidatorUtil.validateStringProperty("Buyer Id", buyerId);

            DOBuyer buyerResult = daoBuyer.get(buyerId);

            if (buyerResult == null) {
                throw new DoesNotExistException("Buyer does not exist. Buyer Id : " + buyerId);
            }
            if (buyerResult.getStatus().equals(DataUtil.STATUS_INACTIVE)) {
                throw new AlreadyExistException("Buyer is already inactive. Buyer Id : " + buyerId);
            }
            if (buyerResult.getStatus().equals(DataUtil.STATUS_DELETED)) {
                throw new DoesNotExistException("Buyer is already deleted. Buyer Id : " + buyerId);
            }

            daoBuyer.deactivate(buyerId);

            return daoBuyer.get(buyerId);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * delete buyer
     *
     * @param buyerId
     * @throws CustomException
     */
    @Override
    public void delete(String buyerId) throws CustomException {

        daoBuyer = daoFactory.getBuyerDAO();
        try {

            buyerId = InputValidatorUtil.validateStringProperty("Buyer Id", buyerId);

            if (!daoBuyer.isExistsById(buyerId)) {
                throw new DoesNotExistException("Buyer Id does not exist. Buyer Id : " + buyerId);
            }
            daoBuyer.delete(buyerId);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * get buyer list
     *
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return buyer list
     * @throws CustomException
     */
    @Override
    public ArrayList<DOBuyerListItem> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException {

        daoBuyer = daoFactory.getBuyerDAO();
        try {

            if (skip <= 0) {
                skip = 0;
            }
            if (limit <= 0) {
                limit = 20;
            }

            return daoBuyer.list(skip, limit, filterData, orderFields, isDescending);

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
     * get buyer count
     *
     * @param filterData
     * @return buyer count
     * @throws CustomException
     */
    @Override
    public DOListCountResult count(List<DOPropertyFilter> filterData) throws CustomException {

        daoBuyer = daoFactory.getBuyerDAO();
        DOListCountResult countResult = new DOListCountResult();
        try {

            countResult.setCount(daoBuyer.count(filterData));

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
     * Create Buyer Requirement
     *
     * @param buyerRequirement
     * @return buyer requirement details
     * @throws CustomException
     */
    @Override
    public JsonObject createBuyerRequirement(JsonObject buyerRequirement) throws CustomException {

        daoBuyer = daoFactory.getBuyerDAO();
        IDAOApartmentBuyer daoApartmentBuyer = daoFactory.getApartmentBuyerDAO();
        try {
            if (buyerRequirement == null) {
                throw new InvalidInputException("Invalid input data");
            }

            if (!buyerRequirement.containsKey("propertyClass")) {
                throw new InvalidInputException("Invalid Property Class.");
            }

            if (!buyerRequirement.containsKey("transactionType")) {
                throw new InvalidInputException("Invalid Transaction Type.");
            }

            String transactionType = InputValidatorUtil.validateStringProperty("Transaction Type", buyerRequirement.getString("transactionType")).toUpperCase();
            buyerRequirement.put("transactionType", transactionType);

            if (!transactionType.equals(DataUtil.TRANSACTION_TYPE_BUY) && !transactionType.equals(DataUtil.TRANSACTION_TYPE_RENT) && !transactionType.equals(DataUtil.TRANSACTION_TYPE_BOTH)) {
                throw new InvalidInputException("Invalid Transaction Type.");
            }

            String propertyClass = InputValidatorUtil.validateStringProperty("Property Class", buyerRequirement.getString("propertyClass")).toUpperCase();
            JsonObject result = new JsonObject();
            switch (propertyClass) {
                case DataUtil.PROPERTY_CLASS_APARTMENT: {
                    DOApartmentBuyerRequirement apartmentBuyerRequirement = gson.fromJson(buyerRequirement.encode(), DOApartmentBuyerRequirement.class);
                    String buyerId = InputValidatorUtil.validateStringProperty("Buyer Id", apartmentBuyerRequirement.getBuyerId());
                    if (!daoBuyer.isExistsById(buyerId)) {
                        throw new DoesNotExistException("Buyer Id does not exist. Buyer Id : " + buyerId);
                    }

                    String buyerRequirementId = daoApartmentBuyer.createBuyerRequirement(apartmentBuyerRequirement);
                    result = new JsonObject(gson.toJson(daoApartmentBuyer.getBuyerRequirement(buyerRequirementId)));
                    break;
                }
                case DataUtil.PROPERTY_CLASS_HOUSE:
                    throw new NotImplementedException();
//                    break;
                case DataUtil.PROPERTY_CLASS_LAND:
                    throw new NotImplementedException();
//                    break;
                case DataUtil.PROPERTY_CLASS_COMMERCIAL_PROPERTY:
                    throw new NotImplementedException();
//                    break;
                default:
                    throw new InvalidInputException("Invalid property class. Property Class : " + propertyClass);
            }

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
     * Update Buyer Requirement
     *
     * @param buyerRequirement
     * @return buyer requirement details
     * @throws CustomException
     */
    @Override
    public JsonObject updateBuyerRequirement(JsonObject buyerRequirement) throws CustomException {

        daoBuyer = daoFactory.getBuyerDAO();
        IDAOApartmentBuyer daoApartmentBuyer = daoFactory.getApartmentBuyerDAO();
        try {

            if (buyerRequirement == null) {
                throw new InvalidInputException("Invalid input data");
            }

            if (!buyerRequirement.containsKey("propertyClass")) {
                throw new InvalidInputException("Invalid Property Class.");
            }

            if (!buyerRequirement.containsKey("transactionType")) {
                throw new InvalidInputException("Invalid Transaction Type.");
            }

            String transactionType = InputValidatorUtil.validateStringProperty("Transaction Type", buyerRequirement.getString("transactionType")).toUpperCase();
            buyerRequirement.put("transactionType", transactionType);

            if (!transactionType.equals(DataUtil.TRANSACTION_TYPE_BUY) && !transactionType.equals(DataUtil.TRANSACTION_TYPE_RENT) && !transactionType.equals(DataUtil.TRANSACTION_TYPE_BOTH)) {
                throw new InvalidInputException("Invalid Transaction Type.");
            }

            String propertyClass = InputValidatorUtil.validateStringProperty("Property Class", buyerRequirement.getString("propertyClass")).toUpperCase();
            JsonObject result = new JsonObject();

            switch (propertyClass) {
                case DataUtil.PROPERTY_CLASS_APARTMENT: {
                    DOApartmentBuyerRequirement apartmentBuyerRequirement = gson.fromJson(buyerRequirement.encode(), DOApartmentBuyerRequirement.class);
                    String buyerId = InputValidatorUtil.validateStringProperty("Buyer Id", apartmentBuyerRequirement.getBuyerId());
                    if (!daoBuyer.isExistsById(buyerId)) {
                        throw new DoesNotExistException("Buyer Id does not exist. Buyer Id : " + buyerId);
                    }

                    String buyerRequirementId = InputValidatorUtil.validateStringProperty("Buyer Requirement Id", apartmentBuyerRequirement.getBuyerRequirementId());
                    if (!daoApartmentBuyer.isExistsByBuyerRequirementId(buyerRequirementId)) {
                        throw new DoesNotExistException("Buyer Requirement Id does not exist. Buyer Requirement Id : " + buyerRequirementId);
                    }

                    daoApartmentBuyer.updateBuyerRequirement(apartmentBuyerRequirement);
                    result = new JsonObject(gson.toJson(daoApartmentBuyer.getBuyerRequirement(buyerRequirementId)));
                    break;
                }

                case DataUtil.PROPERTY_CLASS_HOUSE:
                    throw new NotImplementedException();
//                    break;
                case DataUtil.PROPERTY_CLASS_LAND:
                    throw new NotImplementedException();
//                    break;
                case DataUtil.PROPERTY_CLASS_COMMERCIAL_PROPERTY:
                    throw new NotImplementedException();
//                    break;
                default:
                    throw new InvalidInputException("Invalid property class. Property Class : " + propertyClass);
            }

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
     * get Buyer Requirement details
     *
     * @param buyerId
     * @param buyerRequirementId
     * @param propertyClass
     * @return buyer details
     * @throws CustomException
     */
    @Override
    public JsonObject getBuyerRequirement(String buyerId, String buyerRequirementId, String propertyClass) throws CustomException {

        daoBuyer = daoFactory.getBuyerDAO();
        IDAOApartmentBuyer daoApartmentBuyer = daoFactory.getApartmentBuyerDAO();
        try {

            buyerId = InputValidatorUtil.validateStringProperty("Buyer Id", buyerId);

            buyerRequirementId = InputValidatorUtil.validateStringProperty("Buyer Requirement Id", buyerRequirementId);

            if (!daoBuyer.isExistsById(buyerId)) {
                throw new DoesNotExistException("Buyer Id does not exist. Buyer Id : " + buyerId);
            }

            propertyClass = InputValidatorUtil.validateStringProperty("Property Class", propertyClass).toUpperCase();

            JsonObject result = new JsonObject();
            switch (propertyClass) {
                case DataUtil.PROPERTY_CLASS_APARTMENT: {
                    result = new JsonObject(gson.toJson(daoApartmentBuyer.getBuyerRequirement(buyerRequirementId)));
                    break;
                }
                case DataUtil.PROPERTY_CLASS_HOUSE:
                    throw new NotImplementedException();
//                    break;
                case DataUtil.PROPERTY_CLASS_LAND:
                    throw new NotImplementedException();
//                    break;
                case DataUtil.PROPERTY_CLASS_COMMERCIAL_PROPERTY:
                    throw new NotImplementedException();
//                    break;
                default:
                    throw new InvalidInputException("Invalid property class. Property Class : " + propertyClass);
            }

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
     * delete buyer requirement
     *
     * @param buyerRequirementId
     * @param propertyClass
     * @throws CustomException
     */
    @Override
    public void deleteBuyerRequirement(String buyerId, String buyerRequirementId, String propertyClass) throws CustomException {

        daoBuyer = daoFactory.getBuyerDAO();
        IDAOApartmentBuyer daoApartmentBuyer = daoFactory.getApartmentBuyerDAO();
        try {

            buyerId = InputValidatorUtil.validateStringProperty("Buyer Id", buyerId);

            buyerRequirementId = InputValidatorUtil.validateStringProperty("Buyer Requirement Id", buyerRequirementId);

            if (!daoBuyer.isExistsById(buyerId)) {
                throw new DoesNotExistException("Buyer Id does not exist. Buyer Id : " + buyerId);
            }

            propertyClass = InputValidatorUtil.validateStringProperty("Property Class", propertyClass).toUpperCase();

            switch (propertyClass) {
                case DataUtil.PROPERTY_CLASS_APARTMENT: {
                    daoApartmentBuyer.deleteBuyerRequirement(buyerRequirementId);
                    break;
                }
                case DataUtil.PROPERTY_CLASS_HOUSE:
                    throw new NotImplementedException();
//                    break;
                case DataUtil.PROPERTY_CLASS_LAND:
                    throw new NotImplementedException();
//                    break;
                case DataUtil.PROPERTY_CLASS_COMMERCIAL_PROPERTY:
                    throw new NotImplementedException();
//                    break;
                default:
                    throw new InvalidInputException("Invalid property class. Property Class : " + propertyClass);
            }

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * get buyer requirement list
     *
     * @param buyerId
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return buyer requirement list
     * @throws CustomException
     */
    @Override
    public ArrayList<DOBuyerRequirement> buyerRequirementList(String buyerId, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException {

        daoBuyer = daoFactory.getBuyerDAO();
        try {

            return daoBuyer.buyerRequirementList(buyerId, filterData, orderFields, isDescending);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    @Override
    public JsonArray buyerRequirementMatchList(String buyerId, String buyerRequirementId, String propertyClass) throws CustomException {
        daoBuyer = daoFactory.getBuyerDAO();
        IDAOApartmentBuyer daoApartmentBuyer = daoFactory.getApartmentBuyerDAO();
        try {

            buyerId = InputValidatorUtil.validateStringProperty("Buyer Id", buyerId);

            buyerRequirementId = InputValidatorUtil.validateStringProperty("Buyer Requirement Id", buyerRequirementId);

            if (!daoBuyer.isExistsById(buyerId)) {
                throw new DoesNotExistException("Buyer Id does not exist. Buyer Id : " + buyerId);
            }

            propertyClass = InputValidatorUtil.validateStringProperty("Property Class", propertyClass).toUpperCase();

            JsonArray result = new JsonArray();
            switch (propertyClass) {
                case DataUtil.PROPERTY_CLASS_APARTMENT: {
                    DOApartmentBuyerRequirement apartmentBuyerRequirement = daoApartmentBuyer.getBuyerRequirement(buyerRequirementId);
                    result = new JsonArray(gson.toJson(daoApartmentBuyer.buyerRequirementMatchList(apartmentBuyerRequirement)));
                    break;
                }
                case DataUtil.PROPERTY_CLASS_HOUSE:
                    throw new NotImplementedException();
//                    break;
                case DataUtil.PROPERTY_CLASS_LAND:
                    throw new NotImplementedException();
//                    break;
                case DataUtil.PROPERTY_CLASS_COMMERCIAL_PROPERTY:
                    throw new NotImplementedException();
//                    break;
                default:
                    throw new InvalidInputException("Invalid property class. Property Class : " + propertyClass);
            }

            return result;

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }

    }

    @Override
    public JsonArray buyerRequirementShareList(String buyerRequirementId) throws CustomException {
        daoBuyer = daoFactory.getBuyerDAO();
        IDAOApartmentBuyer daoApartmentBuyer = daoFactory.getApartmentBuyerDAO();
        try {

            buyerRequirementId = InputValidatorUtil.validateStringProperty("Buyer Requirement Id", buyerRequirementId);

            DOBuyerRequirement buyerRequirement = daoBuyer.getBuyerRequirement(buyerRequirementId);
            if (buyerRequirement == null) {
                throw new DoesNotExistException("Buyer Requirement Id does not exist. Buyer Requirement Id : " + buyerRequirementId);
            }
            JsonArray result = new JsonArray();
            switch (buyerRequirement.getPropertyClass()) {
                case DataUtil.PROPERTY_CLASS_APARTMENT: {
                    DOApartmentBuyerRequirement apartmentBuyerRequirement = daoApartmentBuyer.getBuyerRequirement(buyerRequirementId);
                    result = new JsonArray(gson.toJson(daoApartmentBuyer.buyerRequirementMatchList(apartmentBuyerRequirement)));
                    break;
                }
                case DataUtil.PROPERTY_CLASS_HOUSE:
                    throw new NotImplementedException();
//                    break;
                case DataUtil.PROPERTY_CLASS_LAND:
                    throw new NotImplementedException();
//                    break;
                case DataUtil.PROPERTY_CLASS_COMMERCIAL_PROPERTY:
                    throw new NotImplementedException();
//                    break;
                default:
                    throw new InvalidInputException("Invalid property class. Property Class : " + buyerRequirement.getPropertyClass());
            }

            return result;

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    @Override
    public void buyerRequirementShare(String buyerRequirementId, DOBuyerRequirementShare buyerRequirementShare) throws CustomException {
        daoBuyer = daoFactory.getBuyerDAO();

        try {

            buyerRequirementId = InputValidatorUtil.validateStringProperty("Buyer Requirement Id", buyerRequirementId);

            DOBuyerRequirement buyerRequirement = daoBuyer.getBuyerRequirement(buyerRequirementId);
            if (buyerRequirement == null) {
                throw new DoesNotExistException("Buyer Requirement Id does not exist. Buyer Requirement Id : " + buyerRequirementId);
            }

            if (buyerRequirementShare == null) {
                throw new InvalidInputException("Invalid input data");
            }

            if (buyerRequirementShare.getProperties().isEmpty()) {
                throw new InvalidInputException("Invalid input data");
            }

            ArrayList<String> propertyIds = new ArrayList<>();
            for (DOProperty property : buyerRequirementShare.getProperties()) {
                if (!daoBuyer.isShare(buyerRequirementId, property.getPid())) {
                    propertyIds.add(property.getPid());
                }
            }

            if (!propertyIds.isEmpty()) {
                daoBuyer.share(buyerRequirementId, propertyIds);
            }

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    @Override
    public void buyerRequirementShareInterest(String buyerRequirementId, String pid, boolean interest) throws CustomException {
        daoBuyer = daoFactory.getBuyerDAO();
        try {

            buyerRequirementId = InputValidatorUtil.validateStringProperty("Buyer Requirement Id", buyerRequirementId);

            DOBuyerRequirement buyerRequirement = daoBuyer.getBuyerRequirement(buyerRequirementId);
            if (buyerRequirement == null) {
                throw new DoesNotExistException("Buyer Requirement Id does not exist. Buyer Requirement Id : " + buyerRequirementId);
            }

            if (!daoBuyer.isShare(buyerRequirementId, pid)) {
                throw new InvalidInputException("Invalid input data");
            }

            daoBuyer.shareInterest(buyerRequirementId, pid, interest);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

}
