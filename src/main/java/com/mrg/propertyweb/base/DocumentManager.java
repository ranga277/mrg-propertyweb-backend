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
import com.mrg.propertyweb.util.InputValidatorUtil;
import com.mrg.propertyweb.dataaccess.IDAOFactory;
import com.mrg.propertyweb.dbmanager.IDbFactory;
import com.mrg.propertyweb.service.IDocumentManager;
import com.mrg.propertyweb.dataaccess.IDAODocument;
import com.mrg.propertyweb.dataobject.DODocument;
import com.mrg.propertyweb.dataobject.DOListCountResult;
import com.mrg.propertyweb.util.DataUtil;
import com.mrg.propertyweb.util.FileUtil;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 *
 * @author Suranga
 */
public class DocumentManager implements IDocumentManager {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());

    IDbFactory dbFactory;
    IDAOFactory daoFactory;
    IDAODocument daoDocument;

    /**
     * Constructor
     *
     * @param db
     * @since 1.0
     */
    public DocumentManager(IDbFactory db) {
        this.dbFactory = db;
        daoFactory = new Neo4jDbDAOFactory(db);
    }

    /**
     * Create Document
     *
     * @param document
     * @param uploadedFileName
     * @param contentType
     * @return document details
     * @throws CustomException
     */
    @Override
    public DODocument create(DODocument document, String uploadedFileName, String contentType) throws CustomException {
        daoDocument = daoFactory.getDocumentDAO();
        try {
            //dbs.startTrananaction();
            if (document == null) {
                throw new InvalidInputException("Invalid input data");
            }

            String referenceId = InputValidatorUtil.fillDefaultPropertyValues(document.getReferenceId());
            document.setReferenceId(referenceId);

            String type = InputValidatorUtil.validateStringProperty("Type", document.getType());
            document.setType(type);

            String mediaType = InputValidatorUtil.fillDefaultPropertyValues(document.getMediaType());
            document.setMediaType(mediaType);

            String name = InputValidatorUtil.fillDefaultPropertyValues(document.getName());
            document.setName(name);

            String description = InputValidatorUtil.fillDefaultPropertyValues(document.getDescription());
            document.setDescription(description);

            String remark = InputValidatorUtil.fillDefaultPropertyValues(document.getRemark());
            document.setRemark(remark);

            String documentId = UUID.randomUUID().toString();
            document.setDocumentId(documentId);
            if (name.isEmpty()) {
                document.setName(documentId);
            }
            document.setReceived(false);

            daoDocument.create(document);

            if (uploadedFileName != null) {
                uploadedFileName = InputValidatorUtil.validateStringProperty("Uploaded File Name", uploadedFileName);

                contentType = InputValidatorUtil.validateStringProperty("Content Type", contentType);

                if (!daoDocument.isExistsById(documentId)) {
                    throw new DoesNotExistException("Document does not exist. Document Id : " + documentId);
                }

                File file = new File(uploadedFileName);
                String[] contentTypeData = contentType.split("/");
                String imageSource = DataUtil.MEDIA_BASE_PATH + "/" + documentId + "/" + documentId + "." + contentTypeData[1];
                FileUtil.copyFile(file, imageSource);
                if (contentTypeData[0].equals("image")) {
                    String thumbnailSource = DataUtil.MEDIA_BASE_PATH + "/" + documentId + "/thumb/" + documentId + ".png";
                    FileUtil.createThumbnail(file, thumbnailSource);
                }
                daoDocument.receive(documentId, mediaType);
            }

            DODocument documentData = daoDocument.get(documentId);

            return documentData;

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * Update Document
     *
     * @param document
     * @return document details
     * @throws CustomException
     */
    @Override
    public DODocument update(DODocument document) throws CustomException {
        daoDocument = daoFactory.getDocumentDAO();
        try {
            if (document == null) {
                throw new InvalidInputException("Invalid input data");
            }

            String documentId = InputValidatorUtil.validateStringProperty("Document Id", document.getDocumentId());
            document.setDocumentId(documentId);

            if (!daoDocument.isExistsById(documentId)) {
                throw new DoesNotExistException("Document does not exist. Document Id : " + documentId);
            }

            String referenceId = InputValidatorUtil.fillDefaultPropertyValues(document.getReferenceId());
            document.setReferenceId(referenceId);

            String type = InputValidatorUtil.validateStringProperty("Type", document.getType());
            document.setType(type);

            String mediaType = InputValidatorUtil.fillDefaultPropertyValues(document.getMediaType());
            document.setMediaType(mediaType);

            String name = InputValidatorUtil.fillDefaultPropertyValues(document.getName());
            document.setName(name);

            String description = InputValidatorUtil.fillDefaultPropertyValues(document.getDescription());
            document.setDescription(description);

            String remark = InputValidatorUtil.fillDefaultPropertyValues(document.getRemark());
            document.setRemark(remark);

            daoDocument.update(document);

            DODocument documentData = daoDocument.get(documentId);

            return documentData;

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * Accept Document
     *
     * @param documentId
     * @return
     * @throws CustomException
     */
    @Override
    public DODocument accept(String documentId) throws CustomException {

        daoDocument = daoFactory.getDocumentDAO();
        try {

            documentId = InputValidatorUtil.validateStringProperty("Document Id", documentId);

            if (!daoDocument.isExistsById(documentId)) {
                throw new DoesNotExistException("Document does not exist. Document Id : " + documentId);
            }

            DODocument documentResult = daoDocument.get(documentId);

            if (!documentResult.isReceived()) {
                throw new DoesNotExistException("Document does not received. Document Id : " + documentId);
            }

            if (documentResult.isAccepted()) {
                throw new AlreadyExistException("Document already accepted. Document Id : " + documentId);
            }

            daoDocument.accept(documentId);
            DODocument documentData = daoDocument.get(documentId);

            return documentData;

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * Reject Document
     *
     * @param documentId
     * @return
     * @throws CustomException
     */
    @Override
    public DODocument reject(String documentId, String remark) throws CustomException {

        daoDocument = daoFactory.getDocumentDAO();
        try {

            documentId = InputValidatorUtil.validateStringProperty("Document Id", documentId);

            remark = InputValidatorUtil.fillDefaultPropertyValues(remark);

            if (!daoDocument.isExistsById(documentId)) {
                throw new DoesNotExistException("Document does not exist. Document Id : " + documentId);
            }

            DODocument documentResult = daoDocument.get(documentId);

            if (!documentResult.isReceived()) {
                throw new DoesNotExistException("Document does not received. Document Id : " + documentId);
            }

            if (documentResult.isAccepted()) {
                throw new AlreadyExistException("Document already accepted. Document Id : " + documentId);
            }

            daoDocument.reject(documentId, remark);
            DODocument documentData = daoDocument.get(documentId);

            return documentData;

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * get Document details
     *
     * @param documentId
     * @return document details
     * @throws CustomException
     */
    @Override
    public DODocument get(String documentId) throws CustomException {

        daoDocument = daoFactory.getDocumentDAO();
        try {

            documentId = InputValidatorUtil.validateStringProperty("Document Id", documentId);

            if (!daoDocument.isExistsById(documentId)) {
                throw new DoesNotExistException("Document Id does not exist. Document Id : " + documentId);
            }
            return daoDocument.get(documentId);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * delete document
     *
     * @param documentId
     * @throws CustomException
     */
    @Override
    public void delete(String documentId) throws CustomException {

        daoDocument = daoFactory.getDocumentDAO();
        try {

            documentId = InputValidatorUtil.validateStringProperty("Document Id", documentId);

            if (!daoDocument.isExistsById(documentId)) {
                throw new DoesNotExistException("Document Id does not exist. Document Id : " + documentId);
            }
            DODocument document = daoDocument.get(documentId);
            if (document.isReceived()) {
                FileUtil.deleteFile(DataUtil.MEDIA_BASE_PATH + "/" + documentId);
            }
            daoDocument.delete(documentId);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * get document list
     *
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return document list
     * @throws CustomException
     */
    @Override
    public ArrayList<DODocument> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException {

        daoDocument = daoFactory.getDocumentDAO();
        try {

            if (skip <= 0) {
                skip = 0;
            }
            if (limit <= 0) {
                limit = 20;
            }

            return daoDocument.list(skip, limit, filterData, orderFields, isDescending);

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
     * get document count
     *
     * @param filterData
     * @return document count
     * @throws CustomException
     */
    @Override
    public DOListCountResult count(List<DOPropertyFilter> filterData) throws CustomException {

        daoDocument = daoFactory.getDocumentDAO();
        DOListCountResult countResult = new DOListCountResult();
        try {

            countResult.setCount(daoDocument.count(filterData));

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
     * Upload document
     *
     * @param documentId
     * @param uploadedFileName
     * @param contentType
     * @param mediaType
     * @return
     * @throws CustomException
     */
    @Override
    public DODocument upload(String documentId, String uploadedFileName, String contentType, String mediaType) throws CustomException {
        daoDocument = daoFactory.getDocumentDAO();
        try {

            documentId = InputValidatorUtil.validateStringProperty("Document Id", documentId);

            uploadedFileName = InputValidatorUtil.validateStringProperty("Uploaded File Name", uploadedFileName);

            contentType = InputValidatorUtil.validateStringProperty("Content Type", contentType);

            mediaType = InputValidatorUtil.fillDefaultPropertyValues(mediaType);

            if (!daoDocument.isExistsById(documentId)) {
                throw new DoesNotExistException("Document does not exist. Document Id : " + documentId);
            }

            File file = new File(uploadedFileName);
            String[] contentTypeData = contentType.split("/");
            String imageSource = DataUtil.MEDIA_BASE_PATH + "/" + documentId + "/" + documentId + "." + contentTypeData[1];
            FileUtil.copyFile(file, imageSource);

            if (contentTypeData[0].equals("image")) {
                String thumbnailSource = DataUtil.MEDIA_BASE_PATH + "/" + documentId + "/thumb/" + documentId + ".png";
                FileUtil.createThumbnail(file, thumbnailSource);
            }

            daoDocument.receive(documentId, mediaType);
            DODocument documentData = daoDocument.get(documentId);

            return documentData;

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    @Override
    public void setStatus(String documentId, String status) throws CustomException {
        daoDocument = daoFactory.getDocumentDAO();
        try {
            if (!daoDocument.isExistsById(documentId)) {
                throw new DoesNotExistException("Document does not exist. Document ID: " + documentId);
            }
            status = InputValidatorUtil.validateStringProperty("status", status);
            status = status.toUpperCase();
            DODocument document = daoDocument.get(documentId);
            boolean isValid = isValidTransition(document.getStatus(), status);
            if (!isValid) {
                throw new InvalidInputException("Action not allowed in current status.");
            }
            daoDocument.setDocumentStatus(documentId, status);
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
            case DataUtil.STATUS_REPLACED:
                return to.equals(DataUtil.STATUS_VERIFIED) || to.equals(DataUtil.STATUS_REJECTED);
            case DataUtil.STATUS_REJECTED:
                return to.equals(DataUtil.STATUS_REPLACED);
            default:
                return false;
        }
    }

    @Override
    public void clear(String documentId) throws CustomException {
        daoDocument = daoFactory.getDocumentDAO();
        try {

            documentId = InputValidatorUtil.validateStringProperty("Document Id", documentId);

            if (!daoDocument.isExistsById(documentId)) {
                throw new DoesNotExistException("Document does not exist. Document Id : " + documentId);
            }
            DODocument document = daoDocument.get(documentId);
            if (document.isReceived()) {
                FileUtil.deleteFile(DataUtil.MEDIA_BASE_PATH + "/" + documentId);
                daoDocument.clear(documentId);
            }

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

}
