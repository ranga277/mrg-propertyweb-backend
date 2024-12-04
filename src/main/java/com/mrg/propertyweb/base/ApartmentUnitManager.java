/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.base;

import com.mrg.propertyweb.dataaccess.IDAOApartmentProject;
import com.mrg.propertyweb.filters.DOPropertyFilter;
import com.mrg.propertyweb.exceptions.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.mrg.propertyweb.dataaccess.Neo4jDbDAOFactory;
import com.mrg.propertyweb.util.InputValidatorUtil;
import com.mrg.propertyweb.dataaccess.IDAOFactory;
import com.mrg.propertyweb.dbmanager.IDbFactory;
import com.mrg.propertyweb.dataobject.DOApartmentUnit;
import com.mrg.propertyweb.dataobject.DOListCountResult;
import java.util.ArrayList;
import java.util.List;
import com.mrg.propertyweb.dataaccess.IDAOApartmentUnit;
import com.mrg.propertyweb.dataaccess.IDAODocument;
import com.mrg.propertyweb.dataaccess.IDAOProperty;
import com.mrg.propertyweb.dataaccess.IDAOSeller;
import com.mrg.propertyweb.dataobject.DODocument;
import com.mrg.propertyweb.dataobject.DOPredefinedDocument;
import com.mrg.propertyweb.dataobject.DOStatus;
import com.mrg.propertyweb.dataobject.DOStatusDetail;
import com.mrg.propertyweb.service.IApartmentUnitManager;
import com.mrg.propertyweb.util.DataUtil;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 *
 * @author Suranga
 */
