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
import com.mrg.propertyweb.service.IAgentManager;
import com.mrg.propertyweb.dataaccess.IDAOAgent;
import com.mrg.propertyweb.dataaccess.IDAODocument;
import com.mrg.propertyweb.dataobject.DOAgent;
import com.mrg.propertyweb.dataobject.DOAgentListItem;
import com.mrg.propertyweb.dataobject.DODocument;
import com.mrg.propertyweb.dataobject.DOListCountResult;
import com.mrg.propertyweb.dataobject.DOLocation;
import com.mrg.propertyweb.util.DataUtil;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Suranga
 */
public class AgentManager implements IAgentManager {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());

    IDAOFactory daoFactory;
    IDAOAgent daoAgent;

    /**
     * Constructor
     *
     * @param db
     * @since 1.0
     */
    public AgentManager(IDbFactory db) {
        daoFactory = new Neo4jDbDAOFactory(db);
    }

    /**
     * Create Agent
     *
     * @param agent
     * @return agent details
     * @throws CustomException
     */
    @Override
    public DOAgent create(DOAgent agent) throws CustomException {
        daoAgent = daoFactory.getAgentDAO();
        IDAODocument daoDocument = daoFactory.getDocumentDAO();

        try {
            //dbs.startTrananaction();
            if (agent == null) {
                throw new InvalidInputException("Invalid input data");
            }

            String fullName = InputValidatorUtil.validateStringProperty("Full Name", agent.getFullName());
            agent.setFullName(fullName);

            if (fullName.length() > 24) {
                throw new InvalidInputException("Invalid Full Name. maximum character limit : " + 24);
            }
            String mobileNumber = InputValidatorUtil.validateStringProperty("Mobile Number", agent.getMobileNumber());
            agent.setMobileNumber(mobileNumber);

            String whatsAppNumber = InputValidatorUtil.validateStringProperty("WhatsApp Number", agent.getWhatsAppNumber());
            agent.setWhatsAppNumber(whatsAppNumber);

            String email = InputValidatorUtil.validateStringProperty("Email", agent.getEmail());
            agent.setEmail(email);

            String address = InputValidatorUtil.validateStringProperty("Address", agent.getAddress());
            agent.setAddress(address);

            String idNumber = InputValidatorUtil.fillDefaultPropertyValues(agent.getIdNumber());
            agent.setIdNumber(idNumber);

            String propertyClass = InputValidatorUtil.validateStringProperty("Property Class", agent.getPropertyClass()).toUpperCase();
            agent.setPropertyClass(propertyClass);

            String transactionType = InputValidatorUtil.validateStringProperty("Transaction Type", agent.getTransactionType()).toUpperCase();
            agent.setTransactionType(transactionType);

            if (!propertyClass.equals(DataUtil.PROPERTY_CLASS_APARTMENT) && !propertyClass.equals(DataUtil.PROPERTY_CLASS_LAND) && !propertyClass.equals(DataUtil.PROPERTY_CLASS_HOUSE) && !propertyClass.equals(DataUtil.PROPERTY_CLASS_COMMERCIAL_PROPERTY)) {
                throw new InvalidInputException("Invalid Property Class.");
            }

            if (!transactionType.equals(DataUtil.TRANSACTION_TYPE_SELL) && !transactionType.equals(DataUtil.TRANSACTION_TYPE_RENT) && !transactionType.equals(DataUtil.TRANSACTION_TYPE_BOTH)) {
                throw new InvalidInputException("Invalid Transaction Type.");
            }
            if (daoAgent.isExistsByMobileNumber(mobileNumber)) {
                throw new AlreadyExistException("MobileNumber already exist. MobileNumber : " + mobileNumber);
            }

            if (!InputValidatorUtil.isValidEmail(email)) {
                throw new InvalidInputException("Invalid Email. Email : " + email);
            }

            if (daoAgent.isExistsByEmail(email)) {
                throw new AlreadyExistException("Email already exist. Email : " + email);
            }

            if (daoAgent.isExistsByIdNumber(idNumber)) {
                throw new AlreadyExistException("Id Number already exist. Id Number : " + idNumber);
            }

            ArrayList<DOLocation> allocateAreas = agent.getAllocateAreas();

            if (allocateAreas == null || allocateAreas.isEmpty()) {
                throw new InvalidInputException("Invalid input data. Allocated Areas are Empty.");
            }

            ArrayList<DODocument> documents = agent.getDocuments();
            if (documents == null || documents.isEmpty()) {
                throw new InvalidInputException("Invalid input data. document ids are Empty.");
            } else {
                for (DODocument document : documents) {
                    String documentId = InputValidatorUtil.validateStringProperty("Document Id", document.getDocumentId());
                    document.setDocumentId(documentId);

                    if (!daoDocument.isExistsById(documentId)) {
                        throw new DoesNotExistException("Document Id does not exist. Document Id : " + documentId);
                    }
                }
            }

            String agentId = daoAgent.create(agent);

            DOAgent agentData = daoAgent.get(agentId);

            return agentData;

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * Update Agent
     *
     * @param agent
     * @return agent details
     * @throws CustomException
     */
    @Override
    public DOAgent update(DOAgent agent) throws CustomException {

        daoAgent = daoFactory.getAgentDAO();
        IDAODocument daoDocument = daoFactory.getDocumentDAO();
        try {

            if (agent == null) {
                throw new InvalidInputException("Invalid input data");
            }

            String agentId = InputValidatorUtil.validateStringProperty("Agent Id", agent.getAgentId());
            agent.setAgentId(agentId);

            DOAgent agentResult = daoAgent.get(agentId);

            if (agentResult == null) {
                throw new DoesNotExistException("Agent does not exist. Agent Id : " + agentId);
            }

            String mobileNumber = InputValidatorUtil.fillDefaultPropertyValues(agent.getMobileNumber());
            agent.setMobileNumber(mobileNumber);

            String fullName = InputValidatorUtil.validateStringProperty("Full Name", agent.getFullName());
            agent.setFullName(fullName);

            if (fullName.length() > 24) {
                throw new InvalidInputException("Invalid Full Name. maximum character limit : " + 24);
            }

            String email = InputValidatorUtil.fillDefaultPropertyValues(agent.getEmail());
            agent.setEmail(email);

            String idNumber = InputValidatorUtil.fillDefaultPropertyValues(agent.getIdNumber());
            agent.setIdNumber(idNumber);

            if (!agentResult.getMobileNumber().equals(mobileNumber)) {
                if (daoAgent.isExistsByMobileNumber(mobileNumber)) {
                    throw new AlreadyExistException("MobileNumber already exist. MobileNumber : " + mobileNumber);
                }
            }

            if (!agentResult.getEmail().equals(email)) {
                if (!InputValidatorUtil.isValidEmail(email)) {
                    throw new InvalidInputException("Invalid Email. Email : " + email);
                }

                if (daoAgent.isExistsByEmail(email)) {
                    throw new AlreadyExistException("Email already exist. Email : " + email);
                }
            }

            if (!agentResult.getIdNumber().equals(idNumber)) {
                if (daoAgent.isExistsByIdNumber(idNumber)) {
                    throw new AlreadyExistException("Id Number already exist. Id Number : " + idNumber);
                }
            }

            String propertyClass = InputValidatorUtil.validateStringProperty("Property Class", agent.getPropertyClass()).toUpperCase();
            agent.setPropertyClass(propertyClass);

            String transactionType = InputValidatorUtil.validateStringProperty("Transaction Type", agent.getTransactionType()).toUpperCase();
            agent.setTransactionType(transactionType);

            if (!propertyClass.equals(DataUtil.PROPERTY_CLASS_APARTMENT) && !propertyClass.equals(DataUtil.PROPERTY_CLASS_LAND) && !propertyClass.equals(DataUtil.PROPERTY_CLASS_HOUSE) && !propertyClass.equals(DataUtil.PROPERTY_CLASS_COMMERCIAL_PROPERTY)) {
                throw new InvalidInputException("Invalid Property Class.");
            }

            if (!transactionType.equals(DataUtil.TRANSACTION_TYPE_SELL) && !transactionType.equals(DataUtil.TRANSACTION_TYPE_RENT) && !transactionType.equals(DataUtil.TRANSACTION_TYPE_BOTH)) {
                throw new InvalidInputException("Invalid Transaction Type.");
            }

            ArrayList<DOLocation> allocateAreas = agent.getAllocateAreas();

            if (allocateAreas == null || allocateAreas.isEmpty()) {
                throw new InvalidInputException("Invalid input data. Allocated Areas are Empty.");
            }

            ArrayList<DODocument> documents = agent.getDocuments();
            if (documents == null || documents.isEmpty()) {
                throw new InvalidInputException("Invalid input data. document ids are Empty.");
            } else {
                for (DODocument document : documents) {
                    String documentId = InputValidatorUtil.validateStringProperty("Document Id", document.getDocumentId());
                    document.setDocumentId(documentId);

                    if (!daoDocument.isExistsById(documentId)) {
                        throw new DoesNotExistException("Document Id does not exist. Document Id : " + documentId);
                    }
                }
            }
            daoAgent.update(agent);
            DOAgent agentData = daoAgent.get(agentId);

            return agentData;

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * get Agent details
     *
     * @param agentId
     * @return agent details
     * @throws CustomException
     */
    @Override
    public DOAgent get(String agentId) throws CustomException {

        daoAgent = daoFactory.getAgentDAO();
        try {

            agentId = InputValidatorUtil.validateStringProperty("Agent Id", agentId);

            if (!daoAgent.isExistsById(agentId)) {
                throw new DoesNotExistException("Agent Id does not exist. Agent Id : " + agentId);
            }
            return daoAgent.get(agentId);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * activate Agent
     *
     * @param agentId
     * @return agent details
     * @throws CustomException
     */
    @Override
    public DOAgent activate(String agentId) throws CustomException {

        daoAgent = daoFactory.getAgentDAO();
        try {

            agentId = InputValidatorUtil.validateStringProperty("Agent Id", agentId);

            DOAgent agentResult = daoAgent.get(agentId);

            if (agentResult == null) {
                throw new DoesNotExistException("Agent does not exist. Agent Id : " + agentId);
            }
            if (agentResult.getStatus().equals(DataUtil.STATUS_ACTIVE)) {
                throw new AlreadyExistException("Agent is already active. Agent Id : " + agentId);
            }
            if (agentResult.getStatus().equals(DataUtil.STATUS_DELETED)) {
                throw new DoesNotExistException("Agent is already deleted. Agent Id : " + agentId);
            }

            daoAgent.activate(agentId);

            return daoAgent.get(agentId);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * deactivate Agent
     *
     * @param agentId
     * @return agent details
     * @throws CustomException
     */
    @Override
    public DOAgent deactivate(String agentId) throws CustomException {

        daoAgent = daoFactory.getAgentDAO();
        try {

            agentId = InputValidatorUtil.validateStringProperty("Agent Id", agentId);

            DOAgent agentResult = daoAgent.get(agentId);

            if (agentResult == null) {
                throw new DoesNotExistException("Agent does not exist. Agent Id : " + agentId);
            }
            if (agentResult.getStatus().equals(DataUtil.STATUS_INACTIVE)) {
                throw new AlreadyExistException("Agent is already inactive. Agent Id : " + agentId);
            }
            if (agentResult.getStatus().equals(DataUtil.STATUS_DELETED)) {
                throw new DoesNotExistException("Agent is already deleted. Agent Id : " + agentId);
            }

            daoAgent.deactivate(agentId);

            return daoAgent.get(agentId);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * delete agent
     *
     * @param agentId
     * @throws CustomException
     */
    @Override
    public void delete(String agentId) throws CustomException {

        daoAgent = daoFactory.getAgentDAO();
        try {

            agentId = InputValidatorUtil.validateStringProperty("Agent Id", agentId);

            if (!daoAgent.isExistsById(agentId)) {
                throw new DoesNotExistException("Agent Id does not exist. Agent Id : " + agentId);
            }
            daoAgent.delete(agentId);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * get agent list
     *
     * @param skip
     * @param limit
     * @param filterData
     * @param orderFields
     * @param isDescending
     * @return agent list
     * @throws CustomException
     */
    @Override
    public ArrayList<DOAgentListItem> list(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException {

        daoAgent = daoFactory.getAgentDAO();
        try {

            if (skip <= 0) {
                skip = 0;
            }
            if (limit <= 0) {
                limit = 20;
            }

            return daoAgent.list(skip, limit, filterData, orderFields, isDescending);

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
     * get agent count
     *
     * @param filterData
     * @return agent count
     * @throws CustomException
     */
    @Override
    public DOListCountResult count(List<DOPropertyFilter> filterData) throws CustomException {

        daoAgent = daoFactory.getAgentDAO();
        DOListCountResult countResult = new DOListCountResult();
        try {

            countResult.setCount(daoAgent.count(filterData));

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
