/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.base;

import com.mrg.propertyweb.dataaccess.IDAODocument;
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
import com.mrg.propertyweb.dataaccess.IDAOProperty;
import com.mrg.propertyweb.dataaccess.IDAOSeller;
import com.mrg.propertyweb.dataaccess.util.DAOIDGenerator;
import com.mrg.propertyweb.dataobject.DODocument;
import com.mrg.propertyweb.dataobject.DOHouseFloor;
import com.mrg.propertyweb.dataobject.DOPredefinedDocument;
import com.mrg.propertyweb.dataobject.DOSelect;
import com.mrg.propertyweb.dataobject.DOStatus;
import com.mrg.propertyweb.dataobject.DOStatusDetail;
import com.mrg.propertyweb.util.DataUtil;
import io.vertx.core.json.JsonArray;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 *
 * @author Suranga
 */
public class HouseManager implements IHouseManager {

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

    IDAOFactory daoFactory;
    IDAOHouse daoHouse;

    /**
     * Constructor
     *
     * @param db
     * @since 1.0
     */
    public HouseManager(IDbFactory db) {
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
        IDAODocument daoDocument = daoFactory.getDocumentDAO();
        IDAOSeller daoSeller = daoFactory.getSellerDAO();
        IDAOProperty daoProperty = daoFactory.getPropertyDAO();
        try {
            if (house == null) {
                throw new InvalidInputException("Invalid input data");
            }

            String propertyClass = DataUtil.PROPERTY_CLASS_HOUSE;
            house.setPropertyClass(propertyClass);

            String rentOrSell = InputValidatorUtil.validateStringProperty("Rent Or Sell", house.getRentOrSell()).toUpperCase();
            house.setRentOrSell(rentOrSell);

            switch (rentOrSell) {
                case DataUtil.TRANSACTION_TYPE_SELL:
                    if (house.getSellInformation() == null) {
                        throw new InvalidInputException("Invalid Sell Information.");
                    }
                    break;
                case DataUtil.TRANSACTION_TYPE_RENT:
                    if (house.getRentInformation() == null) {
                        throw new InvalidInputException("Invalid Rent Information.");
                    }
                    break;
                case DataUtil.TRANSACTION_TYPE_BOTH:
                    if (house.getRentInformation() == null) {
                        throw new InvalidInputException("Invalid Rent Information.");
                    }
                    if (house.getSellInformation() == null) {
                        throw new InvalidInputException("Invalid Sell Information.");
                    }
                    break;
                default:
                    throw new InvalidInputException("Invalid Rent Or Sell.");
            }

            String pid = InputValidatorUtil.fillDefaultPropertyValues(house.getPid());

            String name = InputValidatorUtil.fillDefaultPropertyValues(house.getName());

            String address = InputValidatorUtil.fillDefaultPropertyValues(house.getAddress());
            house.setAddress(address);

            String description = InputValidatorUtil.fillDefaultPropertyValues(house.getDescription());
            house.setDescription(description);

            String localAuthorityArea = InputValidatorUtil.fillDefaultPropertyValues(house.getLocalAuthorityArea());
            house.setLocalAuthorityArea(localAuthorityArea);

            String sellerId = InputValidatorUtil.validateStringProperty("Seller Id", house.getSellerId());
            house.setSellerId(sellerId);

            if (!daoSeller.isExistsById(sellerId)) {
                throw new DoesNotExistException("Seller does not exists. Seller Id : " + sellerId);
            }

            String rentAgentId = InputValidatorUtil.fillDefaultPropertyValues(house.getRentAgentId());
            house.setRentAgentId(rentAgentId);

            String sellAgentId = InputValidatorUtil.fillDefaultPropertyValues(house.getSellAgentId());
            house.setSellAgentId(sellAgentId);

            String ownership = InputValidatorUtil.fillDefaultPropertyValues(house.getOwnership());
            house.setOwnership(ownership);

            String owners = InputValidatorUtil.fillDefaultPropertyValues(house.getOwners());
            house.setOwners(owners);

            String note = InputValidatorUtil.fillDefaultPropertyValues(house.getNote());
            house.setNote(note);

            String condition = InputValidatorUtil.fillDefaultPropertyValues(house.getCondition());
            house.setCondition(condition);

            String accessRoad = InputValidatorUtil.fillDefaultPropertyValues(house.getAccessRoad());
            house.setAccessRoad(accessRoad);

            String application = InputValidatorUtil.fillDefaultPropertyValues(house.getApplication());
            house.setApplication(application);

            ArrayList<String> indoorFeaturesArr = new ArrayList<>();
            for (DOSelect indoorFeature : house.getIndoorFeatures()) {
                if (indoorFeature.isSelected()) {
                    indoorFeaturesArr.add(indoorFeature.getName());
                }
            }
            house.setIndoorFeaturesArr(indoorFeaturesArr);

            ArrayList<String> otherAmenitiesArr = new ArrayList<>();
            for (DOSelect otherAmenity : house.getOtherAmenities()) {
                if (otherAmenity.isSelected()) {
                    otherAmenitiesArr.add(otherAmenity.getName());
                }
            }
            house.setOtherAmenitiesArr(otherAmenitiesArr);

            ArrayList<String> sportingAndRecreationalArr = new ArrayList<>();
            for (DOSelect sportingAndRecreational : house.getSportingAndRecreational()) {
                if (sportingAndRecreational.isSelected()) {
                    sportingAndRecreationalArr.add(sportingAndRecreational.getName());
                }
            }
            house.setSportingAndRecreationalArr(sportingAndRecreationalArr);

            String previewImageUrl = "";
            ArrayList<DODocument> attachedPhotos = house.getAttachedPhotos();
            if (attachedPhotos != null && !attachedPhotos.isEmpty()) {
                for (DODocument document : attachedPhotos) {
                    String documentId = InputValidatorUtil.validateStringProperty("Document Id", document.getDocumentId());
                    document.setDocumentId(documentId);

                    DODocument documentExists = daoDocument.get(documentId);
                    if (documentExists != null && document.getSortIndex() == 0) {
                        previewImageUrl = "/media?thumb=true&mediaId=" + documentId;
                    }
                }
            }
            house.setPreviewImageUrl(previewImageUrl);

            if (pid.isEmpty()) {
                pid = DAOIDGenerator.getId("house");
                name = pid + "-" + name;
            }
            house.setPid(pid);
            house.setName(name);

            int noOfBathRooms = 0;
            int noOfRooms = 0;

            for (DOHouseFloor floor : house.getFloors()) {
                noOfBathRooms += floor.getNoOfAttachedBathrooms();
                noOfRooms += floor.getNoOfBedRooms();
            }

            ArrayList<DOPredefinedDocument> predefinedDocuments = daoProperty.predefinedDocumentListByClassAndType(propertyClass, house.getRentOrSell());

            daoHouse.create(house, predefinedDocuments, noOfRooms, noOfBathRooms);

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
        IDAODocument daoDocument = daoFactory.getDocumentDAO();
        IDAOSeller daoSeller = daoFactory.getSellerDAO();
        try {

            if (house == null) {
                throw new InvalidInputException("Invalid input data");
            }

            String pid = InputValidatorUtil.validateStringProperty("Pid", house.getPid());
            house.setPid(pid);

            if (!daoHouse.isExistsById(pid)) {
                throw new DoesNotExistException("Pid does not exist. pid : " + pid);
            }

            String rentOrSell = InputValidatorUtil.validateStringProperty("Rent Or Sell", house.getRentOrSell()).toUpperCase();
            house.setRentOrSell(rentOrSell);

            switch (rentOrSell) {
                case DataUtil.TRANSACTION_TYPE_SELL:
                    if (house.getSellInformation() == null) {
                        throw new InvalidInputException("Invalid Sell Information.");
                    }
                    break;
                case DataUtil.TRANSACTION_TYPE_RENT:
                    if (house.getRentInformation() == null) {
                        throw new InvalidInputException("Invalid Rent Information.");
                    }
                    break;
                case DataUtil.TRANSACTION_TYPE_BOTH:
                    if (house.getRentInformation() == null) {
                        throw new InvalidInputException("Invalid Rent Information.");
                    }
                    if (house.getSellInformation() == null) {
                        throw new InvalidInputException("Invalid Sell Information.");
                    }
                    break;
                default:
                    throw new InvalidInputException("Invalid Rent Or Sell.");
            }

            String name = InputValidatorUtil.fillDefaultPropertyValues(house.getName());
            house.setName(name);

            String address = InputValidatorUtil.fillDefaultPropertyValues(house.getAddress());
            house.setAddress(address);

            String description = InputValidatorUtil.fillDefaultPropertyValues(house.getDescription());
            house.setDescription(description);

            String localAuthorityArea = InputValidatorUtil.fillDefaultPropertyValues(house.getLocalAuthorityArea());
            house.setLocalAuthorityArea(localAuthorityArea);

            String sellerId = InputValidatorUtil.validateStringProperty("Seller Id", house.getSellerId());
            house.setSellerId(sellerId);

            if (!daoSeller.isExistsById(sellerId)) {
                throw new DoesNotExistException("Seller does not exists. Seller Id : " + sellerId);
            }

            String rentAgentId = InputValidatorUtil.fillDefaultPropertyValues(house.getRentAgentId());
            house.setRentAgentId(rentAgentId);

            String sellAgentId = InputValidatorUtil.fillDefaultPropertyValues(house.getSellAgentId());
            house.setSellAgentId(sellAgentId);

            String ownership = InputValidatorUtil.fillDefaultPropertyValues(house.getOwnership());
            house.setOwnership(ownership);

            String owners = InputValidatorUtil.fillDefaultPropertyValues(house.getOwners());
            house.setOwners(owners);

            String note = InputValidatorUtil.fillDefaultPropertyValues(house.getNote());
            house.setNote(note);

            String condition = InputValidatorUtil.fillDefaultPropertyValues(house.getCondition());
            house.setCondition(condition);

            String accessRoad = InputValidatorUtil.fillDefaultPropertyValues(house.getAccessRoad());
            house.setAccessRoad(accessRoad);

            String application = InputValidatorUtil.fillDefaultPropertyValues(house.getApplication());
            house.setApplication(application);

            ArrayList<String> indoorFeaturesArr = new ArrayList<>();
            for (DOSelect indoorFeature : house.getIndoorFeatures()) {
                if (indoorFeature.isSelected()) {
                    indoorFeaturesArr.add(indoorFeature.getName());
                }
            }
            house.setIndoorFeaturesArr(indoorFeaturesArr);

            ArrayList<String> otherAmenitiesArr = new ArrayList<>();
            for (DOSelect otherAmenity : house.getOtherAmenities()) {
                if (otherAmenity.isSelected()) {
                    otherAmenitiesArr.add(otherAmenity.getName());
                }
            }

            house.setOtherAmenitiesArr(otherAmenitiesArr);

            ArrayList<String> sportingAndRecreationalArr = new ArrayList<>();
            for (DOSelect sportingAndRecreational : house.getSportingAndRecreational()) {
                if (sportingAndRecreational.isSelected()) {
                    sportingAndRecreationalArr.add(sportingAndRecreational.getName());
                }
            }
            house.setSportingAndRecreationalArr(sportingAndRecreationalArr);

            String previewImageUrl = "";
            ArrayList<DODocument> attachedPhotos = house.getAttachedPhotos();
            if (attachedPhotos != null && !attachedPhotos.isEmpty()) {
                for (DODocument document : attachedPhotos) {
                    String documentId = InputValidatorUtil.validateStringProperty("Document Id", document.getDocumentId());
                    document.setDocumentId(documentId);

                    DODocument documentExists = daoDocument.get(documentId);
                    if (documentExists != null && document.getSortIndex() == 0) {
                        previewImageUrl = "/media?thumb=true&mediaId=" + documentId;
                    }
                }
            }
            house.setPreviewImageUrl(previewImageUrl);

            int noOfBathRooms = 0;
            int noOfRooms = 0;

            for (DOHouseFloor floor : house.getFloors()) {
                noOfBathRooms += floor.getNoOfAttachedBathrooms();
                noOfRooms += floor.getNoOfBedRooms();
            }

            daoHouse.update(house, noOfRooms, noOfBathRooms);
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
    public DOHouse setStatus(String pid, String status) throws CustomException {

        daoHouse = daoFactory.getHouseDAO();
        IDAOProperty daoProperty = daoFactory.getPropertyDAO();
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

            return daoHouse.get(pid);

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
