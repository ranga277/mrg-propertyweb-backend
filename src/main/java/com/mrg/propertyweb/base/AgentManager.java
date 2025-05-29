/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.base;

import com.google.gson.JsonArray;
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
public class AgentManager implements IAgentManager {

    private final Logger logger = LogManager.getLogger(this.getClass().getName());

    private static final Map<String, Set<String>> STATE_TRANSITIONS = new HashMap<>();

    static {
        STATE_TRANSITIONS.put(DataUtil.STATUS_REGISTERED, Set.of(DataUtil.STATUS_ACTIVE_F_L1));
        STATE_TRANSITIONS.put(DataUtil.STATUS_ACTIVE_F_L1, Set.of(DataUtil.STATUS_ACTIVE_F_L2, DataUtil.STATUS_INACTIVE, DataUtil.STATUS_AGREEMENT_TERMINATED));
        STATE_TRANSITIONS.put(DataUtil.STATUS_AGREEMENT_TERMINATED, Set.of(DataUtil.STATUS_NEW_AGREEMENT_SIGNED));
        STATE_TRANSITIONS.put(DataUtil.STATUS_INACTIVE, Set.of(DataUtil.STATUS_ACTIVE, DataUtil.STATUS_ACTIVE_F_L1));
        STATE_TRANSITIONS.put(DataUtil.STATUS_NEW_AGREEMENT_SIGNED, Set.of(DataUtil.STATUS_ACTIVE, DataUtil.STATUS_ACTIVE_F_L1));
        STATE_TRANSITIONS.put(DataUtil.STATUS_ACTIVE_F_L2, Set.of(DataUtil.STATUS_AGREEMENT_TERMINATED, DataUtil.STATUS_INACTIVE));
//      STATE_TRANSITIONS.put(DataUtil.STATUS_COMPLETED, Set.of());
    }

    private static final Map<String, String> STATUS_NAMES;

    static {
        Map<String, String> statusNames = new HashMap<>();
        statusNames.put(DataUtil.STATUS_REGISTERED, "Registered");
        statusNames.put(DataUtil.STATUS_ACTIVE_F_L1, "Active F L1");
        statusNames.put(DataUtil.STATUS_ACTIVE_F_L2, "Active F L2");
        statusNames.put(DataUtil.STATUS_AGREEMENT_TERMINATED, "Agreement terminated");
        statusNames.put(DataUtil.STATUS_NEW_AGREEMENT_SIGNED, "New agreement signed");
        statusNames.put(DataUtil.STATUS_INACTIVE, "Inactive");
        STATUS_NAMES = Collections.unmodifiableMap(statusNames);
    }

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

            ArrayList<String> propertyClasses = agent.getPropertyClasses();

            if (propertyClasses == null || propertyClasses.isEmpty()) {
                throw new InvalidInputException("Invalid input data. Property Classes are Empty.");
            }

            ArrayList<String> categories = agent.getCategories();

            if (categories == null || categories.isEmpty()) {
                throw new InvalidInputException("Invalid input data. categories are Empty.");
            }

            String fullName = InputValidatorUtil.validateStringProperty("Full Name", agent.getFullName());
            agent.setFullName(fullName);

            String mobileNumber = InputValidatorUtil.validateStringProperty("Mobile Number", agent.getMobileNumber());
            agent.setMobileNumber(mobileNumber);

            // String whatsAppNumber = InputValidatorUtil.validateStringProperty("WhatsApp Number", agent.getWhatsAppNumber());
            //agent.setWhatsAppNumber(whatsAppNumber);
//            if (agent.getEmails() != null && !agent.getEmails().isEmpty()) {
//                for (String email : agent.getEmails()) {
//                    if (!InputValidatorUtil.isValidEmail(email)) {
//                        throw new InvalidInputException("Invalid Email. Email : " + email);
//                    }
//                }
//            }
            String address = InputValidatorUtil.fillDefaultPropertyValues(agent.getAddress());
            agent.setAddress(address);

            String idNumber = InputValidatorUtil.fillDefaultPropertyValues(agent.getIdNumber());
            agent.setIdNumber(idNumber);

            String idType = InputValidatorUtil.fillDefaultPropertyValues(agent.getIdType());
            agent.setIdType(idType);

//            String propertyClass = InputValidatorUtil.validateStringProperty("Property Class", agent.getPropertyClass()).toUpperCase();
//            agent.setPropertyClass(propertyClass);
            String transactionType = InputValidatorUtil.validateStringProperty("Transaction Type", agent.getTransactionType()).toUpperCase();
            agent.setTransactionType(transactionType);

//            if (!propertyClass.equals(DataUtil.PROPERTY_CLASS_APARTMENT) && !propertyClass.equals(DataUtil.PROPERTY_CLASS_LAND) && !propertyClass.equals(DataUtil.PROPERTY_CLASS_HOUSE) && !propertyClass.equals(DataUtil.PROPERTY_CLASS_COMMERCIAL_PROPERTY)) {
//                throw new InvalidInputException("Invalid Property Class.");
//            }
            if (!transactionType.equals(DataUtil.TRANSACTION_TYPE_SELL) && !transactionType.equals(DataUtil.TRANSACTION_TYPE_RENT)) {
                throw new InvalidInputException("Invalid Transaction Type.");
            }
            if (daoAgent.isExistsByMobileNumber(mobileNumber)) {
                throw new AlreadyExistException("MobileNumber already exist. MobileNumber : " + mobileNumber);
            }

            if (!idNumber.isEmpty()) {
                if (daoAgent.isExistsByIdNumber(idNumber)) {
                    throw new AlreadyExistException("Id Number already exist. Id Number : " + idNumber);
                }
            }

