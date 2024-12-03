/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.base;

import com.google.gson.JsonArray;
import com.mrg.propertyweb.dataaccess.IDAODocument;
import com.mrg.propertyweb.filters.DOPropertyFilter;
import com.mrg.propertyweb.exceptions.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.mrg.propertyweb.dataaccess.Neo4jDbDAOFactory;
import com.mrg.propertyweb.util.InputValidatorUtil;
import com.mrg.propertyweb.dataaccess.IDAOFactory;
import com.mrg.propertyweb.dbmanager.IDbFactory;
import com.mrg.propertyweb.service.ISellerManager;
import com.mrg.propertyweb.dataaccess.IDAOSeller;
import com.mrg.propertyweb.dataobject.DODocument;
import com.mrg.propertyweb.dataobject.DOSeller;
import com.mrg.propertyweb.dataobject.DOListCountResult;
import com.mrg.propertyweb.dataobject.DOSellerListItem;
import com.mrg.propertyweb.dataobject.DOStatus;
import com.mrg.propertyweb.dataobject.DOStatusDetail;
import com.mrg.propertyweb.util.DataUtil;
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
public class SellerManager implements ISellerManager {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());

    private static final Map<String, Set<String>> STATE_TRANSITIONS = new HashMap<>();

    static {
        STATE_TRANSITIONS.put(DataUtil.STATUS_REGISTERED, Set.of(DataUtil.STATUS_ACTIVE));
        STATE_TRANSITIONS.put(DataUtil.STATUS_ACTIVE, Set.of(DataUtil.STATUS_ACTIVE_SELLER, DataUtil.STATUS_INACTIVE));
        STATE_TRANSITIONS.put(DataUtil.STATUS_ACTIVE_SELLER, Set.of(DataUtil.STATUS_INACTIVE));
        STATE_TRANSITIONS.put(DataUtil.STATUS_INACTIVE, Set.of(DataUtil.STATUS_ACTIVE, DataUtil.STATUS_BUYER_ENGAGED));
//      STATE_TRANSITIONS.put(DataUtil.STATUS_COMPLETED, Set.of());
    }

    private static final Map<String, String> STATUS_NAMES;

    static {
        Map<String, String> statusNames = new HashMap<>();
        statusNames.put(DataUtil.STATUS_REGISTERED, "Registered");
        statusNames.put(DataUtil.STATUS_ACTIVE, "Active");
        statusNames.put(DataUtil.STATUS_INACTIVE, "Inactive");
        statusNames.put(DataUtil.STATUS_ACTIVE_SELLER, "Active Seller");
        STATUS_NAMES = Collections.unmodifiableMap(statusNames);
    }

    IDAOFactory daoFactory;
    IDAOSeller daoSeller;

    /**
     * Constructor
     *
     * @param db
     * @since 1.0
     */
    public SellerManager(IDbFactory db) {
        daoFactory = new Neo4jDbDAOFactory(db);
    }

    /**
     * Create Seller
     *
     * @param seller
     * @return seller details
     * @throws CustomException
     */
    @Override
    public DOSeller create(DOSeller seller) throws CustomException {
        daoSeller = daoFactory.getSellerDAO();
        IDAODocument daoDocument = daoFactory.getDocumentDAO();
        try {
            //dbs.startTrananaction();
            if (seller == null) {
                throw new InvalidInputException("Invalid input data");
            }

            String fullName = InputValidatorUtil.validateStringProperty("Full Name", seller.getFullName());
            seller.setFullName(fullName);

            if (fullName.length() > 100) {
                throw new InvalidInputException("Invalid Full Name. maximum character limit : " + 100);
            }

            String primaryContactNumber = InputValidatorUtil.validateStringProperty("Primary Contact Number", seller.getPrimaryContactNumber());
            seller.setPrimaryContactNumber(primaryContactNumber);

            if (daoSeller.isSellerExistsByMobileNumber(primaryContactNumber)) {
                throw new AlreadyExistException("Primary Contact Number already exist. Primary Contact Number : " + primaryContactNumber);
            }

            JsonArray contactNumbers = seller.getOtherContactNumbers();
            if (contactNumbers == null) {
                contactNumbers = new JsonArray();
            }

            String whatsAppNumber = InputValidatorUtil.validateStringProperty("WhatsApp Number", seller.getWhatsAppNumber());
            seller.setWhatsAppNumber(whatsAppNumber);

            String email = InputValidatorUtil.validateStringProperty("Email", seller.getEmail());
            seller.setEmail(email);

            String address = InputValidatorUtil.validateStringProperty("Address", seller.getAddress());
            seller.setAddress(address);

            String overseasNumber = InputValidatorUtil.fillDefaultPropertyValues(seller.getOverseasNumber());
            seller.setOverseasNumber(overseasNumber);

            String secondEmail = InputValidatorUtil.fillDefaultPropertyValues(seller.getSecondEmail());
            seller.setSecondEmail(secondEmail);

            String idNumber = InputValidatorUtil.fillDefaultPropertyValues(seller.getIdNumber());
            seller.setIdNumber(idNumber);

            if (!InputValidatorUtil.isValidEmail(email)) {
                throw new InvalidInputException("Invalid Email. Email : " + email);
            }

            if (daoSeller.isSellerExistsByEmail(email)) {
                throw new AlreadyExistException("Email already exist. Email : " + email);
            }

            boolean directContact = seller.isDirectContact();
            if (!directContact) {
                String sourceType = InputValidatorUtil.validateStringProperty("Source Type", seller.getSourceType());
                seller.setSourceType(sourceType);
            }

            String note = InputValidatorUtil.fillDefaultPropertyValues(seller.getNote());
            seller.setNote(note);

            String remark = InputValidatorUtil.fillDefaultPropertyValues(seller.getRemark());
            seller.setRemark(remark);

            ArrayList<DODocument> documents = seller.getDocuments();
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

            String sellerId = daoSeller.create(seller);

            DOSeller sellerData = daoSeller.get(sellerId);

            return sellerData;

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * Update Seller
     *
     * @param seller
     * @return seller details
     * @throws CustomException
     */
    @Override
    public DOSeller update(DOSeller seller) throws CustomException {

        daoSeller = daoFactory.getSellerDAO();
        IDAODocument daoDocument = daoFactory.getDocumentDAO();
        try {

            if (seller == null) {
                throw new InvalidInputException("Invalid input data");
            }

            String sellerId = InputValidatorUtil.validateStringProperty("Seller Id", seller.getSellerId());
            seller.setSellerId(sellerId);

            DOSeller sellerResult = daoSeller.get(sellerId);

            if (sellerResult == null) {
                throw new DoesNotExistException("Seller does not exist. Seller Id : " + sellerId);
            }

            JsonArray contactNumbers = seller.getOtherContactNumbers();
            if (contactNumbers == null) {
                contactNumbers = new JsonArray();
            }

            String primaryContactNumber = InputValidatorUtil.validateStringProperty("Primary Contact Number", seller.getPrimaryContactNumber());
            seller.setPrimaryContactNumber(primaryContactNumber);

            String whatsAppNumber = InputValidatorUtil.validateStringProperty("WhatsApp Number", seller.getWhatsAppNumber());
            seller.setWhatsAppNumber(whatsAppNumber);

            String email = InputValidatorUtil.validateStringProperty("Email", seller.getEmail());
            seller.setEmail(email);

            String address = InputValidatorUtil.validateStringProperty("Address", seller.getAddress());
            seller.setAddress(address);

            String overseasNumber = InputValidatorUtil.fillDefaultPropertyValues(seller.getOverseasNumber());
            seller.setOverseasNumber(overseasNumber);

            String secondEmail = InputValidatorUtil.fillDefaultPropertyValues(seller.getSecondEmail());
            seller.setSecondEmail(secondEmail);

            String idNumber = InputValidatorUtil.fillDefaultPropertyValues(seller.getIdNumber());
            seller.setIdNumber(idNumber);

            if (!sellerResult.getPrimaryContactNumber().equals(primaryContactNumber)) {
                if (daoSeller.isSellerExistsByMobileNumber(primaryContactNumber)) {
                    throw new AlreadyExistException("Primary Contact Number already exist. Primary Contact Number : " + primaryContactNumber);
                }
            }

            if (!sellerResult.getEmail().equals(email)) {
                if (!InputValidatorUtil.isValidEmail(email)) {
                    throw new InvalidInputException("Invalid Email. Email : " + email);
                }

                if (daoSeller.isSellerExistsByEmail(email)) {
                    throw new AlreadyExistException("Email already exist. Email : " + email);
                }
            }

            boolean directContact = seller.isDirectContact();
            if (!directContact) {
                String sourceType = InputValidatorUtil.validateStringProperty("Source Type", seller.getSourceType());
                seller.setSourceType(sourceType);
            }

            String note = InputValidatorUtil.fillDefaultPropertyValues(seller.getNote());
            seller.setNote(note);

            String remark = InputValidatorUtil.fillDefaultPropertyValues(seller.getRemark());
            seller.setRemark(remark);

            ArrayList<DODocument> documents = seller.getDocuments();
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

            daoSeller.update(seller);
            DOSeller sellerData = daoSeller.get(sellerId);

            return sellerData;

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * get Seller details
     *
     * @param sellerId
     * @return seller details
     * @throws CustomException
     */
    @Override
    public DOSeller get(String sellerId) throws CustomException {

        daoSeller = daoFactory.getSellerDAO();
        try {

            sellerId = InputValidatorUtil.validateStringProperty("Seller Id", sellerId);

            if (!daoSeller.isExistsById(sellerId)) {
                throw new DoesNotExistException("Seller Id does not exist. Seller Id : " + sellerId);
            }
            return daoSeller.get(sellerId);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * activate Seller
     *
     * @param sellerId
     * @param status
     * @return seller details
     * @throws CustomException
     */
    @Override
    public DOSeller setStatus(String sellerId, String status) throws CustomException {

        daoSeller = daoFactory.getSellerDAO();
        try {

            sellerId = InputValidatorUtil.validateStringProperty("Seller Id", sellerId);

            if (!daoSeller.isExistsById(sellerId)) {
                throw new DoesNotExistException("Seller does not exist. Seller Id : " + sellerId);
            }

            status = InputValidatorUtil.validateStringProperty("Status", status);
            status = status.toUpperCase();

            DOSeller sellerResult = daoSeller.get(sellerId);

            boolean isValid = isValidTransition(sellerResult.getStatus(), status);

            if (!isValid) {
                throw new InvalidInputException("Action not allowed in current status.");
            }

            daoSeller.setStatus(sellerId, status);

            return daoSeller.get(sellerId);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /*
    private boolean isValidTransition(String from, String to) {
        switch (from) {
            case DataUtil.STATUS_REGISTERED:
                return to.equals(DataUtil.STATUS_ACTIVE);
            case DataUtil.STATUS_ACTIVE:
                return to.equals(DataUtil.STATUS_ACTIVE_SELLER) || to.equals(DataUtil.STATUS_INACTIVE);
            case DataUtil.STATUS_ACTIVE_SELLER:
                return to.equals(DataUtil.STATUS_INACTIVE);
            case DataUtil.STATUS_INACTIVE:
                return to.equals(DataUtil.STATUS_ACTIVE) || to.equals(DataUtil.STATUS_ACTIVE_SELLER);
            default:
                return false;
        }
    }

    private DOStatusDetail getStatusDetail(String status) {
        DOStatusDetail statusDetail = new DOStatusDetail();
        DOStatus currentStatus = null;
        ArrayList<DOStatus> otherStatuses = new ArrayList<>();
        switch (status) {
            case DataUtil.STATUS_REGISTERED:
                currentStatus = new DOStatus("Registered", DataUtil.STATUS_REGISTERED, false);

                //otherStatuses.add(new DOStatus("Registered", DataUtil.STATUS_REGISTERED, false));
                otherStatuses.add(new DOStatus("Active", DataUtil.STATUS_ACTIVE, true));
                otherStatuses.add(new DOStatus("Active Seller", DataUtil.STATUS_ACTIVE_SELLER, false));
                otherStatuses.add(new DOStatus("Inactive", DataUtil.STATUS_INACTIVE, false));
                break;
            case DataUtil.STATUS_ACTIVE:

                currentStatus = new DOStatus("Active", DataUtil.STATUS_ACTIVE, false);

                otherStatuses.add(new DOStatus("Registered", DataUtil.STATUS_REGISTERED, false));
                //otherStatuses.add(new DOStatus("Active", DataUtil.STATUS_ACTIVE, false));
                otherStatuses.add(new DOStatus("Active Seller", DataUtil.STATUS_ACTIVE_SELLER, true));
                otherStatuses.add(new DOStatus("Inactive", DataUtil.STATUS_INACTIVE, true));
                break;
            case DataUtil.STATUS_ACTIVE_SELLER:
                currentStatus = new DOStatus("Active Seller", DataUtil.STATUS_ACTIVE_SELLER, false);

                otherStatuses.add(new DOStatus("Registered", DataUtil.STATUS_REGISTERED, false));
                otherStatuses.add(new DOStatus("Active", DataUtil.STATUS_ACTIVE, false));
                //otherStatuses.add(new DOStatus("Active Seller", DataUtil.STATUS_ACTIVE_SELLER, false));
                otherStatuses.add(new DOStatus("Inactive", DataUtil.STATUS_INACTIVE, true));
                break;
            case DataUtil.STATUS_INACTIVE:
                currentStatus = new DOStatus("Inactive", DataUtil.STATUS_INACTIVE, false);

                otherStatuses.add(new DOStatus("Registered", DataUtil.STATUS_REGISTERED, false));
                otherStatuses.add(new DOStatus("Active", DataUtil.STATUS_ACTIVE, true));
                otherStatuses.add(new DOStatus("Active Seller", DataUtil.STATUS_ACTIVE_SELLER, false));
                //otherStatuses.add(new DOStatus("Inactive", DataUtil.STATUS_INACTIVE, false));

                break;
            default:
                break;
        }
        statusDetail.setCurrentStatus(currentStatus);
        statusDetail.setOtherStatuses(otherStatuses);
        return statusDetail;
    }*/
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
     * delete seller
     *
     * @param sellerId
     * @throws CustomException
     */
    @Override
    public void delete(String sellerId) throws CustomException {

        daoSeller = daoFactory.getSellerDAO();
        try {

            sellerId = InputValidatorUtil.validateStringProperty("Seller Id", sellerId);

            if (!daoSeller.isExistsById(sellerId)) {
                throw new DoesNotExistException("Seller Id does not exist. Seller Id : " + sellerId);
            }
            daoSeller.delete(sellerId);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * get seller list
     *
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return seller list
     * @throws CustomException
     */
    @Override
    public ArrayList<DOSellerListItem> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException {

        daoSeller = daoFactory.getSellerDAO();
        try {

            if (skip <= 0) {
                skip = 0;
            }
            if (limit <= 0) {
                limit = 20;
            }

            return daoSeller.list(skip, limit, filterData, orderFields, isDescending);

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
     * get seller count
     *
     * @param filterData
     * @return seller count
     * @throws CustomException
     */
    @Override
    public DOListCountResult count(List<DOPropertyFilter> filterData) throws CustomException {

        daoSeller = daoFactory.getSellerDAO();
        DOListCountResult countResult = new DOListCountResult();
        try {

            countResult.setCount(daoSeller.count(filterData));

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
    public DOStatusDetail getStatus(String sellerId) throws CustomException {
        daoSeller = daoFactory.getSellerDAO();
        DOStatusDetail statusDetail = new DOStatusDetail();
        try {

            sellerId = InputValidatorUtil.validateStringProperty("Seller Id", sellerId);

            if (!daoSeller.isExistsById(sellerId)) {
                throw new DoesNotExistException("Seller Id does not exist. Seller Id : " + sellerId);
            }
            String sellerStatus = daoSeller.getStatus(sellerId);

            if (sellerStatus != null) {
                statusDetail = getStatusDetail(sellerStatus);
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

}
