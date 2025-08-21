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
import com.mrg.propertyweb.dataaccess.util.DAOIDGenerator;
import com.mrg.propertyweb.dataobject.DOApartmentProject;
import com.mrg.propertyweb.dataobject.DODocument;
import com.mrg.propertyweb.dataobject.DOPredefinedDocument;
import com.mrg.propertyweb.service.IApartmentUnitManager;
import com.mrg.propertyweb.util.DataUtil;

/**
 *
 * @author Suranga
 */
public class ApartmentUnitManager implements IApartmentUnitManager {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());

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
    public DOApartmentUnit create(String userId, DOApartmentUnit apartmentUnit) throws CustomException {
        daoApartment = daoFactory.getApartmentUnitDAO();
        IDAODocument daoDocument = daoFactory.getDocumentDAO();
        IDAOSeller daoSeller = daoFactory.getSellerDAO();
        IDAOProperty daoProperty = daoFactory.getPropertyDAO();
        IDAOApartmentProject daoApartmentProject = daoFactory.getApartmentProjectDAO();
        try {
            if (apartmentUnit == null) {
                throw new InvalidInputException("Invalid input data");
            }
            String prefix = "";

            String propertyClass = DataUtil.PROPERTY_CLASS_APARTMENT;
            apartmentUnit.setPropertyClass(propertyClass);

            //String category = InputValidatorUtil.validateStringProperty("Category", apartmentUnit.getCategory());
            //apartmentUnit.setCategory(category);
            String rentOrSell = InputValidatorUtil.validateStringProperty("Rent Or Sell", apartmentUnit.getRentOrSell()).toUpperCase();
            apartmentUnit.setRentOrSell(rentOrSell);

            switch (rentOrSell) {
                case DataUtil.TRANSACTION_TYPE_SELL:
                    if (apartmentUnit.getSellInformation() == null) {
                        throw new InvalidInputException("Invalid Sell Information.");
                    }
                    prefix = DataUtil.PREFIX_APARTMENT_SELL;
                    break;
                case DataUtil.TRANSACTION_TYPE_RENT:
                    if (apartmentUnit.getRentInformation() == null) {
                        throw new InvalidInputException("Invalid Rent Information.");
                    }
                    prefix = DataUtil.PREFIX_APARTMENT_RENT;
                    break;
                /*
                case DataUtil.TRANSACTION_TYPE_BOTH:
                    if (apartmentUnit.getRentInformation() == null) {
                        throw new InvalidInputException("Invalid Rent Information.");
                    }
                    if (apartmentUnit.getSellInformation() == null) {
                        throw new InvalidInputException("Invalid Sell Information.");
                    }
                    break;*/
                default:
                    throw new InvalidInputException("Invalid Rent Or Sell.");
            }

            if (apartmentUnit.getData() == null) {
                apartmentUnit.setData(new com.google.gson.JsonObject());
            }
            if (apartmentUnit.getSourceData() == null) {
                apartmentUnit.setSourceData(new com.google.gson.JsonObject());
            }
            String projectId = InputValidatorUtil.validateStringProperty("projectId", apartmentUnit.getProjectId());

            if (!daoApartmentProject.isExistsById(projectId)) {
                throw new DoesNotExistException("Apartment Project does not exists. Apartment Project Id : " + projectId);
            }
            apartmentUnit.setProjectId(projectId);

            DOApartmentProject apartmentProject = daoApartmentProject.get(projectId);
            apartmentUnit.setLocationLatitude(apartmentProject.getLocationLatitude());
            apartmentUnit.setLocationLongitude(apartmentProject.getLocationLongitude());
            apartmentUnit.setLocationCity(apartmentProject.getLocationCity());
            apartmentUnit.setDistrict(apartmentProject.getDistrict());
            apartmentUnit.setProvince(apartmentProject.getProvince());
            apartmentUnit.setDsDivision(apartmentProject.getDsDivision());

            String propertyId = InputValidatorUtil.fillDefaultPropertyValues(apartmentUnit.getPropertyId());

            if (!propertyId.isEmpty()) {
                if (daoApartment.isExistsByPropertyId(propertyId)) {
                    throw new AlreadyExistException("Property Id Already Exist. Property Id : " + propertyId);
                }
                if (propertyId.length() > 2) {
                    String projectIdNumber = propertyId.substring(2, propertyId.length());
                    int maxNumber = Integer.parseInt(projectIdNumber);
                    if (!DAOIDGenerator.isValidId("apartmentUnit", prefix, maxNumber)) {
                        throw new InvalidInputException("Invalid Property Id. Property Id : " + propertyId);
                    }
                }

            }
            apartmentUnit.setPropertyId(propertyId);
            apartmentUnit.setPrefix(prefix);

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

            //String views = InputValidatorUtil.fillDefaultPropertyValues(apartmentUnit.getViews());
            //apartmentUnit.setViews(views);
            String occupation = InputValidatorUtil.fillDefaultPropertyValues(apartmentUnit.getOccupation());
            apartmentUnit.setOccupation(occupation);

            ArrayList<DODocument> layouts = apartmentUnit.getUnitLayouts();
            if (layouts != null && !layouts.isEmpty()) {
                for (DODocument document : layouts) {
                    String documentId = InputValidatorUtil.validateStringProperty("Document Id", document.getDocumentId());
                    document.setDocumentId(documentId);

                    if (!daoDocument.isExistsById(documentId)) {
                        throw new DoesNotExistException("Document Id does not exist in layouts. Document Id : " + documentId);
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
                    if (documentExists == null) {
                        throw new DoesNotExistException("Document Id does not exist in attachedPhotos. Document Id : " + documentId);
                    }

                    if (document.getSortIndex() == 0) {
                        previewImageUrl = "/media?thumb=true&mediaId=" + documentId;
                    }

                }
            }
            apartmentUnit.setPreviewImageUrl(previewImageUrl);

            ArrayList<DODocument> attachedVideos = apartmentUnit.getAttachedVideos();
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

            ArrayList<DOPredefinedDocument> predefinedDocuments = daoProperty.predefinedDocumentListByClassAndType(propertyClass, apartmentUnit.getRentOrSell());

            apartmentUnit.setStatus(DataUtil.STATUS_REGISTERED);
            String pid = daoApartment.create(userId, apartmentUnit, predefinedDocuments);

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
         IDAOProperty daoProperty = daoFactory.getPropertyDAO();

        try {
             String propertyClass = DataUtil.PROPERTY_CLASS_APARTMENT;

            if (apartmentUnit == null) {
                throw new InvalidInputException("Invalid input data");
            }
            String prefix = "";
            String pid = InputValidatorUtil.validateStringProperty("Pid", apartmentUnit.getPid());
            apartmentUnit.setPid(pid);

            if (!daoApartment.isExistsById(pid)) {
                throw new DoesNotExistException("Pid does not exist. pid : " + pid);
            }
            DOApartmentUnit propertyData = daoApartment.get(pid);

            String rentOrSell = InputValidatorUtil.validateStringProperty("Rent Or Sell", apartmentUnit.getRentOrSell()).toUpperCase();
            apartmentUnit.setRentOrSell(rentOrSell);

            if (apartmentUnit.getData() == null) {
                apartmentUnit.setData(new com.google.gson.JsonObject());
            }
            if (apartmentUnit.getSourceData() == null) {
                apartmentUnit.setSourceData(new com.google.gson.JsonObject());
            }
            switch (rentOrSell) {
                case DataUtil.TRANSACTION_TYPE_SELL:
                    if (apartmentUnit.getSellInformation() == null) {
                        throw new InvalidInputException("Invalid Sell Information.");
                    }
                    prefix = DataUtil.PREFIX_APARTMENT_SELL;
                    break;
                case DataUtil.TRANSACTION_TYPE_RENT:
                    if (apartmentUnit.getRentInformation() == null) {
                        throw new InvalidInputException("Invalid Rent Information.");
                    }
                    prefix = DataUtil.PREFIX_APARTMENT_RENT;
                    break;
                /*
                case DataUtil.TRANSACTION_TYPE_BOTH:
                    if (apartmentUnit.getRentInformation() == null) {
                        throw new InvalidInputException("Invalid Rent Information.");
                    }
                    if (apartmentUnit.getSellInformation() == null) {
                        throw new InvalidInputException("Invalid Sell Information.");
                    }
                    break;*/
                default:
                    throw new InvalidInputException("Invalid Rent Or Sell.");
            }

            String projectId = InputValidatorUtil.validateStringProperty("projectId", apartmentUnit.getProjectId());

            if (!daoApartmentProject.isExistsById(projectId)) {
                throw new DoesNotExistException("Apartment Project does not exists. Apartment Project Id : " + projectId);
            }
            apartmentUnit.setProjectId(projectId);

            DOApartmentProject apartmentProject = daoApartmentProject.get(projectId);
            apartmentUnit.setLocationLatitude(apartmentProject.getLocationLatitude());
            apartmentUnit.setLocationLongitude(apartmentProject.getLocationLongitude());
            apartmentUnit.setLocationCity(apartmentProject.getLocationCity());
            apartmentUnit.setDistrict(apartmentProject.getDistrict());
            apartmentUnit.setProvince(apartmentProject.getProvince());
            apartmentUnit.setDsDivision(apartmentProject.getDsDivision());

            String propertyId = InputValidatorUtil.validateStringProperty("Property Id", apartmentUnit.getPropertyId());

            if (!propertyData.getPropertyId().equals(propertyId)) {
                if (daoApartment.isExistsByPropertyId(propertyId)) {
                    throw new AlreadyExistException("Property Id Already Exist. Property Id : " + propertyId);
                }
                if (propertyId.length() > 2) {
                    String projectIdNumber = propertyId.substring(2, propertyId.length());
                    int maxNumber = Integer.parseInt(projectIdNumber);
                    if (!DAOIDGenerator.isValidId("apartmentUnit", prefix, maxNumber)) {
                        throw new InvalidInputException("Invalid Property Id. Property Id : " + propertyId);
                    }
                }
            }

            apartmentUnit.setPropertyId(propertyId);
            apartmentUnit.setPrefix(prefix);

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

          

            String note = InputValidatorUtil.fillDefaultPropertyValues(apartmentUnit.getNote());
            apartmentUnit.setNote(note);

            String unitDirection = InputValidatorUtil.fillDefaultPropertyValues(apartmentUnit.getUnitDirection());
            apartmentUnit.setUnitDirection(unitDirection);

            String condition = InputValidatorUtil.fillDefaultPropertyValues(apartmentUnit.getCondition());
            apartmentUnit.setCondition(condition);

            //String views = InputValidatorUtil.fillDefaultPropertyValues(apartmentUnit.getViews());
            //apartmentUnit.setViews(views);
            String occupation = InputValidatorUtil.fillDefaultPropertyValues(apartmentUnit.getOccupation());
            apartmentUnit.setOccupation(occupation);
             ArrayList<DOPredefinedDocument> predefinedDocuments = daoProperty.predefinedDocumentListByClassAndType(propertyClass, apartmentUnit.getRentOrSell());

            ArrayList<DODocument> layouts = apartmentUnit.getUnitLayouts();
            if (layouts != null && !layouts.isEmpty()) {
                for (DODocument document : layouts) {
                    String documentId = InputValidatorUtil.validateStringProperty("Document Id", document.getDocumentId());
                    document.setDocumentId(documentId);

                    if (!daoDocument.isExistsById(documentId)) {
                        throw new DoesNotExistException("Document Id does not exist in layouts. Document Id : " + documentId);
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

                    if (documentExists == null) {
                        throw new DoesNotExistException("Document Id does not exist in attachedPhotos. Document Id : " + documentId);
                    }
                    if (document.getSortIndex() == 0) {
                        previewImageUrl = "/media?thumb=true&mediaId=" + documentId;
                    }
                }
            }
            apartmentUnit.setPreviewImageUrl(previewImageUrl);
            ArrayList<DODocument> attachedVideos = apartmentUnit.getAttachedVideos();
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
            daoApartment.update(apartmentUnit, predefinedDocuments);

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

            return daoApartment.advancedFilterList(skip, limit, filterData, orderFields, isDescending);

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

            countResult.setCount(daoApartment.advancedFilterCount(filterData));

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