            if (agent.getAllocateAreas() == null) {
                agent.setAllocateAreas(new JsonArray());
            }

            if (agent.getEmails() == null) {
                agent.setEmails(new JsonArray());
            }
            if (agent.getOtherContactNumbers() == null) {
                agent.setOtherContactNumbers(new JsonArray());
            }
            ArrayList<DODocument> documents = agent.getDocuments();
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

            ArrayList<String> propertyClasses = agent.getPropertyClasses();

            if (propertyClasses == null || propertyClasses.isEmpty()) {
                throw new InvalidInputException("Invalid input data. Property Classes are Empty.");
            }

            ArrayList<String> categories = agent.getCategories();

            if (categories == null || categories.isEmpty()) {
                throw new InvalidInputException("Invalid input data. categories are Empty.");
            }

            String mobileNumber = InputValidatorUtil.fillDefaultPropertyValues(agent.getMobileNumber());
            agent.setMobileNumber(mobileNumber);

            String fullName = InputValidatorUtil.validateStringProperty("Full Name", agent.getFullName());
            agent.setFullName(fullName);

//            if (agent.getEmails() != null && !agent.getEmails().isEmpty()) {
//                for (String email : agent.getEmails()) {
//                    if (!InputValidatorUtil.isValidEmail(email)) {
//                        throw new InvalidInputException("Invalid Email. Email : " + email);
//                    }
//                }
//            }
            JsonArray contactNumbers = agent.getOtherContactNumbers();
            if (contactNumbers == null) {
                contactNumbers = new JsonArray();
                agent.setOtherContactNumbers(contactNumbers);
            }

            String address = InputValidatorUtil.fillDefaultPropertyValues(agent.getAddress());
            agent.setAddress(address);

            String idNumber = InputValidatorUtil.fillDefaultPropertyValues(agent.getIdNumber());
            agent.setIdNumber(idNumber);

            String idType = InputValidatorUtil.fillDefaultPropertyValues(agent.getIdType());
            agent.setIdType(idType);
            if (agent.getEmails() == null) {
                agent.setEmails(new JsonArray());
            }
            if (!agentResult.getMobileNumber().equals(mobileNumber)) {
                if (daoAgent.isExistsByMobileNumber(mobileNumber)) {
                    throw new AlreadyExistException("MobileNumber already exist. MobileNumber : " + mobileNumber);
                }
            }

            if (!idNumber.isEmpty() && !agentResult.getIdNumber().equals(idNumber)) {
                if (daoAgent.isExistsByIdNumber(idNumber)) {
                    throw new AlreadyExistException("Id Number already exist. Id Number : " + idNumber);
                }
            }

            //String propertyClass = InputValidatorUtil.validateStringProperty("Property Class", agent.getPropertyClass()).toUpperCase();
            //agent.setPropertyClass(propertyClass);
            String transactionType = InputValidatorUtil.validateStringProperty("Transaction Type", agent.getTransactionType()).toUpperCase();
            agent.setTransactionType(transactionType);

//            if (!propertyClass.equals(DataUtil.PROPERTY_CLASS_APARTMENT) && !propertyClass.equals(DataUtil.PROPERTY_CLASS_LAND) && !propertyClass.equals(DataUtil.PROPERTY_CLASS_HOUSE) && !propertyClass.equals(DataUtil.PROPERTY_CLASS_COMMERCIAL_PROPERTY)) {
//                throw new InvalidInputException("Invalid Property Class.");
//            }
            if (!transactionType.equals(DataUtil.TRANSACTION_TYPE_SELL) && !transactionType.equals(DataUtil.TRANSACTION_TYPE_RENT)) {
                throw new InvalidInputException("Invalid Transaction Type.");
            }

            ArrayList<DODocument> documents = agent.getDocuments();
            if (documents == null || documents.isEmpty()) {
                // throw new InvalidInputException("Invalid input data. document ids are Empty.");
            } else {
                for (DODocument document : documents) {
                    String documentId = InputValidatorUtil.validateStringProperty("Document Id", document.getDocumentId());
                    document.setDocumentId(documentId);

                    if (!daoDocument.isExistsById(documentId)) {
                        throw new DoesNotExistException("Document Id does not exist. Document Id : " + documentId);
                    }
                }
            }

            if (agent.getAllocateAreas() == null) {
                agent.setAllocateAreas(new JsonArray());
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
    public void setStatus(String agentId, String status) throws CustomException {
        daoAgent = daoFactory.getAgentDAO();
        try {

            agentId = InputValidatorUtil.validateStringProperty("Agent Id", agentId);

            if (!daoAgent.isExistsById(agentId)) {
                throw new DoesNotExistException("Agent Id does not exist. Agent Id : " + agentId);
            }
            status = InputValidatorUtil.validateStringProperty("Status", status);
            status = status.toUpperCase();

            String currentStatus = daoAgent.getStatus(agentId);

            boolean isValid = isValidTransition(currentStatus, status);

            if (!isValid) {
                throw new InvalidInputException("Action not allowed in current status.");
            }

            daoAgent.setStatus(agentId, status);

        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    @Override
    public DOStatusDetail getStatus(String agentId) throws CustomException {
        daoAgent = daoFactory.getAgentDAO();
        DOStatusDetail statusDetail = new DOStatusDetail();
        try {

            agentId = InputValidatorUtil.validateStringProperty("Agent Id", agentId);

            if (!daoAgent.isExistsById(agentId)) {
                throw new DoesNotExistException("Agent Id does not exist. Agent Id : " + agentId);
            }
            String status = daoAgent.getStatus(agentId);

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
