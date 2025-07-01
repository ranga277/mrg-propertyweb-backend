/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.base;

import com.mrg.propertyweb.dataaccess.IDAOAgent;
import com.mrg.propertyweb.filters.DOPropertyFilter;
import com.mrg.propertyweb.exceptions.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.mrg.propertyweb.dataaccess.Neo4jDbDAOFactory;
import com.mrg.propertyweb.util.InputValidatorUtil;
import com.mrg.propertyweb.dataaccess.IDAOFactory;
import com.mrg.propertyweb.dbmanager.IDbFactory;
import com.mrg.propertyweb.service.ICommunicationTrailManager;
import com.mrg.propertyweb.dataaccess.IDAOCommunicationTrail;
import com.mrg.propertyweb.dataaccess.IDAODocument;
import com.mrg.propertyweb.dataaccess.IDAOProperty;
import com.mrg.propertyweb.dataobject.DOAgentCallRecording;
import com.mrg.propertyweb.dataobject.DOCommunicationTrail;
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
 * @author Yohan
 */
public class CommunicationTrailManager implements ICommunicationTrailManager {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());

    IDAOFactory daoFactory;
    IDAOCommunicationTrail daoCommunicationTrail;

    /**
     * Constructor
     *
     * @param db
     * @since 1.0
     */
    public CommunicationTrailManager(IDbFactory db) {
        daoFactory = new Neo4jDbDAOFactory(db);
    }

    /**
     * Create Communication Trail
     *
     * @param communicationTrail
     * @return communicationTrail details
     * @throws CustomException
     */
    @Override
    public DOCommunicationTrail create(DOCommunicationTrail communicationTrail) throws CustomException {
        daoCommunicationTrail = daoFactory.getCommunicationTrailDAO();
        IDAODocument daoDocument = daoFactory.getDocumentDAO();
        try {
            if (communicationTrail == null) {
                throw new InvalidInputException("Invalid input data");
            }

            String propertyId = InputValidatorUtil.validateStringProperty("Property Id", communicationTrail.getPropertyId());
            communicationTrail.setPropertyId(propertyId);

            String type = InputValidatorUtil.validateStringProperty("Type", communicationTrail.getType());
            communicationTrail.setType(type);

            if (!daoCommunicationTrail.isPropertyExistsById(propertyId)) {
                throw new DoesNotExistException("Property does not exist. Property Id : " + propertyId);
            }

            String comment = InputValidatorUtil.fillDefaultPropertyValues(communicationTrail.getComment());
            communicationTrail.setComment(comment);

            String ownerId = InputValidatorUtil.fillDefaultPropertyValues(communicationTrail.getOwnerId());
            communicationTrail.setOwnerId(ownerId);

            String ownerName = InputValidatorUtil.fillDefaultPropertyValues(communicationTrail.getOwnerName());
            communicationTrail.setOwnerName(ownerName);

            String action = InputValidatorUtil.fillDefaultPropertyValues(communicationTrail.getAction());
            communicationTrail.setAction(action);

            if (communicationTrail.getAttachments() != null && !communicationTrail.getAttachments().isEmpty()) {

                ArrayList<DODocument> documents = communicationTrail.getAttachments();
                if (documents != null && !documents.isEmpty()) {
                    for (DODocument document : documents) {
                        String documentId = InputValidatorUtil.validateStringProperty("Document Id", document.getDocumentId());
                        document.setDocumentId(documentId);

                        if (!daoDocument.isExistsById(documentId)) {
                            throw new DoesNotExistException("Document Id does not exist. Document Id : " + documentId);
                        }
                    }

                }

            }

            String communicationTrailId = daoCommunicationTrail.create(communicationTrail);

            DOCommunicationTrail communicationTrailData = daoCommunicationTrail.get(communicationTrailId);

            return communicationTrailData;

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * Update Communication Trail
     *
     * @param communicationTrail
     * @return communicationTrail details
     * @throws CustomException
     */
    @Override
    public DOCommunicationTrail update(DOCommunicationTrail communicationTrail) throws CustomException {

        daoCommunicationTrail = daoFactory.getCommunicationTrailDAO();
        IDAODocument daoDocument = daoFactory.getDocumentDAO();
        try {

            if (communicationTrail == null) {
                throw new InvalidInputException("Invalid input data");
            }

            String communicationTrailId = InputValidatorUtil.validateStringProperty("Communication Trail Id", communicationTrail.getCommunicationTrailId());
            communicationTrail.setCommunicationTrailId(communicationTrailId);

            String type = InputValidatorUtil.validateStringProperty("Type", communicationTrail.getType());
            communicationTrail.setType(type);

            String comment = InputValidatorUtil.fillDefaultPropertyValues(communicationTrail.getComment());
            communicationTrail.setComment(comment);

            String ownerId = InputValidatorUtil.fillDefaultPropertyValues(communicationTrail.getOwnerId());
            communicationTrail.setOwnerId(ownerId);

            String ownerName = InputValidatorUtil.fillDefaultPropertyValues(communicationTrail.getOwnerName());
            communicationTrail.setOwnerName(ownerName);

            String action = InputValidatorUtil.fillDefaultPropertyValues(communicationTrail.getAction());
            communicationTrail.setAction(action);

            if (!daoCommunicationTrail.isExistsById(communicationTrailId)) {
                throw new DoesNotExistException("Communication Trail Id does not exist. Communication Trail Id : " + communicationTrailId);
            }

            if (communicationTrail.getAttachments() != null && !communicationTrail.getAttachments().isEmpty()) {

                ArrayList<DODocument> documents = communicationTrail.getAttachments();
                if (documents != null && !documents.isEmpty()) {
                    for (DODocument document : documents) {
                        String documentId = InputValidatorUtil.validateStringProperty("Document Id", document.getDocumentId());
                        document.setDocumentId(documentId);

                        if (!daoDocument.isExistsById(documentId)) {
                            throw new DoesNotExistException("Document Id does not exist. Document Id : " + documentId);
                        }
                    }

                }

            }

            daoCommunicationTrail.update(communicationTrail);
            DOCommunicationTrail communicationTrailData = daoCommunicationTrail.get(communicationTrailId);

            return communicationTrailData;

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * get Communication Trail details
     *
     * @param communicationTrailId
     * @return communicationTrail details
     * @throws CustomException
     */
    @Override
    public DOCommunicationTrail get(String communicationTrailId) throws CustomException {

        daoCommunicationTrail = daoFactory.getCommunicationTrailDAO();
        try {

            communicationTrailId = InputValidatorUtil.validateStringProperty("Communication Trail Id", communicationTrailId);

            if (!daoCommunicationTrail.isExistsById(communicationTrailId)) {
                throw new DoesNotExistException("Communication Trail Id does not exist. Communication Trail Id : " + communicationTrailId);
            }
            return daoCommunicationTrail.get(communicationTrailId);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * delete Communication Trail
     *
     * @param communicationTrailId
     * @throws CustomException
     */
    @Override
    public void delete(String communicationTrailId) throws CustomException {

        daoCommunicationTrail = daoFactory.getCommunicationTrailDAO();
        try {

            communicationTrailId = InputValidatorUtil.validateStringProperty("Communication Trail Id", communicationTrailId);

            if (!daoCommunicationTrail.isExistsById(communicationTrailId)) {
                throw new DoesNotExistException("Communication Trail Id does not exist. Communication Trail Id : " + communicationTrailId);
            }
            daoCommunicationTrail.delete(communicationTrailId);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * get Communication Trail list
     *
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return communicationTrail list
     * @throws CustomException
     */
    @Override
    public ArrayList<DOCommunicationTrail> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException {

        daoCommunicationTrail = daoFactory.getCommunicationTrailDAO();
        try {

            if (skip <= 0) {
                skip = 0;
            }
            if (limit <= 0) {
                limit = 20;
            }

            return daoCommunicationTrail.list(skip, limit, filterData, orderFields, isDescending);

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
     * get Communication Trail count
     *
     * @param filterData
     * @return communicationTrail count
     * @throws CustomException
     */
    @Override
    public DOListCountResult count(List<DOPropertyFilter> filterData) throws CustomException {

        daoCommunicationTrail = daoFactory.getCommunicationTrailDAO();
        DOListCountResult countResult = new DOListCountResult();
        try {

            countResult.setCount(daoCommunicationTrail.count(filterData));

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
    public ArrayList<DOCommunicationTrail> listByProperty(String propertyId, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException {

        daoCommunicationTrail = daoFactory.getCommunicationTrailDAO();
        IDAOProperty daoProperty = daoFactory.getPropertyDAO();
        try {

            propertyId = InputValidatorUtil.validateStringProperty("Property Id", propertyId);
            if (!daoProperty.isExistsById(propertyId)) {
                throw new DoesNotExistException("Property Id does not exist. Property Id : " + propertyId);
            }
            return daoCommunicationTrail.listByProperty(propertyId, filterData, orderFields, isDescending);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    @Override
    public DOListCountResult countByProperty(String propertyId, List<DOPropertyFilter> filterData) throws CustomException {
        daoCommunicationTrail = daoFactory.getCommunicationTrailDAO();
        IDAOProperty daoProperty = daoFactory.getPropertyDAO();
        DOListCountResult countResult = new DOListCountResult();
        try {

            propertyId = InputValidatorUtil.validateStringProperty("Property Id", propertyId);
            if (!daoProperty.isExistsById(propertyId)) {
                throw new DoesNotExistException("Property Id does not exist. Property Id : " + propertyId);
            }
            countResult.setCount(daoCommunicationTrail.countByProperty(propertyId, filterData));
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
     * Agent Recording Upload
     *
     * @param callRecording
     * @param uploadedFileName
     * @param contentType
     * @param fileName
     * @return AgentCallRecording
     * @throws CustomException
     */
    @Override
    public DOAgentCallRecording agentRecordingUpload(DOAgentCallRecording callRecording, String uploadedFileName, String contentType, String fileName) throws CustomException {
        daoCommunicationTrail = daoFactory.getCommunicationTrailDAO();
        try {
            if (callRecording == null) {
                throw new InvalidInputException("Invalid input data");
            }

            String agentId = InputValidatorUtil.validateStringProperty("Agent Id", callRecording.getAgentId());
            callRecording.setAgentId(agentId);

            String mobileNumber = InputValidatorUtil.validateStringProperty("Mobile Number", callRecording.getMobileNumber());
            callRecording.setMobileNumber(mobileNumber);

            String contactName = InputValidatorUtil.fillDefaultPropertyValues(callRecording.getContactName());
            callRecording.setContactName(contactName);

            String note = InputValidatorUtil.fillDefaultPropertyValues(callRecording.getNote());
            callRecording.setNote(note);

            String callRecordingId = UUID.randomUUID().toString();
            callRecording.setRecordingId(callRecordingId);

            if (uploadedFileName != null) {
                uploadedFileName = InputValidatorUtil.validateStringProperty("Uploaded File Name", uploadedFileName);

                contentType = InputValidatorUtil.validateStringProperty("Content Type", contentType);

                File file = new File(uploadedFileName);
                String[] contentTypeData = contentType.split("/");
                String[] fName = fileName.split("\\.");
                String callRecordingSource = "/recordings/" + agentId + "/" + fName[0] + "." + contentTypeData[1];
                FileUtil.copyFile(file, DataUtil.MEDIA_BASE_PATH + callRecordingSource);
                callRecording.setRecording(callRecordingSource);
            }

            daoCommunicationTrail.agentRecordingUpload(callRecording);
            return daoCommunicationTrail.getAgentCallRecording(callRecordingId);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * Agent Recording List
     *
     * @param agentId
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return Agent Recording List
     * @throws CustomException
     */
    @Override
    public ArrayList<DOAgentCallRecording> agentRecordingList(String agentId, int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException {

        daoCommunicationTrail = daoFactory.getCommunicationTrailDAO();
        IDAOAgent daoAgent = daoFactory.getAgentDAO();
        try {

            agentId = InputValidatorUtil.validateStringProperty("Agent Id", agentId);
            if (!agentId.equals(DataUtil.TYPE_ALL)) {
                if (!daoAgent.isExistsById(agentId)) {
                    throw new DoesNotExistException("Agent Id does not exist. Agent Id : " + agentId);
                }
            }

            if (skip <= 0) {
                skip = 0;
            }
            if (limit <= 0) {
                limit = 20;
            }

            return daoCommunicationTrail.agentCallRecordingList(agentId, skip, limit, filterData, orderFields, isDescending);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    @Override
    public DOListCountResult agentRecordingCount(String agentId, List<DOPropertyFilter> filterData) throws CustomException {
        daoCommunicationTrail = daoFactory.getCommunicationTrailDAO();
        IDAOAgent daoAgent = daoFactory.getAgentDAO();
        DOListCountResult countResult = new DOListCountResult();
        try {

            agentId = InputValidatorUtil.validateStringProperty("Agent Id", agentId);
            if (!agentId.equals(DataUtil.TYPE_ALL)) {
                if (!daoAgent.isExistsById(agentId)) {
                    throw new DoesNotExistException("Agent Id does not exist. Agent Id : " + agentId);
                }
            }
            countResult.setCount(daoCommunicationTrail.agentCallRecordingCount(agentId, filterData));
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
     * Agent Recording Attach
     *
     * @param recordingId
     * @param attach
     * @return AgentCallRecording
     * @throws CustomException
     */
    @Override
    public DOAgentCallRecording agentRecordingAttach(String recordingId, boolean attach, String type) throws CustomException {
        daoCommunicationTrail = daoFactory.getCommunicationTrailDAO();
        try {

            recordingId = InputValidatorUtil.validateStringProperty("Recording Id", recordingId);
            if (!daoCommunicationTrail.isAgentCallRecordingExists(recordingId)) {
                throw new DoesNotExistException("Recording Id does not exist. Recording Id : " + recordingId);
            }

            daoCommunicationTrail.agentCallRecordingAttach(recordingId, attach, type);
            return daoCommunicationTrail.getAgentCallRecording(recordingId);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

}
