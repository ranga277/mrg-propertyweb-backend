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
import com.mrg.propertyweb.dataobject.DOPredefinedDocument;
import com.mrg.propertyweb.util.DataUtil;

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
        try {
            if (land == null) {
                throw new InvalidInputException("Invalid input data");
            }

            String propertyClass = DataUtil.PROPERTY_CLASS_LAND;
            land.setPropertyClass(propertyClass);

            //String category = InputValidatorUtil.validateStringProperty("Category", land.getCategory());
            //land.setCategory(category);
            String rentOrSell = InputValidatorUtil.validateStringProperty("Rent Or Sell", land.getRentOrSell()).toUpperCase();
            land.setRentOrSell(rentOrSell);

            switch (rentOrSell) {
                case DataUtil.TRANSACTION_TYPE_SELL:
                    if (land.getSellInformation() == null) {
                        throw new InvalidInputException("Invalid Sell Information.");
                    }
                    break;
                case DataUtil.TRANSACTION_TYPE_RENT:
                    if (land.getRentInformation() == null) {
                        throw new InvalidInputException("Invalid Rent Information.");
                    }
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

            String pid = InputValidatorUtil.fillDefaultPropertyValues(land.getPid());

            String name = InputValidatorUtil.fillDefaultPropertyValues(land.getName());

            String address = InputValidatorUtil.fillDefaultPropertyValues(land.getAddress());
            land.setAddress(address);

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

//            String condition = InputValidatorUtil.fillDefaultPropertyValues(land.getCondition());
//            land.setCondition(condition);
//
//            String accessRoad = InputValidatorUtil.fillDefaultPropertyValues(land.getAccessRoad());
//            land.setAccessRoad(accessRoad);
//
//            String application = InputValidatorUtil.fillDefaultPropertyValues(land.getApplication());
//            land.setApplication(application);
//
//            ArrayList<String> indoorFeaturesArr = new ArrayList<>();
//            for (DOSelect indoorFeature : land.getIndoorFeatures()) {
//                if (indoorFeature.isSelected()) {
//                    indoorFeaturesArr.add(indoorFeature.getName());
//                }
//            }
//            land.setIndoorFeaturesArr(indoorFeaturesArr);
//
//            ArrayList<String> otherAmenitiesArr = new ArrayList<>();
//            for (DOSelect otherAmenity : land.getOtherAmenities()) {
//                if (otherAmenity.isSelected()) {
//                    otherAmenitiesArr.add(otherAmenity.getName());
//                }
//            }
//            land.setOtherAmenitiesArr(otherAmenitiesArr);
//
//            ArrayList<String> sportingAndRecreationalArr = new ArrayList<>();
//            for (DOSelect sportingAndRecreational : land.getSportingAndRecreational()) {
//                if (sportingAndRecreational.isSelected()) {
//                    sportingAndRecreationalArr.add(sportingAndRecreational.getName());
//                }
//            }
//            land.setSportingAndRecreationalArr(sportingAndRecreationalArr);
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

            if (pid.isEmpty()) {
                pid = DAOIDGenerator.getId("land");
                name = pid + "-" + name;
            }
            land.setPid(pid);
            land.setName(name);

            ArrayList<DOPredefinedDocument> predefinedDocuments = daoProperty.predefinedDocumentListByClassAndType(propertyClass, land.getRentOrSell());

            daoLand.create(userId, land, predefinedDocuments);

            DOLand propertyData = daoLand.get(pid);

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
    public DOLand update(DOLand land) throws CustomException {

        daoLand = daoFactory.getLandDAO();
        IDAODocument daoDocument = daoFactory.getDocumentDAO();
        IDAOSeller daoSeller = daoFactory.getSellerDAO();
        try {

            if (land == null) {
                throw new InvalidInputException("Invalid input data");
            }

            String pid = InputValidatorUtil.validateStringProperty("Pid", land.getPid());
            land.setPid(pid);

            if (!daoLand.isExistsById(pid)) {
                throw new DoesNotExistException("Pid does not exist. pid : " + pid);
            }

            String rentOrSell = InputValidatorUtil.validateStringProperty("Rent Or Sell", land.getRentOrSell()).toUpperCase();
            land.setRentOrSell(rentOrSell);

            switch (rentOrSell) {
                case DataUtil.TRANSACTION_TYPE_SELL:
                    if (land.getSellInformation() == null) {
                        throw new InvalidInputException("Invalid Sell Information.");
                    }
                    break;
                case DataUtil.TRANSACTION_TYPE_RENT:
                    if (land.getRentInformation() == null) {
                        throw new InvalidInputException("Invalid Rent Information.");
                    }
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

            String name = InputValidatorUtil.fillDefaultPropertyValues(land.getName());
            land.setName(name);

            String address = InputValidatorUtil.fillDefaultPropertyValues(land.getAddress());
            land.setAddress(address);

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

//            String condition = InputValidatorUtil.fillDefaultPropertyValues(land.getCondition());
//            land.setCondition(condition);
//
//            String accessRoad = InputValidatorUtil.fillDefaultPropertyValues(land.getAccessRoad());
//            land.setAccessRoad(accessRoad);
//
//            String application = InputValidatorUtil.fillDefaultPropertyValues(land.getApplication());
//            land.setApplication(application);
//
//            ArrayList<String> indoorFeaturesArr = new ArrayList<>();
//            for (DOSelect indoorFeature : land.getIndoorFeatures()) {
//                if (indoorFeature.isSelected()) {
//                    indoorFeaturesArr.add(indoorFeature.getName());
//                }
//            }
//            land.setIndoorFeaturesArr(indoorFeaturesArr);
//
//            ArrayList<String> otherAmenitiesArr = new ArrayList<>();
//            for (DOSelect otherAmenity : land.getOtherAmenities()) {
//                if (otherAmenity.isSelected()) {
//                    otherAmenitiesArr.add(otherAmenity.getName());
//                }
//            }
//
//            land.setOtherAmenitiesArr(otherAmenitiesArr);
//
//            ArrayList<String> sportingAndRecreationalArr = new ArrayList<>();
//            for (DOSelect sportingAndRecreational : land.getSportingAndRecreational()) {
//                if (sportingAndRecreational.isSelected()) {
//                    sportingAndRecreationalArr.add(sportingAndRecreational.getName());
//                }
//            }
//            land.setSportingAndRecreationalArr(sportingAndRecreationalArr);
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

            daoLand.update(land);
            DOLand propertyData = daoLand.get(pid);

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

            return daoLand.list(skip, limit, filterData, orderFields, isDescending);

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

            countResult.setCount(daoLand.count(filterData));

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
