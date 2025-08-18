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
import com.mrg.propertyweb.dataaccess.IDAOHouseBuyer;
import com.mrg.propertyweb.dataaccess.IDAOLandBuyer;
import com.mrg.propertyweb.dataobject.DOApartmentBuyerRequirement;
import com.mrg.propertyweb.dataobject.DOBuyer;
import com.mrg.propertyweb.dataobject.DOBuyerListItem;
import com.mrg.propertyweb.dataobject.DOBuyerRequirement;
import com.mrg.propertyweb.dataobject.DOBuyerRequirementShare;
import com.mrg.propertyweb.dataobject.DODocument;
import com.mrg.propertyweb.dataobject.DOHouseBuyerRequirement;
import com.mrg.propertyweb.dataobject.DOLandBuyerRequirement;
import com.mrg.propertyweb.dataobject.DOListCountResult;
import com.mrg.propertyweb.dataobject.DOProperty;
import com.mrg.propertyweb.dataobject.DOStatus;
import com.mrg.propertyweb.dataobject.DOStatusDetail;
import com.mrg.propertyweb.util.DataUtil;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 *
 * @author Suranga
 */
public class BuyerManager implements IBuyerManager {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());

    private static final Map<String, Set<String>> STATE_TRANSITIONS = new HashMap<>();

    static {
        STATE_TRANSITIONS.put(DataUtil.STATUS_REGISTERED, Set.of(DataUtil.STATUS_ACTIVE));
        STATE_TRANSITIONS.put(DataUtil.STATUS_ACTIVE, Set.of(DataUtil.STATUS_BUYER_ENGAGED, DataUtil.STATUS_INACTIVE));
        STATE_TRANSITIONS.put(DataUtil.STATUS_BUYER_ENGAGED, Set.of(DataUtil.STATUS_INACTIVE));
        STATE_TRANSITIONS.put(DataUtil.STATUS_INACTIVE, Set.of(DataUtil.STATUS_ACTIVE));
//      STATE_TRANSITIONS.put(DataUtil.STATUS_COMPLETED, Set.of());
    }

    private static final Map<String, String> STATUS_NAMES;

    static {
        Map<String, String> statusNames = new HashMap<>();
        statusNames.put(DataUtil.STATUS_REGISTERED, "Registered");
        statusNames.put(DataUtil.STATUS_ACTIVE, "Active");
        statusNames.put(DataUtil.STATUS_INACTIVE, "Inactive");
        statusNames.put(DataUtil.STATUS_BUYER_ENGAGED, "Buyer Engaged");
        STATUS_NAMES = Collections.unmodifiableMap(statusNames);
    }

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

            String mobileNumber = InputValidatorUtil.validateStringProperty("Mobile Number", buyer.getMobileNumber());
            buyer.setMobileNumber(mobileNumber);

            //String whatsAppNumber = InputValidatorUtil.validateStringProperty("WhatsApp Number", buyer.getWhatsAppNumber());
            //buyer.setWhatsAppNumber(whatsAppNumber);
