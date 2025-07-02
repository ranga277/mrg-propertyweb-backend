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
import com.mrg.propertyweb.dataaccess.IDAOHouse;
import com.mrg.propertyweb.dbmanager.IDbFactory;
import com.mrg.propertyweb.service.ILandManager;
import com.mrg.propertyweb.dataobject.DOLand;
import com.mrg.propertyweb.dataobject.DOListCountResult;
import java.util.ArrayList;
import java.util.List;
import com.mrg.propertyweb.dataaccess.IDAOLand;
import com.mrg.propertyweb.dataaccess.IDAOProperty;
import com.mrg.propertyweb.dataaccess.IDAOSeller;
import com.mrg.propertyweb.dataaccess.util.DAOIDGenerator;
import com.mrg.propertyweb.dataobject.DODocument;
import com.mrg.propertyweb.dataobject.DOHouse;
import com.mrg.propertyweb.dataobject.DOPredefinedDocument;
import com.mrg.propertyweb.util.DataUtil;
import com.mrg.propertyweb.util.JsonUtil;

/**
 *
 * @author Suranga
 */
public class LandManager implements ILandManager {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());

    IDAOFactory daoFactory;
    IDAOLand daoLand;

    /**
     * Constructor
     *
     * @param db
     * @since 1.0
     */
    public LandManager(IDbFactory db) {
        daoFactory = new Neo4jDbDAOFactory(db);
    }

    /**
     * Create Land
     *
     * @param land
     * @return property details
     * @throws CustomException
     */
    @Override
    public DOLand create(String userId, DOLand land) throws CustomException {
        daoLand = daoFactory.getLandDAO();
        IDAODocument daoDocument = daoFactory.getDocumentDAO();
        IDAOSeller daoSeller = daoFactory.getSellerDAO();
        IDAOProperty daoProperty = daoFactory.getPropertyDAO();
        IDAOHouse daoHouse = daoFactory.getHouseDAO();
        try {
            if (land == null) {
                throw new InvalidInputException("Invalid input data");
            }
            String prefix = "";
            String housePrefix = "";
            String propertyClass = DataUtil.PROPERTY_CLASS_LAND;
            land.setPropertyClass(propertyClass);
            if (land.getData() == null) {
                land.setData(new com.google.gson.JsonObject());
            }
            if (land.getSourceData() == null) {
                land.setSourceData(new com.google.gson.JsonObject());
            }
            //String category = InputValidatorUtil.validateStringProperty("Category", land.getCategory());
            //land.setCategory(category);
            String rentOrSell = InputValidatorUtil.validateStringProperty("Rent Or Sell", land.getRentOrSell()).toUpperCase();
            land.setRentOrSell(rentOrSell);

            switch (rentOrSell) {
                case DataUtil.TRANSACTION_TYPE_SELL:
                    if (land.getSellInformation() == null) {
                        throw new InvalidInputException("Invalid Sell Information.");
                    }
                    prefix = DataUtil.PREFIX_LAND_SELL;
                    housePrefix = DataUtil.PREFIX_HOUSE_SELL;
                    break;
                case DataUtil.TRANSACTION_TYPE_RENT:
                    if (land.getRentInformation() == null) {
                        throw new InvalidInputException("Invalid Rent Information.");
                    }
                    prefix = DataUtil.PREFIX_LAND_RENT;
                    housePrefix = DataUtil.PREFIX_HOUSE_RENT;
                    break;
                /*case DataUtil.TRANSACTION_TYPE_BOTH:
                    if (land.getRentInformation() == null) {
                        throw new InvalidInputException("Invalid Rent Information.");
                    }
                    if (land.getSellInformation() == null) {
                        throw new InvalidInputException("Invalid Sell Information.");
                    }
                    break;*/
                default:
                    throw new InvalidInputException("Invalid Rent Or Sell.");
            }

            String propertyId = InputValidatorUtil.fillDefaultPropertyValues(land.getPropertyId());

            if (!propertyId.isEmpty()) {
                if (daoProperty.isExistsByPropertyId(propertyId)) {
                    throw new AlreadyExistException("Property Id Already Exist. Property Id : " + propertyId);
                }

                if (propertyId.length() > 2) {
                    String projectIdNumber = propertyId.substring(2, propertyId.length());
                    int maxNumber = Integer.parseInt(projectIdNumber);
                    if (!DAOIDGenerator.isValidId("land", prefix, maxNumber)) {
                        throw new InvalidInputException("Invalid Property Id. Property Id : " + propertyId);
                    }
                }
            } else {
                propertyId = DAOIDGenerator.getId("land", prefix, DataUtil.FORMAT_5);
            }

            land.setPropertyId(propertyId);
            land.setPrefix(prefix);

            String name = InputValidatorUtil.fillDefaultPropertyValues(land.getName());
            land.setName(name);

            String description = InputValidatorUtil.fillDefaultPropertyValues(land.getDescription());
            land.setDescription(description);

            String localAuthorityArea = InputValidatorUtil.fillDefaultPropertyValues(land.getLocalAuthorityArea());
            land.setLocalAuthorityArea(localAuthorityArea);

            String sellerId = InputValidatorUtil.validateStringProperty("Seller Id", land.getSellerId());
            land.setSellerId(sellerId);

            if (!daoSeller.isExistsById(sellerId)) {
                throw new DoesNotExistException("Seller does not exists. Seller Id : " + sellerId);
            }

            String rentAgentId = InputValidatorUtil.fillDefaultPropertyValues(land.getRentAgentId());
            land.setRentAgentId(rentAgentId);

            String sellAgentId = InputValidatorUtil.fillDefaultPropertyValues(land.getSellAgentId());
            land.setSellAgentId(sellAgentId);

            String ownership = InputValidatorUtil.fillDefaultPropertyValues(land.getOwnership());
            land.setOwnership(ownership);

            String owners = InputValidatorUtil.fillDefaultPropertyValues(land.getOwners());
            land.setOwners(owners);

            String note = InputValidatorUtil.fillDefaultPropertyValues(land.getNote());
            land.setNote(note);

            String previewImageUrl = "";
            ArrayList<DODocument> attachedPhotos = land.getAttachedPhotos();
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
            land.setPreviewImageUrl(previewImageUrl);

            ArrayList<DODocument> attachedVideos = land.getAttachedVideos();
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

            ArrayList<DOPredefinedDocument> predefinedDocuments = daoProperty.predefinedDocumentListByClassAndType(propertyClass, land.getRentOrSell());
            land.setStatus(DataUtil.STATUS_REGISTERED);

            if (land.isHouseAtLandValue()) {

                DOHouse house = JsonUtil.convertLandToHouse(land);
                house.setStatus(DataUtil.STATUS_INCOMPLETED);
                house.setPropertyClass(DataUtil.PROPERTY_CLASS_HOUSE);
                house.setPrefix(housePrefix);
                String housePropertyId = DAOIDGenerator.getId("house", housePrefix, DataUtil.FORMAT_5);
                house.setPropertyId(housePropertyId);
                house.setHouseAtLandValue(true);
                String referencePid = daoHouse.create(userId, house, new ArrayList<>(), 0, 0);
                land.setReferencePid(referencePid);
                land.setReferencePropertyId(housePropertyId);
            }

            String pid = daoLand.create(userId, land, predefinedDocuments);

            DOLand propertyData = daoLand.get(pid);

            if (land.isHouseAtLandValue()) {
                DOHouse houseData = daoHouse.get(propertyData.getReferencePid());
                houseData.setReferencePid(pid);
                houseData.setReferencePropertyId(propertyData.getPropertyId());
                daoHouse.updateReference(houseData);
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
     * Update Land
     *
     * @param land
     * @return property details
     * @throws CustomException
     */
    @Override
    public DOLand update(String userId, DOLand land) throws CustomException {

        daoLand = daoFactory.getLandDAO();
        IDAODocument daoDocument = daoFactory.getDocumentDAO();
        IDAOSeller daoSeller = daoFactory.getSellerDAO();
        IDAOProperty daoProperty = daoFactory.getPropertyDAO();
        try {

            if (land == null) {
                throw new InvalidInputException("Invalid input data");
            }
            String prefix = "";
            String housePrefix = "";
            String pid = InputValidatorUtil.validateStringProperty("Pid", land.getPid());
            land.setPid(pid);

            if (!daoProperty.isExistsById(pid)) {
                throw new DoesNotExistException("Pid does not exist. pid : " + pid);
            }

            if (land.getData() == null) {
                land.setData(new com.google.gson.JsonObject());
            }
            if (land.getSourceData() == null) {
                land.setSourceData(new com.google.gson.JsonObject());
            }
            DOLand landData = daoLand.get(pid);

            String rentOrSell = InputValidatorUtil.validateStringProperty("Rent Or Sell", land.getRentOrSell()).toUpperCase();
            land.setRentOrSell(rentOrSell);

            switch (rentOrSell) {
                case DataUtil.TRANSACTION_TYPE_SELL:
                    if (land.getSellInformation() == null) {
                        throw new InvalidInputException("Invalid Sell Information.");
                    }
                    prefix = DataUtil.PREFIX_LAND_SELL;
                    housePrefix = DataUtil.PREFIX_HOUSE_SELL;
                    break;
                case DataUtil.TRANSACTION_TYPE_RENT:
                    if (land.getRentInformation() == null) {
                        throw new InvalidInputException("Invalid Rent Information.");
                    }
                    prefix = DataUtil.PREFIX_LAND_RENT;
                    housePrefix = DataUtil.PREFIX_HOUSE_RENT;
                    break;
                /*case DataUtil.TRANSACTION_TYPE_BOTH:
                    if (land.getRentInformation() == null) {
                        throw new InvalidInputException("Invalid Rent Information.");
                    }
                    if (land.getSellInformation() == null) {
                        throw new InvalidInputException("Invalid Sell Information.");
                    }
                    break;*/
                default:
                    throw new InvalidInputException("Invalid Rent Or Sell.");
            }

            String propertyId = InputValidatorUtil.validateStringProperty("Property Id", land.getPropertyId());

            if (!landData.getPropertyId().equals(propertyId)) {
                if (daoProperty.isExistsByPropertyId(propertyId)) {
                    throw new AlreadyExistException("Property Id Already Exist. Property Id : " + propertyId);
                }

                if (propertyId.length() > 2) {
                    String projectIdNumber = propertyId.substring(2, propertyId.length());
                    int maxNumber = Integer.parseInt(projectIdNumber);
                    if (!DAOIDGenerator.isValidId("land", prefix, maxNumber)) {
                        throw new InvalidInputException("Invalid Property Id. Property Id : " + propertyId);
                    }
                }
            }
            land.setPropertyId(propertyId);

            String name = InputValidatorUtil.fillDefaultPropertyValues(land.getName());
            land.setName(name);

            String description = InputValidatorUtil.fillDefaultPropertyValues(land.getDescription());
            land.setDescription(description);

            String localAuthorityArea = InputValidatorUtil.fillDefaultPropertyValues(land.getLocalAuthorityArea());
            land.setLocalAuthorityArea(localAuthorityArea);

            String sellerId = InputValidatorUtil.validateStringProperty("Seller Id", land.getSellerId());
            land.setSellerId(sellerId);

            if (!daoSeller.isExistsById(sellerId)) {
                throw new DoesNotExistException("Seller does not exists. Seller Id : " + sellerId);
            }

            String rentAgentId = InputValidatorUtil.fillDefaultPropertyValues(land.getRentAgentId());
            land.setRentAgentId(rentAgentId);

            String sellAgentId = InputValidatorUtil.fillDefaultPropertyValues(land.getSellAgentId());
            land.setSellAgentId(sellAgentId);

            String ownership = InputValidatorUtil.fillDefaultPropertyValues(land.getOwnership());
            land.setOwnership(ownership);

            String owners = InputValidatorUtil.fillDefaultPropertyValues(land.getOwners());
            land.setOwners(owners);

            String note = InputValidatorUtil.fillDefaultPropertyValues(land.getNote());
            land.setNote(note);

            String previewImageUrl = "";
            ArrayList<DODocument> attachedPhotos = land.getAttachedPhotos();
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
            land.setPreviewImageUrl(previewImageUrl);

            ArrayList<DODocument> attachedVideos = land.getAttachedVideos();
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

            if (land.isHouseAtLandValue()) {
                if (!landData.isHouseAtLandValue()) {
                    IDAOHouse daoHouse = daoFactory.getHouseDAO();
                    DOHouse house = JsonUtil.convertLandToHouse(land);
                    house.setStatus(DataUtil.STATUS_INCOMPLETED);
                    house.setPropertyClass(DataUtil.PROPERTY_CLASS_HOUSE);
                    house.setPrefix(housePrefix);
                    String housePropertyId = DAOIDGenerator.getId("house", housePrefix, DataUtil.FORMAT_5);
                    house.setPropertyId(housePropertyId);
                    house.setHouseAtLandValue(true);
                    house.setReferencePid(pid);
                    house.setReferencePropertyId(land.getPropertyId());

                    String referencePid = daoHouse.create(userId, house, new ArrayList<>(), 0, 0);
                    land.setReferencePid(referencePid);
                    land.setReferencePropertyId(housePropertyId);
                }
            } else {
                if (landData.isHouseAtLandValue()) {
                    throw new InvalidInputException("Invalid House At Land Value.");
                }
            }

            daoLand.update(land);

            if (land.getStatus().equals(DataUtil.STATUS_INCOMPLETED)) {
                daoProperty.setStatus(pid, DataUtil.STATUS_REGISTERED);
            }

            return daoLand.get(pid);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * get land details
     *
     * @param pid
     * @return property details
     * @throws CustomException
     */
    @Override
    public DOLand get(String pid) throws CustomException {

        daoLand = daoFactory.getLandDAO();
        try {

            pid = InputValidatorUtil.validateStringProperty("pid", pid);

            if (!daoLand.isExistsById(pid)) {
                throw new DoesNotExistException("Pid does not exist. pid : " + pid);
            }
            return daoLand.get(pid);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * delete land
     *
     * @param pid
     * @return true/false deleted or not
     * @throws CustomException
     */
    @Override
    public boolean delete(String pid) throws CustomException {

        daoLand = daoFactory.getLandDAO();
        try {

            pid = InputValidatorUtil.validateStringProperty("Pid", pid);

            if (!daoLand.isExistsById(pid)) {
                throw new DoesNotExistException("Pid does not exist. Pid : " + pid);
            }
            boolean result = daoLand.delete(pid);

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
     * get land list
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
    public ArrayList<DOLand> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException {

        daoLand = daoFactory.getLandDAO();
        try {

            if (skip <= 0) {
                skip = 0;
            }
            if (limit <= 0) {
                limit = 20;
            }

            return daoLand.advancedFilterList(skip, limit, filterData, orderFields, isDescending);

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
     * get land count
     *
     * @param filterData
     * @return property count
     * @throws CustomException
     */
    @Override
    public DOListCountResult count(List<DOPropertyFilter> filterData) throws CustomException {

        daoLand = daoFactory.getLandDAO();
        DOListCountResult countResult = new DOListCountResult();
        try {

            countResult.setCount(daoLand.advancedFilterCount(filterData));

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
