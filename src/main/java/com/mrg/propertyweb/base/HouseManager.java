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
import com.mrg.propertyweb.dataaccess.IDAOLand;
import com.mrg.propertyweb.dataaccess.IDAOProperty;
import com.mrg.propertyweb.dataaccess.IDAOSeller;
import com.mrg.propertyweb.dataaccess.util.DAOIDGenerator;
import com.mrg.propertyweb.dataobject.DODocument;
import com.mrg.propertyweb.dataobject.DOHouseFloor;
import com.mrg.propertyweb.dataobject.DOLand;
import com.mrg.propertyweb.dataobject.DOPredefinedDocument;
import com.mrg.propertyweb.util.DataUtil;
import com.mrg.propertyweb.util.JsonUtil;

/**
 *
 * @author Suranga
 */
public class HouseManager implements IHouseManager {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());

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
    public DOHouse create(String userId, DOHouse house) throws CustomException {
        daoHouse = daoFactory.getHouseDAO();
        IDAODocument daoDocument = daoFactory.getDocumentDAO();
        IDAOSeller daoSeller = daoFactory.getSellerDAO();
        IDAOProperty daoProperty = daoFactory.getPropertyDAO();
        IDAOLand daoLand = daoFactory.getLandDAO();
        try {
            if (house == null) {
                throw new InvalidInputException("Invalid input data");
            }
            String prefix = "";
            String landPrefix = "";
            String propertyClass = DataUtil.PROPERTY_CLASS_HOUSE;
            house.setPropertyClass(propertyClass);

            if (house.getData() == null) {
                house.setData(new com.google.gson.JsonObject());
            }

            if (house.getSourceData() == null) {
                house.setSourceData(new com.google.gson.JsonObject());
            }

            //String category = InputValidatorUtil.validateStringProperty("Category", house.getCategory());
            //house.setCategory(category);
            String rentOrSell = InputValidatorUtil.validateStringProperty("Rent Or Sell", house.getRentOrSell()).toUpperCase();
            house.setRentOrSell(rentOrSell);

            switch (rentOrSell) {
                case DataUtil.TRANSACTION_TYPE_SELL:
                    if (house.getSellInformation() == null) {
                        throw new InvalidInputException("Invalid Sell Information.");
                    }
                    prefix = DataUtil.PREFIX_HOUSE_SELL;
                    landPrefix = DataUtil.PREFIX_LAND_SELL;
                    break;
                case DataUtil.TRANSACTION_TYPE_RENT:
                    if (house.getRentInformation() == null) {
                        throw new InvalidInputException("Invalid Rent Information.");
                    }
                    prefix = DataUtil.PREFIX_HOUSE_RENT;
                    landPrefix = DataUtil.PREFIX_LAND_RENT;
                    break;
                /*case DataUtil.TRANSACTION_TYPE_BOTH:
                    if (house.getRentInformation() == null) {
                        throw new InvalidInputException("Invalid Rent Information.");
                    }
                    if (house.getSellInformation() == null) {
                        throw new InvalidInputException("Invalid Sell Information.");
                    }
                    break;*/
                default:
                    throw new InvalidInputException("Invalid Rent Or Sell.");
            }

            //String pid = InputValidatorUtil.fillDefaultPropertyValues(house.getPid());
            String propertyId = InputValidatorUtil.fillDefaultPropertyValues(house.getPropertyId());

            if (!propertyId.isEmpty()) {
                if (daoProperty.isExistsByPropertyId(propertyId)) {
                    throw new AlreadyExistException("Property Id Already Exist. Property Id : " + propertyId);
                }
                if (propertyId.length() > 2) {
                    String projectIdNumber = propertyId.substring(2, propertyId.length());
                    int maxNumber = Integer.parseInt(projectIdNumber);
                    if (!DAOIDGenerator.isValidId("house", prefix, maxNumber)) {
                        throw new InvalidInputException("Invalid Property Id. Property Id : " + propertyId);
                    }
                }
            } else {
                propertyId = DAOIDGenerator.getId("house", prefix, DataUtil.FORMAT_5);
            }
            house.setPropertyId(propertyId);
            house.setPrefix(prefix);

            //String name = InputValidatorUtil.fillDefaultPropertyValues(house.getName());
            // house.setName(name);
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

           

            String note = InputValidatorUtil.fillDefaultPropertyValues(house.getNote());
            house.setNote(note);

            String condition = InputValidatorUtil.fillDefaultPropertyValues(house.getCondition());
            house.setCondition(condition);

            String accessRoad = InputValidatorUtil.fillDefaultPropertyValues(house.getAccessRoad());
            house.setAccessRoad(accessRoad);

            //String application = InputValidatorUtil.fillDefaultPropertyValues(house.getApplication());
            //house.setApplication(application);
            if (house.getLivingAndCommonAreas() == null) {
                house.setLivingAndCommonAreas(new com.google.gson.JsonArray());
            }
            if (house.getBedroomsAndBathrooms() == null) {
                house.setBedroomsAndBathrooms(new com.google.gson.JsonArray());
            }
            if (house.getKitchenAndDining() == null) {
                house.setKitchenAndDining(new com.google.gson.JsonArray());
            }
            if (house.getLaundryAndStorage() == null) {
                house.setLaundryAndStorage(new com.google.gson.JsonArray());
            }
            if (house.getStaffAndServiceQuarters() == null) {
                house.setStaffAndServiceQuarters(new com.google.gson.JsonArray());
            }
            if (house.getSecurityAndSafety() == null) {
                house.setSecurityAndSafety(new com.google.gson.JsonArray());
            }
            if (house.getUtilityAndTechnology() == null) {
                house.setUtilityAndTechnology(new com.google.gson.JsonArray());
            }
            if (house.getAdditionalFeatures() == null) {
                house.setAdditionalFeatures(new com.google.gson.JsonArray());
            }
            if (house.getOutdoorAndInfrastructure() == null) {
                house.setOutdoorAndInfrastructure(new com.google.gson.JsonArray());
            }

            String previewImageUrl = "";
            ArrayList<DODocument> attachedPhotos = house.getAttachedPhotos();
            if (attachedPhotos != null && !attachedPhotos.isEmpty()) {
                for (DODocument document : attachedPhotos) {
                    String documentId = InputValidatorUtil.validateStringProperty("Document Id", document.getDocumentId());
                    document.setDocumentId(documentId);

                    DODocument documentExists = daoDocument.get(documentId);

                    if (documentExists == null) {
                        throw new DoesNotExistException("Document Id does not exist in attachedPhotos. Document Id : " + documentId);
                    }
                    if (document.getSortIndex() == 0) {
                        previewImageUrl = "/media?thumb=true&mediaId=" + documentId;
                    }
                }
            }
            house.setPreviewImageUrl(previewImageUrl);

            ArrayList<DODocument> attachedVideos = house.getAttachedVideos();
            if (attachedVideos != null && !attachedVideos.isEmpty()) {
                for (DODocument document : attachedVideos) {
                    String documentId = InputValidatorUtil.validateStringProperty("Document Id", document.getDocumentId());
                    document.setDocumentId(documentId);

                    DODocument documentExists = daoDocument.get(documentId);
                    if (documentExists == null) {
                        throw new DoesNotExistException("Document Id does not exist in attachedVideos. Document Id : " + documentId);
                    }

                }
            }

            int noOfBathrooms = 0;
            int noOfRooms = 0;

            for (DOHouseFloor floor : house.getFloors()) {
                noOfBathrooms += floor.getNoOfAttachedBathrooms();
                noOfRooms += floor.getNoOfBedRooms();
            }

            ArrayList<DOPredefinedDocument> predefinedDocuments = daoProperty.predefinedDocumentListByClassAndType(propertyClass, house.getRentOrSell());
            house.setStatus(DataUtil.STATUS_REGISTERED);

            if (house.isHouseAtLandValue()) {

                DOLand land = JsonUtil.convertHouseToLand(house);
                land.setStatus(DataUtil.STATUS_INCOMPLETED);
                land.setPropertyClass(DataUtil.PROPERTY_CLASS_LAND);
                land.setPrefix(landPrefix);
                String landPropertyId = DAOIDGenerator.getId("land", landPrefix, DataUtil.FORMAT_5);
                land.setPropertyId(landPropertyId);
                land.setHouseAtLandValue(true);
                String referencePid = daoLand.create(userId, land, new ArrayList<>());
                house.setReferencePid(referencePid);
                house.setReferencePropertyId(landPropertyId);
            }

            String pid = daoHouse.create(userId, house, predefinedDocuments, noOfRooms, noOfBathrooms);

            DOHouse propertyData = daoHouse.get(pid);

            if (house.isHouseAtLandValue()) {
                DOLand landData = daoLand.get(propertyData.getReferencePid());
                landData.setReferencePid(pid);
                landData.setReferencePropertyId(propertyData.getPropertyId());
                daoLand.updateReference(landData);
            }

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
    public DOHouse update(String userId, DOHouse house) throws CustomException {
         
        String propertyClass = DataUtil.PROPERTY_CLASS_HOUSE;
        daoHouse = daoFactory.getHouseDAO();
        IDAODocument daoDocument = daoFactory.getDocumentDAO();
        IDAOSeller daoSeller = daoFactory.getSellerDAO();
        IDAOProperty daoProperty = daoFactory.getPropertyDAO();
        try {

            if (house == null) {
                throw new InvalidInputException("Invalid input data");
            }
            String prefix = "";
            String landPrefix = "";
            String pid = InputValidatorUtil.validateStringProperty("Pid", house.getPid());
            house.setPid(pid);

            if (!daoProperty.isExistsById(pid)) {
                throw new DoesNotExistException("Pid does not exist. pid : " + pid);
            }

            DOHouse houseData = daoHouse.get(pid);

            String rentOrSell = InputValidatorUtil.validateStringProperty("Rent Or Sell", house.getRentOrSell()).toUpperCase();
            house.setRentOrSell(rentOrSell);

            if (house.getData() == null) {
                house.setData(new com.google.gson.JsonObject());
            }
            if (house.getSourceData() == null) {
                house.setSourceData(new com.google.gson.JsonObject());
            }
            switch (rentOrSell) {
                case DataUtil.TRANSACTION_TYPE_SELL:
                    if (house.getSellInformation() == null) {
                        throw new InvalidInputException("Invalid Sell Information.");
                    }
                    prefix = DataUtil.PREFIX_HOUSE_SELL;
                    landPrefix = DataUtil.PREFIX_LAND_SELL;
                    break;
                case DataUtil.TRANSACTION_TYPE_RENT:
                    if (house.getRentInformation() == null) {
                        throw new InvalidInputException("Invalid Rent Information.");
                    }
                    prefix = DataUtil.PREFIX_HOUSE_RENT;
                    landPrefix = DataUtil.PREFIX_LAND_RENT;
                    break;
                /*case DataUtil.TRANSACTION_TYPE_BOTH:
                    if (house.getRentInformation() == null) {
                        throw new InvalidInputException("Invalid Rent Information.");
                    }
                    if (house.getSellInformation() == null) {
                        throw new InvalidInputException("Invalid Sell Information.");
                    }
                    break;*/
                default:
                    throw new InvalidInputException("Invalid Rent Or Sell.");
            }

            String propertyId = InputValidatorUtil.validateStringProperty("Property Id", house.getPropertyId());

            if (!houseData.getPropertyId().equals(propertyId)) {
                if (daoProperty.isExistsByPropertyId(propertyId)) {
                    throw new AlreadyExistException("Property Id Already Exist. Property Id : " + propertyId);
                }

                if (propertyId.length() > 2) {
                    String projectIdNumber = propertyId.substring(2, propertyId.length());
                    int maxNumber = Integer.parseInt(projectIdNumber);
                    if (!DAOIDGenerator.isValidId("house", prefix, maxNumber)) {
                        throw new InvalidInputException("Invalid Property Id. Property Id : " + propertyId);
                    }
                }
            }
            house.setPropertyId(propertyId);
            house.setPrefix(prefix);

            String name = InputValidatorUtil.fillDefaultPropertyValues(house.getName());
            house.setName(name);

            //String address = InputValidatorUtil.fillDefaultPropertyValues(house.getAddress());
            //house.setAddress(address);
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

        

            String note = InputValidatorUtil.fillDefaultPropertyValues(house.getNote());
            house.setNote(note);

            String condition = InputValidatorUtil.fillDefaultPropertyValues(house.getCondition());
            house.setCondition(condition);

            String accessRoad = InputValidatorUtil.fillDefaultPropertyValues(house.getAccessRoad());
            house.setAccessRoad(accessRoad);

            //String application = InputValidatorUtil.fillDefaultPropertyValues(house.getApplication());
            //house.setApplication(application);
            if (house.getLivingAndCommonAreas() == null) {
                house.setLivingAndCommonAreas(new com.google.gson.JsonArray());
            }
            if (house.getBedroomsAndBathrooms() == null) {
                house.setBedroomsAndBathrooms(new com.google.gson.JsonArray());
            }
            if (house.getKitchenAndDining() == null) {
                house.setKitchenAndDining(new com.google.gson.JsonArray());
            }
            if (house.getLaundryAndStorage() == null) {
                house.setLaundryAndStorage(new com.google.gson.JsonArray());
            }
            if (house.getStaffAndServiceQuarters() == null) {
                house.setStaffAndServiceQuarters(new com.google.gson.JsonArray());
            }
            if (house.getSecurityAndSafety() == null) {
                house.setSecurityAndSafety(new com.google.gson.JsonArray());
            }
            if (house.getUtilityAndTechnology() == null) {
                house.setUtilityAndTechnology(new com.google.gson.JsonArray());
            }
            if (house.getAdditionalFeatures() == null) {
                house.setAdditionalFeatures(new com.google.gson.JsonArray());
            }
            if (house.getOutdoorAndInfrastructure() == null) {
                house.setOutdoorAndInfrastructure(new com.google.gson.JsonArray());
            }

            String previewImageUrl = "";
            ArrayList<DODocument> attachedPhotos = house.getAttachedPhotos();
            if (attachedPhotos != null && !attachedPhotos.isEmpty()) {
                for (DODocument document : attachedPhotos) {
                    String documentId = InputValidatorUtil.validateStringProperty("Document Id", document.getDocumentId());
                    document.setDocumentId(documentId);

                    DODocument documentExists = daoDocument.get(documentId);

                    if (documentExists == null) {
                        throw new DoesNotExistException("Document Id does not exist in attachedPhotos. Document Id : " + documentId);
                    }
                    if (document.getSortIndex() == 0) {
                        previewImageUrl = "/media?thumb=true&mediaId=" + documentId;
                    }
                }
            }
            house.setPreviewImageUrl(previewImageUrl);

            ArrayList<DODocument> attachedVideos = house.getAttachedVideos();
            if (attachedVideos != null && !attachedVideos.isEmpty()) {
                for (DODocument document : attachedVideos) {
                    String documentId = InputValidatorUtil.validateStringProperty("Document Id", document.getDocumentId());
                    document.setDocumentId(documentId);

                    DODocument documentExists = daoDocument.get(documentId);
                    if (documentExists == null) {
                        throw new DoesNotExistException("Document Id does not exist in attachedVideos. Document Id : " + documentId);
                    }

                }
            }

            int noOfBathrooms = 0;
            int noOfRooms = 0;

            for (DOHouseFloor floor : house.getFloors()) {
                noOfBathrooms += floor.getNoOfAttachedBathrooms();
                noOfRooms += floor.getNoOfBedRooms();
            }
            ArrayList<DOPredefinedDocument> predefinedDocuments = daoProperty.predefinedDocumentListByClassAndType(propertyClass, house.getRentOrSell());
            if (house.isHouseAtLandValue()) {
                if (!houseData.isHouseAtLandValue()) {
                    IDAOLand daoLand = daoFactory.getLandDAO();
                    DOLand land = JsonUtil.convertHouseToLand(house);
                    land.setStatus(DataUtil.STATUS_INCOMPLETED);
                    land.setPropertyClass(DataUtil.PROPERTY_CLASS_LAND);
                    land.setPrefix(landPrefix);
                    String landPropertyId = DAOIDGenerator.getId("land", landPrefix, DataUtil.FORMAT_5);
                    land.setPropertyId(landPropertyId);
                    land.setHouseAtLandValue(true);
                    land.setReferencePid(pid);
                    land.setReferencePropertyId(house.getPropertyId());

                    String referencePid = daoLand.create(userId, land, new ArrayList<>());
                    house.setReferencePid(referencePid);
                    house.setReferencePropertyId(landPropertyId);
                }
            } else {
                if (houseData.isHouseAtLandValue()) {
                    throw new InvalidInputException("Invalid House At Land Value.");
                }
            }

            daoHouse.update(house, noOfRooms, noOfBathrooms, predefinedDocuments);

            if (house.getStatus().equals(DataUtil.STATUS_INCOMPLETED)) {
                daoProperty.setStatus(pid, DataUtil.STATUS_REGISTERED);
            }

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

            return daoHouse.advancedFilterList(skip, limit, filterData, orderFields, isDescending);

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

            countResult.setCount(daoHouse.advancedFilterCount(filterData));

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