//            if (buyer.getEmails() != null && !buyer.getEmails().isEmpty()) {
//                for (String email : buyer.getEmails()) {
//                    if (!InputValidatorUtil.isValidEmail(email)) {
//                        throw new InvalidInputException("Invalid Email. Email : " + email);
//                    }
//                }
//            }
            String address = InputValidatorUtil.fillDefaultPropertyValues(buyer.getAddress());
            buyer.setAddress(address);

            String city = InputValidatorUtil.fillDefaultPropertyValues(buyer.getCity());
            buyer.setCity(city);

            String country = InputValidatorUtil.fillDefaultPropertyValues(buyer.getCountry());
            buyer.setCountry(country);

            String idNumber = InputValidatorUtil.fillDefaultPropertyValues(buyer.getIdNumber());
            buyer.setIdNumber(idNumber);

            String idType = InputValidatorUtil.fillDefaultPropertyValues(buyer.getIdType());
            buyer.setIdType(idType);

            if (buyer.getOverseasNumber() == null) {
                buyer.setOverseasNumber(new com.google.gson.JsonObject());
            }

            if (daoBuyer.isBuyerExistsByMobileNumber(mobileNumber)) {
                throw new AlreadyExistException("MobileNumber already exist. MobileNumber : " + mobileNumber);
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

//            if (buyer.getEmails() != null && !buyer.getEmails().isEmpty()) {
//                for (String email : buyer.getEmails()) {
//                    if (!InputValidatorUtil.isValidEmail(email)) {
//                        throw new InvalidInputException("Invalid Email. Email : " + email);
//                    }
//                }
//            }
            String address = InputValidatorUtil.fillDefaultPropertyValues(buyer.getAddress());
            buyer.setAddress(address);

            String city = InputValidatorUtil.fillDefaultPropertyValues(buyer.getCity());
            buyer.setCity(city);

            String country = InputValidatorUtil.fillDefaultPropertyValues(buyer.getCountry());
            buyer.setCountry(country);

            if (!buyerResult.getMobileNumber().equals(mobileNumber)) {
                if (daoBuyer.isBuyerExistsByMobileNumber(mobileNumber)) {
                    throw new AlreadyExistException("MobileNumber already exist. MobileNumber : " + mobileNumber);
                }
            }

            String idNumber = InputValidatorUtil.fillDefaultPropertyValues(buyer.getIdNumber());
            buyer.setIdNumber(idNumber);

            String idType = InputValidatorUtil.fillDefaultPropertyValues(buyer.getIdType());
            buyer.setIdType(idType);

            if (buyer.getOverseasNumber() == null) {
                buyer.setOverseasNumber(new com.google.gson.JsonObject());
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
     * Buyer set status
     *
     * @param buyerId
     * @param status
     * @throws CustomException
     */
    @Override
    public void setStatus(String buyerId, String status) throws CustomException {

        daoBuyer = daoFactory.getBuyerDAO();
        try {

            buyerId = InputValidatorUtil.validateStringProperty("Buyer Id", buyerId);

            if (!daoBuyer.isExistsById(buyerId)) {
                throw new DoesNotExistException("Buyer does not exist. Buyer Id : " + buyerId);
            }

            status = InputValidatorUtil.validateStringProperty("Status", status);
            status = status.toUpperCase();

            DOBuyer buyer = daoBuyer.get(buyerId);

            boolean isValid = isValidTransition(buyer.getStatus(), status);

            if (!isValid) {
                throw new InvalidInputException("Action not allowed in current status.");
            }

            daoBuyer.setStatus(buyerId, status);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    @Override
    public DOStatusDetail getStatus(String buyerId) throws CustomException {
        daoBuyer = daoFactory.getBuyerDAO();
        DOStatusDetail statusDetail = new DOStatusDetail();
        try {

            buyerId = InputValidatorUtil.validateStringProperty("Buyer Id", buyerId);

            if (!daoBuyer.isExistsById(buyerId)) {
                throw new DoesNotExistException("Buyer Id does not exist. Buyer Id : " + buyerId);
            }
            String buyerStatus = daoBuyer.getStatus(buyerId);

            if (buyerStatus != null) {
                statusDetail = getStatusDetail(buyerStatus);
            }

            return statusDetail;

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    private boolean isValidTransition(String from, String to) {
        return STATE_TRANSITIONS.getOrDefault(from, Set.of()).contains(to);
    }

    private DOStatusDetail getStatusDetail(String status) {
        DOStatusDetail statusDetail = new DOStatusDetail();

        DOStatus currentStatus = new DOStatus(STATUS_NAMES.get(status), status, false);

        Set<String> allowedTransitions = STATE_TRANSITIONS.getOrDefault(status, Collections.emptySet());

        List<DOStatus> otherStatuses = STATE_TRANSITIONS.keySet().stream()
                .filter(s -> !s.equals(status))
                .map(s -> new DOStatus(STATUS_NAMES.get(s), s, allowedTransitions.contains(s)))
                .collect(Collectors.toList());

        statusDetail.setCurrentStatus(currentStatus);
        statusDetail.setOtherStatuses(new ArrayList<>(otherStatuses));

        return statusDetail;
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
        IDAOHouseBuyer daoHouseBuyer = daoFactory.getHouseBuyerDAO();
        IDAOLandBuyer daoLandBuyer = daoFactory.getLandBuyerDAO();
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

            if (!transactionType.equals(DataUtil.TRANSACTION_TYPE_BUY) && !transactionType.equals(DataUtil.TRANSACTION_TYPE_RENT)) {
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
                    validateDocuments(apartmentBuyerRequirement.getAttachments());
                    String buyerRequirementId = daoApartmentBuyer.createBuyerRequirement(apartmentBuyerRequirement);
                    result = new JsonObject(gson.toJson(daoApartmentBuyer.getBuyerRequirement(buyerRequirementId)));
                    break;
                }
                case DataUtil.PROPERTY_CLASS_HOUSE: {
                    DOHouseBuyerRequirement houseBuyerRequirement = gson.fromJson(buyerRequirement.encode(), DOHouseBuyerRequirement.class);
                    String buyerId = InputValidatorUtil.validateStringProperty("Buyer Id", houseBuyerRequirement.getBuyerId());
                    if (!daoBuyer.isExistsById(buyerId)) {
                        throw new DoesNotExistException("Buyer Id does not exist. Buyer Id : " + buyerId);
                    }
                    validateDocuments(houseBuyerRequirement.getAttachments());
                    String buyerRequirementId = daoHouseBuyer.createBuyerRequirement(houseBuyerRequirement);
                    result = new JsonObject(gson.toJson(daoHouseBuyer.getBuyerRequirement(buyerRequirementId)));
                    break;
                }

                case DataUtil.PROPERTY_CLASS_LAND: {
                    DOLandBuyerRequirement landBuyerRequirement = gson.fromJson(buyerRequirement.encode(), DOLandBuyerRequirement.class);
                    String buyerId = InputValidatorUtil.validateStringProperty("Buyer Id", landBuyerRequirement.getBuyerId());
                    if (!daoBuyer.isExistsById(buyerId)) {
                        throw new DoesNotExistException("Buyer Id does not exist. Buyer Id : " + buyerId);
                    }
                    validateDocuments(landBuyerRequirement.getAttachments());
                    String buyerRequirementId = daoLandBuyer.createBuyerRequirement(landBuyerRequirement);
                    result = new JsonObject(gson.toJson(daoLandBuyer.getBuyerRequirement(buyerRequirementId)));
                    break;
                }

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
        IDAOHouseBuyer daoHouseBuyer = daoFactory.getHouseBuyerDAO();
        IDAOLandBuyer daoLandBuyer = daoFactory.getLandBuyerDAO();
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

            if (!transactionType.equals(DataUtil.TRANSACTION_TYPE_BUY) && !transactionType.equals(DataUtil.TRANSACTION_TYPE_RENT)) {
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
                    validateDocuments(apartmentBuyerRequirement.getAttachments());

                    String buyerRequirementId = InputValidatorUtil.validateStringProperty("Buyer Requirement Id", apartmentBuyerRequirement.getBuyerRequirementId());
                    if (!daoApartmentBuyer.isExistsByBuyerRequirementId(buyerRequirementId)) {
                        throw new DoesNotExistException("Buyer Requirement Id does not exist. Buyer Requirement Id : " + buyerRequirementId);
                    }

                    daoApartmentBuyer.updateBuyerRequirement(apartmentBuyerRequirement);
                    result = new JsonObject(gson.toJson(daoApartmentBuyer.getBuyerRequirement(buyerRequirementId)));
                    break;
                }

                case DataUtil.PROPERTY_CLASS_HOUSE: {
                    DOHouseBuyerRequirement houseBuyerRequirement = gson.fromJson(buyerRequirement.encode(), DOHouseBuyerRequirement.class);
                    String buyerId = InputValidatorUtil.validateStringProperty("Buyer Id", houseBuyerRequirement.getBuyerId());
                    if (!daoBuyer.isExistsById(buyerId)) {
                        throw new DoesNotExistException("Buyer Id does not exist. Buyer Id : " + buyerId);
                    }

                    validateDocuments(houseBuyerRequirement.getAttachments());

                    String buyerRequirementId = InputValidatorUtil.validateStringProperty("Buyer Requirement Id", houseBuyerRequirement.getBuyerRequirementId());
                    if (!daoHouseBuyer.isExistsByBuyerRequirementId(buyerRequirementId)) {
                        throw new DoesNotExistException("Buyer Requirement Id does not exist. Buyer Requirement Id : " + buyerRequirementId);
                    }

                    daoHouseBuyer.updateBuyerRequirement(houseBuyerRequirement);
                    result = new JsonObject(gson.toJson(daoHouseBuyer.getBuyerRequirement(buyerRequirementId)));
                    break;
                }
                case DataUtil.PROPERTY_CLASS_LAND: {
                    DOLandBuyerRequirement landBuyerRequirement = gson.fromJson(buyerRequirement.encode(), DOLandBuyerRequirement.class);
                    String buyerId = InputValidatorUtil.validateStringProperty("Buyer Id", landBuyerRequirement.getBuyerId());
                    if (!daoBuyer.isExistsById(buyerId)) {
                        throw new DoesNotExistException("Buyer Id does not exist. Buyer Id : " + buyerId);
                    }
                    String buyerRequirementId = InputValidatorUtil.validateStringProperty("Buyer Requirement Id", landBuyerRequirement.getBuyerRequirementId());
                    if (!daoLandBuyer.isExistsByBuyerRequirementId(buyerRequirementId)) {
                        throw new DoesNotExistException("Buyer Requirement Id does not exist. Buyer Requirement Id : " + buyerRequirementId);
                    }

                    validateDocuments(landBuyerRequirement.getAttachments());

                    daoLandBuyer.updateBuyerRequirement(landBuyerRequirement);
                    result = new JsonObject(gson.toJson(daoLandBuyer.getBuyerRequirement(buyerRequirementId)));
                    break;
                }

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
     * @param buyerRequirementId
     * @return buyer details
     * @throws CustomException
     */
    @Override
    public JsonObject getBuyerRequirement(String buyerRequirementId) throws CustomException {
        daoBuyer = daoFactory.getBuyerDAO();
        IDAOApartmentBuyer daoApartmentBuyer = daoFactory.getApartmentBuyerDAO();
        IDAOHouseBuyer daoHouseBuyer = daoFactory.getHouseBuyerDAO();
        IDAOLandBuyer daoLandBuyer = daoFactory.getLandBuyerDAO();
        try {

            buyerRequirementId = InputValidatorUtil.validateStringProperty("Buyer Requirement Id", buyerRequirementId);

            DOBuyerRequirement buyerRequirement = daoBuyer.getBuyerRequirement(buyerRequirementId);
            if (buyerRequirement == null) {
                throw new DoesNotExistException("Buyer Requirement Id does not exist. Buyer Requirement Id : " + buyerRequirementId);
            }
            JsonObject result = new JsonObject();
            switch (buyerRequirement.getPropertyClass()) {
                case DataUtil.PROPERTY_CLASS_APARTMENT: {
                    result = new JsonObject(gson.toJson(daoApartmentBuyer.getBuyerRequirement(buyerRequirementId)));
                    break;
                }
                case DataUtil.PROPERTY_CLASS_HOUSE:
                    result = new JsonObject(gson.toJson(daoHouseBuyer.getBuyerRequirement(buyerRequirementId)));
                    break;
                case DataUtil.PROPERTY_CLASS_LAND:
                    result = new JsonObject(gson.toJson(daoLandBuyer.getBuyerRequirement(buyerRequirementId)));
                    break;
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

    /**
     * delete buyer requirement
     *
     * @param buyerRequirementId
     * @throws CustomException
     */
    @Override
    public void deleteBuyerRequirement(String buyerRequirementId) throws CustomException {
        daoBuyer = daoFactory.getBuyerDAO();
        IDAOApartmentBuyer daoApartmentBuyer = daoFactory.getApartmentBuyerDAO();
        IDAOHouseBuyer daoHouseBuyer = daoFactory.getHouseBuyerDAO();
        IDAOLandBuyer daoLandBuyer = daoFactory.getLandBuyerDAO();
        try {

            buyerRequirementId = InputValidatorUtil.validateStringProperty("Buyer Requirement Id", buyerRequirementId);

            DOBuyerRequirement buyerRequirement = daoBuyer.getBuyerRequirement(buyerRequirementId);
            if (buyerRequirement == null) {
                throw new DoesNotExistException("Buyer Requirement Id does not exist. Buyer Requirement Id : " + buyerRequirementId);
            }
            switch (buyerRequirement.getPropertyClass()) {
                case DataUtil.PROPERTY_CLASS_APARTMENT: {
                    daoApartmentBuyer.deleteBuyerRequirement(buyerRequirementId);
                    break;
                }
                case DataUtil.PROPERTY_CLASS_HOUSE:
                    daoHouseBuyer.deleteBuyerRequirement(buyerRequirementId);
                    break;
                case DataUtil.PROPERTY_CLASS_LAND:
                    daoLandBuyer.deleteBuyerRequirement(buyerRequirementId);
                    break;
                case DataUtil.PROPERTY_CLASS_COMMERCIAL_PROPERTY:
                    throw new NotImplementedException();
//                    break;
                default:
                    throw new InvalidInputException("Invalid property class. Property Class : " + buyerRequirement.getPropertyClass());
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
    public ArrayList<DOBuyerRequirement> buyerRequirementList(String buyerId, int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException {

        daoBuyer = daoFactory.getBuyerDAO();
        try {
            if (skip <= 0) {
                skip = 0;
            }
//            if (limit <= 0) {
//                limit = 0;
//            }

            buyerId = InputValidatorUtil.validateStringProperty("Buyer Id", buyerId);

            if (!daoBuyer.isExistsById(buyerId)) {
                throw new DoesNotExistException("Buyer Id does not exist. Buyer Id : " + buyerId);
            }

            return daoBuyer.buyerRequirementList(buyerId, skip, limit, filterData, orderFields, isDescending);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    @Override
    public DOListCountResult buyerRequirementcount(String buyerId, List<DOPropertyFilter> filterData) throws CustomException {
        daoBuyer = daoFactory.getBuyerDAO();
        DOListCountResult countResult = new DOListCountResult();
        try {

            buyerId = InputValidatorUtil.validateStringProperty("Buyer Id", buyerId);

            if (!daoBuyer.isExistsById(buyerId)) {
                throw new DoesNotExistException("Buyer Id does not exist. Buyer Id : " + buyerId);
            }

            countResult.setCount(daoBuyer.buyerRequirementCount(buyerId, filterData));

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
    public JsonArray buyerRequirementMatchList(String buyerRequirementId, int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException {
        daoBuyer = daoFactory.getBuyerDAO();
        IDAOApartmentBuyer daoApartmentBuyer = daoFactory.getApartmentBuyerDAO();
        IDAOHouseBuyer daoHouseBuyer = daoFactory.getHouseBuyerDAO();
        IDAOLandBuyer daoLandBuyer = daoFactory.getLandBuyerDAO();
        try {

            buyerRequirementId = InputValidatorUtil.validateStringProperty("Buyer Requirement Id", buyerRequirementId);

            DOBuyerRequirement buyerRequirement = daoBuyer.getBuyerRequirement(buyerRequirementId);
            if (buyerRequirement == null) {
                throw new DoesNotExistException("Buyer Requirement Id does not exist. Buyer Requirement Id : " + buyerRequirementId);
            }

            if (skip <= 0) {
                skip = 0;
            }
//            if (limit <= 0) {
//                limit = 20;
//            }

            JsonArray result = new JsonArray();
            switch (buyerRequirement.getPropertyClass()) {
                case DataUtil.PROPERTY_CLASS_APARTMENT: {
                    DOApartmentBuyerRequirement apartmentBuyerRequirement = daoApartmentBuyer.getBuyerRequirement(buyerRequirementId);
                    result = new JsonArray(gson.toJson(daoApartmentBuyer.buyerRequirementMatchList(apartmentBuyerRequirement, skip, limit, filterData, orderFields, isDescending)));
                    break;
                }
                case DataUtil.PROPERTY_CLASS_HOUSE: {
                    DOHouseBuyerRequirement houseBuyerRequirement = daoHouseBuyer.getBuyerRequirement(buyerRequirementId);
                    result = new JsonArray(gson.toJson(daoHouseBuyer.buyerRequirementMatchList(houseBuyerRequirement, skip, limit, filterData, orderFields, isDescending)));
                    break;
                }
                case DataUtil.PROPERTY_CLASS_LAND:
                    DOLandBuyerRequirement landBuyerRequirement = daoLandBuyer.getBuyerRequirement(buyerRequirementId);
                    result = new JsonArray(gson.toJson(daoLandBuyer.buyerRequirementMatchList(landBuyerRequirement, skip, limit, filterData, orderFields, isDescending)));
                    break;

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
    public DOListCountResult buyerRequirementMatchCount(String buyerRequirementId, List<DOPropertyFilter> filterData) throws CustomException {
        daoBuyer = daoFactory.getBuyerDAO();
        IDAOApartmentBuyer daoApartmentBuyer = daoFactory.getApartmentBuyerDAO();
        IDAOHouseBuyer daoHouseBuyer = daoFactory.getHouseBuyerDAO();
        IDAOLandBuyer daoLandBuyer = daoFactory.getLandBuyerDAO();
        DOListCountResult countResult = new DOListCountResult();
        try {

            buyerRequirementId = InputValidatorUtil.validateStringProperty("Buyer Requirement Id", buyerRequirementId);

            DOBuyerRequirement buyerRequirement = daoBuyer.getBuyerRequirement(buyerRequirementId);
            if (buyerRequirement == null) {
                throw new DoesNotExistException("Buyer Requirement Id does not exist. Buyer Requirement Id : " + buyerRequirementId);
            }

            switch (buyerRequirement.getPropertyClass()) {
                case DataUtil.PROPERTY_CLASS_APARTMENT: {
                    DOApartmentBuyerRequirement apartmentBuyerRequirement = daoApartmentBuyer.getBuyerRequirement(buyerRequirementId);
                    countResult.setCount(daoApartmentBuyer.buyerRequirementMatchCount(apartmentBuyerRequirement, filterData));
                    break;
                }
                case DataUtil.PROPERTY_CLASS_HOUSE: {
                    DOHouseBuyerRequirement houseBuyerRequirement = daoHouseBuyer.getBuyerRequirement(buyerRequirementId);
                    countResult.setCount(daoHouseBuyer.buyerRequirementMatchCount(houseBuyerRequirement, filterData));
                    break;
                }
                case DataUtil.PROPERTY_CLASS_LAND:
                    DOLandBuyerRequirement landBuyerRequirement = daoLandBuyer.getBuyerRequirement(buyerRequirementId);
                    countResult.setCount(daoLandBuyer.buyerRequirementMatchCount(landBuyerRequirement, filterData));
                    break;

                case DataUtil.PROPERTY_CLASS_COMMERCIAL_PROPERTY:
                    throw new NotImplementedException();
//                    break;
                default:
                    throw new InvalidInputException("Invalid property class. Property Class : " + buyerRequirement.getPropertyClass());
            }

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
    public JsonArray buyerRequirementMatchList(JsonObject buyerRequirement, int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException {
        daoBuyer = daoFactory.getBuyerDAO();
        IDAOApartmentBuyer daoApartmentBuyer = daoFactory.getApartmentBuyerDAO();
        IDAOHouseBuyer daoHouseBuyer = daoFactory.getHouseBuyerDAO();
        IDAOLandBuyer daoLandBuyer = daoFactory.getLandBuyerDAO();
        try {

            if (buyerRequirement == null) {
                throw new InvalidInputException("Invalid input data");
            }
            if (skip <= 0) {
                skip = 0;
            }
            if (limit <= 0) {
                limit = 20;
            }
            String propertyClass = buyerRequirement.getString("propertyClass");

            JsonArray result = new JsonArray();
            switch (propertyClass) {
                case DataUtil.PROPERTY_CLASS_APARTMENT: {
                    DOApartmentBuyerRequirement apartmentBuyerRequirement = gson.fromJson(buyerRequirement.encode(), DOApartmentBuyerRequirement.class);
                    result = new JsonArray(gson.toJson(daoApartmentBuyer.buyerRequirementMatchList(apartmentBuyerRequirement, skip, limit, filterData, orderFields, isDescending)));
                    break;
                }
                case DataUtil.PROPERTY_CLASS_HOUSE:
                    DOHouseBuyerRequirement houseBuyerRequirement = gson.fromJson(buyerRequirement.encode(), DOHouseBuyerRequirement.class);
                    result = new JsonArray(gson.toJson(daoHouseBuyer.buyerRequirementMatchList(houseBuyerRequirement, skip, limit, filterData, orderFields, isDescending)));
                    break;
                case DataUtil.PROPERTY_CLASS_LAND:
                    DOLandBuyerRequirement landBuyerRequirement = gson.fromJson(buyerRequirement.encode(), DOLandBuyerRequirement.class);
                    result = new JsonArray(gson.toJson(daoLandBuyer.buyerRequirementMatchList(landBuyerRequirement, skip, limit, filterData, orderFields, isDescending)));
                    break;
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
        IDAOHouseBuyer daoHouseBuyer = daoFactory.getHouseBuyerDAO();
        IDAOLandBuyer daoLandBuyer = daoFactory.getLandBuyerDAO();
        try {

            buyerRequirementId = InputValidatorUtil.validateStringProperty("Buyer Requirement Id", buyerRequirementId);

            DOBuyerRequirement buyerRequirement = daoBuyer.getBuyerRequirement(buyerRequirementId);
            if (buyerRequirement == null) {
                throw new DoesNotExistException("Buyer Requirement Id does not exist. Buyer Requirement Id : " + buyerRequirementId);
            }
            JsonArray result = new JsonArray();
            switch (buyerRequirement.getPropertyClass()) {
                case DataUtil.PROPERTY_CLASS_APARTMENT: {
                    result = new JsonArray(gson.toJson(daoApartmentBuyer.buyerRequirementShareList(buyerRequirementId)));
                    break;
                }
                case DataUtil.PROPERTY_CLASS_HOUSE:
                    result = new JsonArray(gson.toJson(daoHouseBuyer.buyerRequirementShareList(buyerRequirementId)));
                    break;
                case DataUtil.PROPERTY_CLASS_LAND:
                    result = new JsonArray(gson.toJson(daoLandBuyer.buyerRequirementShareList(buyerRequirementId)));
                    break;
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

    private void validateDocuments(ArrayList<DODocument> documents) throws CustomException {

        if (documents != null && !documents.isEmpty()) {

            IDAODocument daoDocument = daoFactory.getDocumentDAO();

            for (DODocument document : documents) {
                String documentId = InputValidatorUtil.validateStringProperty("Document Id", document.getDocumentId());
                document.setDocumentId(documentId);

                if (!daoDocument.isExistsById(documentId)) {
                    throw new DoesNotExistException("Document Id does not exist. Document Id : " + documentId);
                }
            }

        }

    }

}