public class ApartmentUnitManager implements IApartmentUnitManager {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());

    private static final Map<String, Set<String>> STATE_TRANSITIONS = new HashMap<>();

    static {
        STATE_TRANSITIONS.put(DataUtil.STATUS_REGISTERED, Set.of(DataUtil.STATUS_PENDING));
        STATE_TRANSITIONS.put(DataUtil.STATUS_PENDING, Set.of(DataUtil.STATUS_READY_TO_SELL, DataUtil.STATUS_INACTIVE));
        STATE_TRANSITIONS.put(DataUtil.STATUS_READY_TO_SELL, Set.of(DataUtil.STATUS_SALE_CONFIRMED));
        STATE_TRANSITIONS.put(DataUtil.STATUS_SALE_CONFIRMED, Set.of(DataUtil.STATUS_TRANSACTION_PENDING, DataUtil.STATUS_BUYER_DECLINED));
        STATE_TRANSITIONS.put(DataUtil.STATUS_TRANSACTION_PENDING, Set.of(DataUtil.STATUS_TRANSACTION_COMPLETED, DataUtil.STATUS_BUYER_DECLINED));
        STATE_TRANSITIONS.put(DataUtil.STATUS_TRANSACTION_COMPLETED, Set.of(DataUtil.STATUS_SOLD));
        STATE_TRANSITIONS.put(DataUtil.STATUS_SOLD, Set.of());
        STATE_TRANSITIONS.put(DataUtil.STATUS_BUYER_DECLINED, Set.of(DataUtil.STATUS_READY_TO_SELL));
        STATE_TRANSITIONS.put(DataUtil.STATUS_INACTIVE, Set.of());
    }

    private static final Map<String, String> STATUS_NAMES;

    static {
        Map<String, String> statusNames = new HashMap<>();
        statusNames.put(DataUtil.STATUS_REGISTERED, "Registered");
        statusNames.put(DataUtil.STATUS_PENDING, "Pending");
        statusNames.put(DataUtil.STATUS_READY_TO_SELL, "Ready to sell");
        statusNames.put(DataUtil.STATUS_SALE_CONFIRMED, "Sale confirmed");
        statusNames.put(DataUtil.STATUS_TRANSACTION_PENDING, "Transaction Pending");
        statusNames.put(DataUtil.STATUS_TRANSACTION_COMPLETED, "Transaction completed");
        statusNames.put(DataUtil.STATUS_SOLD, "Sold");
        statusNames.put(DataUtil.STATUS_INACTIVE, "Inactive");
        statusNames.put(DataUtil.STATUS_BUYER_DECLINED, "Buyer Declined");
        STATUS_NAMES = Collections.unmodifiableMap(statusNames);
    }

    IDbFactory dbFactory;
    IDAOFactory daoFactory;
    IDAOApartmentUnit daoApartment;

    /**
     * Constructor
     *
     * @param db
     * @since 1.0
     */
    public ApartmentUnitManager(IDbFactory db) {
        this.dbFactory = db;
        daoFactory = new Neo4jDbDAOFactory(db);
    }

    /**
     * Create ApartmentUnit
     *
     * @param apartmentUnit
     * @return property details
     * @throws CustomException
     */
    @Override
    public DOApartmentUnit create(DOApartmentUnit apartmentUnit) throws CustomException {
        daoApartment = daoFactory.getApartmentUnitDAO();
        IDAODocument daoDocument = daoFactory.getDocumentDAO();
        IDAOSeller daoSeller = daoFactory.getSellerDAO();
        IDAOProperty daoProperty = daoFactory.getPropertyDAO();
        IDAOApartmentProject daoApartmentProject = daoFactory.getApartmentProjectDAO();
        try {
            if (apartmentUnit == null) {
                throw new InvalidInputException("Invalid input data");
            }

            String propertyClass = DataUtil.PROPERTY_CLASS_APARTMENT;
            apartmentUnit.setPropertyClass(propertyClass);

            String rentOrSell = InputValidatorUtil.validateStringProperty("Rent Or Sell", apartmentUnit.getRentOrSell()).toUpperCase();
            apartmentUnit.setRentOrSell(rentOrSell);

            switch (rentOrSell) {
                case DataUtil.TRANSACTION_TYPE_SELL:
                    if (apartmentUnit.getSellInformation() == null) {
                        throw new InvalidInputException("Invalid Sell Information.");
                    }
                    break;
                case DataUtil.TRANSACTION_TYPE_RENT:
                    if (apartmentUnit.getRentInformation() == null) {
                        throw new InvalidInputException("Invalid Rent Information.");
                    }
                    break;
                case DataUtil.TRANSACTION_TYPE_BOTH:
                    if (apartmentUnit.getRentInformation() == null) {
                        throw new InvalidInputException("Invalid Rent Information.");
                    }
                    if (apartmentUnit.getSellInformation() == null) {
                        throw new InvalidInputException("Invalid Sell Information.");
                    }
                    break;
                default:
                    throw new InvalidInputException("Invalid Rent Or Sell.");
            }

            String projectId = InputValidatorUtil.fillDefaultPropertyValues(apartmentUnit.getProjectId());
            apartmentUnit.setProjectId(projectId);

            if (!projectId.isEmpty()) {
                if (!daoApartmentProject.isExistsById(projectId)) {
                    throw new DoesNotExistException("Apartment Project does not exists. Apartment Project Id : " + projectId);
                }
            }

            String sellerId = InputValidatorUtil.validateStringProperty("Seller Id", apartmentUnit.getSellerId());
            apartmentUnit.setSellerId(sellerId);

            if (!daoSeller.isExistsById(sellerId)) {
                throw new DoesNotExistException("Seller does not exists. Seller Id : " + sellerId);
            }

            String rentAgentId = InputValidatorUtil.fillDefaultPropertyValues(apartmentUnit.getRentAgentId());
            apartmentUnit.setRentAgentId(rentAgentId);

            String sellAgentId = InputValidatorUtil.fillDefaultPropertyValues(apartmentUnit.getSellAgentId());
            apartmentUnit.setSellAgentId(sellAgentId);

            String ownership = InputValidatorUtil.fillDefaultPropertyValues(apartmentUnit.getOwnership());
            apartmentUnit.setOwnership(ownership);

            String owners = InputValidatorUtil.fillDefaultPropertyValues(apartmentUnit.getOwners());
            apartmentUnit.setOwners(owners);

            String note = InputValidatorUtil.fillDefaultPropertyValues(apartmentUnit.getNote());
            apartmentUnit.setNote(note);

            String towerNoOrName = InputValidatorUtil.fillDefaultPropertyValues(apartmentUnit.getTowerNoOrName());
            apartmentUnit.setTowerNoOrName(towerNoOrName);

            String furniture = InputValidatorUtil.fillDefaultPropertyValues(apartmentUnit.getFurniture());
            apartmentUnit.setFurniture(furniture);

            String unitDirection = InputValidatorUtil.fillDefaultPropertyValues(apartmentUnit.getUnitDirection());
            apartmentUnit.setUnitDirection(unitDirection);

            String condition = InputValidatorUtil.fillDefaultPropertyValues(apartmentUnit.getCondition());
            apartmentUnit.setCondition(condition);

            String views = InputValidatorUtil.fillDefaultPropertyValues(apartmentUnit.getViews());
            apartmentUnit.setViews(views);

            String occupation = InputValidatorUtil.fillDefaultPropertyValues(apartmentUnit.getOccupation());
            apartmentUnit.setOccupation(occupation);

            ArrayList<DODocument> layouts = apartmentUnit.getUnitLayouts();
            if (layouts != null && !layouts.isEmpty()) {
                for (DODocument document : layouts) {
                    String documentId = InputValidatorUtil.validateStringProperty("Document Id", document.getDocumentId());
                    document.setDocumentId(documentId);

                    if (!daoDocument.isExistsById(documentId)) {
                        throw new DoesNotExistException("Document Id does not exist. Document Id : " + documentId);
                    }
                }
            }

            String previewImageUrl = "";
            ArrayList<DODocument> attachedPhotos = apartmentUnit.getAttachedPhotos();
            if (attachedPhotos != null && !attachedPhotos.isEmpty()) {
                for (DODocument document : attachedPhotos) {
                    String documentId = InputValidatorUtil.validateStringProperty("Document Id", document.getDocumentId());
                    document.setDocumentId(documentId);

                    DODocument documentExists = daoDocument.get(documentId);
                    if (documentExists != null && documentExists.getSortIndex() == 0) {
                        previewImageUrl = "/media?thumb=true&mediaId=" + documentId;
                    }

                }
            }
            apartmentUnit.setPreviewImageUrl(previewImageUrl);

            ArrayList<DOPredefinedDocument> predefinedDocuments = daoProperty.predefinedDocumentListByClassAndType(propertyClass, apartmentUnit.getRentOrSell());

            String pid = daoApartment.create(apartmentUnit, predefinedDocuments);

            DOApartmentUnit propertyData = daoApartment.get(pid);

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
     * Update Apartment Unit
     *
     * @param apartmentUnit
     * @return property details
     * @throws CustomException
     */
    @Override
    public DOApartmentUnit update(DOApartmentUnit apartmentUnit) throws CustomException {

        daoApartment = daoFactory.getApartmentUnitDAO();
        IDAODocument daoDocument = daoFactory.getDocumentDAO();
        IDAOSeller daoSeller = daoFactory.getSellerDAO();
        IDAOApartmentProject daoApartmentProject = daoFactory.getApartmentProjectDAO();

        try {

            if (apartmentUnit == null) {
                throw new InvalidInputException("Invalid input data");
            }

            String pid = InputValidatorUtil.validateStringProperty("Pid", apartmentUnit.getPid());
            apartmentUnit.setPid(pid);

            if (!daoApartment.isExistsById(pid)) {
                throw new DoesNotExistException("Pid does not exist. pid : " + pid);
            }

            String projectId = InputValidatorUtil.fillDefaultPropertyValues(apartmentUnit.getProjectId());
            apartmentUnit.setProjectId(projectId);

            if (!projectId.isEmpty()) {
                if (!daoApartmentProject.isExistsById(projectId)) {
                    throw new DoesNotExistException("Apartment Project does not exists. Apartment Project Id : " + projectId);
                }
            }

            String rentOrSell = InputValidatorUtil.validateStringProperty("Rent Or Sell", apartmentUnit.getRentOrSell()).toUpperCase();
            apartmentUnit.setRentOrSell(rentOrSell);

            switch (rentOrSell) {
                case DataUtil.TRANSACTION_TYPE_SELL:
                    if (apartmentUnit.getSellInformation() == null) {
                        throw new InvalidInputException("Invalid Sell Information.");
                    }
                    break;
                case DataUtil.TRANSACTION_TYPE_RENT:
                    if (apartmentUnit.getRentInformation() == null) {
                        throw new InvalidInputException("Invalid Rent Information.");
                    }
                    break;
                case DataUtil.TRANSACTION_TYPE_BOTH:
                    if (apartmentUnit.getRentInformation() == null) {
                        throw new InvalidInputException("Invalid Rent Information.");
                    }
                    if (apartmentUnit.getSellInformation() == null) {
                        throw new InvalidInputException("Invalid Sell Information.");
                    }
                    break;
                default:
                    throw new InvalidInputException("Invalid Rent Or Sell.");
            }

            String towerNoOrName = InputValidatorUtil.fillDefaultPropertyValues(apartmentUnit.getTowerNoOrName());
            apartmentUnit.setTowerNoOrName(towerNoOrName);

            String furniture = InputValidatorUtil.fillDefaultPropertyValues(apartmentUnit.getFurniture());
            apartmentUnit.setFurniture(furniture);

            String sellerId = InputValidatorUtil.validateStringProperty("Seller Id", apartmentUnit.getSellerId());
            apartmentUnit.setSellerId(sellerId);

            if (!daoSeller.isExistsById(sellerId)) {
                throw new DoesNotExistException("Seller does not exists. Seller Id : " + sellerId);
            }

            String rentAgentId = InputValidatorUtil.fillDefaultPropertyValues(apartmentUnit.getRentAgentId());
            apartmentUnit.setRentAgentId(rentAgentId);

            String sellAgentId = InputValidatorUtil.fillDefaultPropertyValues(apartmentUnit.getSellAgentId());
            apartmentUnit.setSellAgentId(sellAgentId);

            String ownership = InputValidatorUtil.fillDefaultPropertyValues(apartmentUnit.getOwnership());
            apartmentUnit.setOwnership(ownership);

            String owners = InputValidatorUtil.fillDefaultPropertyValues(apartmentUnit.getOwners());
            apartmentUnit.setOwners(owners);

            String note = InputValidatorUtil.fillDefaultPropertyValues(apartmentUnit.getNote());
            apartmentUnit.setNote(note);

            String unitDirection = InputValidatorUtil.fillDefaultPropertyValues(apartmentUnit.getUnitDirection());
            apartmentUnit.setUnitDirection(unitDirection);

            String condition = InputValidatorUtil.fillDefaultPropertyValues(apartmentUnit.getCondition());
            apartmentUnit.setCondition(condition);

            String views = InputValidatorUtil.fillDefaultPropertyValues(apartmentUnit.getViews());
            apartmentUnit.setViews(views);

            String occupation = InputValidatorUtil.fillDefaultPropertyValues(apartmentUnit.getOccupation());
            apartmentUnit.setOccupation(occupation);

            ArrayList<DODocument> layouts = apartmentUnit.getUnitLayouts();
            if (layouts != null && !layouts.isEmpty()) {
                for (DODocument document : layouts) {
                    String documentId = InputValidatorUtil.validateStringProperty("Document Id", document.getDocumentId());
                    document.setDocumentId(documentId);

                    if (!daoDocument.isExistsById(documentId)) {
                        throw new DoesNotExistException("Document Id does not exist. Document Id : " + documentId);
                    }
                }
            }

            String previewImageUrl = "";
            ArrayList<DODocument> attachedPhotos = apartmentUnit.getAttachedPhotos();
            if (attachedPhotos != null && !attachedPhotos.isEmpty()) {
                for (DODocument document : attachedPhotos) {
                    String documentId = InputValidatorUtil.validateStringProperty("Document Id", document.getDocumentId());
                    document.setDocumentId(documentId);

                    DODocument documentExists = daoDocument.get(documentId);
                    if (documentExists != null && documentExists.getSortIndex() == 0) {
                        previewImageUrl = "/media?thumb=true&mediaId=" + documentId;
                    }
                }
            }
            apartmentUnit.setPreviewImageUrl(previewImageUrl);

            daoApartment.update(apartmentUnit);
            DOApartmentUnit propertyData = daoApartment.get(pid);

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
     * get Apartment Unit details
     *
     * @param pid
     * @return property details
     * @throws CustomException
     */
    @Override
    public DOApartmentUnit get(String pid) throws CustomException {

        daoApartment = daoFactory.getApartmentUnitDAO();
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
     * delete Apartment Unit
     *
     * @param pid
     * @return true/false deleted or not
     * @throws CustomException
     */
    @Override
    public boolean delete(String pid) throws CustomException {

        daoApartment = daoFactory.getApartmentUnitDAO();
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
    public ArrayList<DOApartmentUnit> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException {

        daoApartment = daoFactory.getApartmentUnitDAO();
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
     * get Apartment Unit count
     *
     * @param filterData
     * @return property count
     * @throws CustomException
     */
    @Override
    public DOListCountResult count(List<DOPropertyFilter> filterData) throws CustomException {

        daoApartment = daoFactory.getApartmentUnitDAO();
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

    @Override
    public DOApartmentUnit setStatus(String pid, String status) throws CustomException {
        IDAOProperty daoProperty = daoFactory.getPropertyDAO();
        daoApartment = daoFactory.getApartmentUnitDAO();
        try {

            if (!daoProperty.isExistsById(pid)) {
                throw new DoesNotExistException("Pid does not exist. Pid : " + pid);
            }
            status = InputValidatorUtil.validateStringProperty("Status", status);
            status = status.toUpperCase();

            String currentStatus = daoProperty.getStatus(pid);

            boolean isValid = isValidTransition(currentStatus, status);

            if (!isValid) {
                throw new InvalidInputException("Action not allowed in current status.");
            }

            daoProperty.setStatus(pid, status);

            return daoApartment.get(pid);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    @Override
    public DOStatusDetail getStatus(String pid) throws CustomException {
        IDAOProperty daoProperty = daoFactory.getPropertyDAO();
        DOStatusDetail statusDetail = new DOStatusDetail();
        try {

            pid = InputValidatorUtil.validateStringProperty("Pid", pid);

            if (!daoProperty.isExistsById(pid)) {
                throw new DoesNotExistException("Pid does not exist. Pid : " + pid);
            }
            String status = daoProperty.getStatus(pid);

            if (status != null) {
                statusDetail = getStatusDetail(status);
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
