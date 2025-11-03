/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mrg.propertyweb.base;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import com.mrg.propertyweb.dataaccess.IDAOAgent;
import com.mrg.propertyweb.dataaccess.IDAOApartmentProject;
import com.mrg.propertyweb.dataaccess.IDAOApartmentUnit;
import com.mrg.propertyweb.dataaccess.IDAOBuyer;
import com.mrg.propertyweb.dataaccess.IDAOCommunicationTrail;
import com.mrg.propertyweb.dataaccess.IDAODocument;
import com.mrg.propertyweb.filters.DOPropertyFilter;
import com.mrg.propertyweb.exceptions.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.mrg.propertyweb.dataaccess.Neo4jDbDAOFactory;
import com.mrg.propertyweb.dataaccess.IDAOFactory;
import com.mrg.propertyweb.dataaccess.IDAOHouse;
import com.mrg.propertyweb.dataaccess.IDAOLand;
import com.mrg.propertyweb.dataaccess.IDAOPromotion;
import com.mrg.propertyweb.dbmanager.IDbFactory;
import com.mrg.propertyweb.dataobject.DOListCountResult;
import java.util.ArrayList;
import java.util.List;
import com.mrg.propertyweb.dataaccess.IDAOProperty;
import com.mrg.propertyweb.dataaccess.IDAOSeller;
import com.mrg.propertyweb.dataaccess.IDAOStaff;
import com.mrg.propertyweb.dataaccess.util.DAOIDGenerator;
import com.mrg.propertyweb.dataobject.DOAgent;
import com.mrg.propertyweb.dataobject.DOApartmentProject;
import com.mrg.propertyweb.dataobject.DOApartmentUnit;
import com.mrg.propertyweb.dataobject.DOBuyer;
import com.mrg.propertyweb.dataobject.DOCommunicationTrail;
import com.mrg.propertyweb.dataobject.DOHouse;
import com.mrg.propertyweb.dataobject.DOHouseFloor;
import com.mrg.propertyweb.dataobject.DOLand;
import com.mrg.propertyweb.dataobject.DOPredefinedDocument;
import com.mrg.propertyweb.dataobject.DOPromotionPlan;
import com.mrg.propertyweb.dataobject.DOProperty;
import com.mrg.propertyweb.dataobject.DOSeller;
import com.mrg.propertyweb.dataobject.DOStaffTaskLabel;
import com.mrg.propertyweb.dataobject.DOStatus;
import com.mrg.propertyweb.dataobject.DOStatusDetail;
import com.mrg.propertyweb.dataobject.DOTask;
import com.mrg.propertyweb.dataobject.DOWorkflow;
import com.mrg.propertyweb.service.IPropertyManager;
import com.mrg.propertyweb.util.DataUtil;
import com.mrg.propertyweb.util.InputValidatorUtil;
import com.mrg.propertyweb.util.PDFCreator;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import java.time.Instant;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 *
 * @author Suranga
 */
public class PropertyManager implements IPropertyManager {
    
    private final Logger logger = LogManager.getLogger(this.getClass().getName());
    private static final Map<String, Set<String>> STATE_TRANSITIONS = new HashMap<>();
    
    static {
        STATE_TRANSITIONS.put(DataUtil.STATUS_REGISTERED, Set.of(DataUtil.STATUS_PENDING));
        STATE_TRANSITIONS.put(DataUtil.STATUS_PENDING, Set.of(DataUtil.STATUS_READY_TO_SELL, DataUtil.STATUS_INACTIVE));
        STATE_TRANSITIONS.put(DataUtil.STATUS_READY_TO_SELL, Set.of(DataUtil.STATUS_SALE_CONFIRMED, DataUtil.STATUS_INACTIVE, DataUtil.STATUS_PENDING));
        STATE_TRANSITIONS.put(DataUtil.STATUS_SALE_CONFIRMED, Set.of(DataUtil.STATUS_TRANSACTION_PENDING, DataUtil.STATUS_BUYER_DECLINED));
        STATE_TRANSITIONS.put(DataUtil.STATUS_TRANSACTION_PENDING, Set.of(DataUtil.STATUS_TRANSACTION_COMPLETED, DataUtil.STATUS_BUYER_DECLINED));
        STATE_TRANSITIONS.put(DataUtil.STATUS_TRANSACTION_COMPLETED, Set.of(DataUtil.STATUS_SOLD));
        STATE_TRANSITIONS.put(DataUtil.STATUS_SOLD, Set.of());
        STATE_TRANSITIONS.put(DataUtil.STATUS_BUYER_DECLINED, Set.of(DataUtil.STATUS_READY_TO_SELL));
        STATE_TRANSITIONS.put(DataUtil.STATUS_INACTIVE, Set.of(DataUtil.STATUS_PENDING));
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
    IDAOProperty daoProperty;
    Gson gson;

    /**
     * Constructor
     *
     * @param db
     * @since 1.0
     */
    public PropertyManager(IDbFactory db) {
        daoFactory = new Neo4jDbDAOFactory(db);
        gson = new Gson();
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
    public ArrayList<DOProperty> list(String userId, int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException {
        
        daoProperty = daoFactory.getPropertyDAO();
        try {
            
            if (skip <= 0) {
                skip = 0;
            }
            if (limit <= 0) {
                limit = 20;
            }
            
            return daoProperty.list(userId, skip, limit, filterData, orderFields, isDescending);
            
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
    public DOListCountResult count(String userId, List<DOPropertyFilter> filterData) throws CustomException {
        
        daoProperty = daoFactory.getPropertyDAO();
        DOListCountResult countResult = new DOListCountResult();
        try {
            
            countResult.setCount(daoProperty.count(userId, filterData));
            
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
    public String propertyReport(String userId, String pid, String buyerId) throws CustomException {
        String outpuPath = "";
        daoProperty = daoFactory.getPropertyDAO();
        IDAOBuyer daoBuyer = daoFactory.getBuyerDAO();
        IDAOApartmentProject daoApartmentProject = daoFactory.getApartmentProjectDAO();
        IDAOApartmentUnit daoApartment = daoFactory.getApartmentUnitDAO();
        IDAOHouse daoHouse = daoFactory.getHouseDAO();
        IDAOLand daoLand = daoFactory.getLandDAO();
        PDFCreator pdfCreator = new PDFCreator();
        try {
            
            pid = InputValidatorUtil.validateStringProperty("Pid", pid);
            
            buyerId = InputValidatorUtil.validateStringProperty("Buyer Id", buyerId);
            
            if (!daoBuyer.isExistsById(buyerId)) {
                throw new DoesNotExistException("Buyer Id does not exist. Buyer Id : " + buyerId);
            }
            
            DOProperty property = daoProperty.getProperty(pid);
            
            if (property == null) {
                throw new DoesNotExistException("Pid does not exist. Pid : " + pid);
            }
            
            ArrayList<DOWorkflow> workflowList = daoProperty.getWorkflowList(pid, buyerId, "");
            
            String reportId = pid + "_" + buyerId;
            switch (property.getPropertyClass()) {
                case DataUtil.PROPERTY_CLASS_APARTMENT: {
                    DOApartmentUnit apartmentUnit = daoApartment.get(pid);
                    DOApartmentProject apartmentProject = daoApartmentProject.get(apartmentUnit.getProjectId());
                    outpuPath = pdfCreator.apartmentUnitReport(reportId, apartmentUnit, apartmentProject, workflowList);
                    break;
                }
                case DataUtil.PROPERTY_CLASS_HOUSE:
                    DOHouse house = daoHouse.get(pid);
                    outpuPath = pdfCreator.houseReport(reportId, house, workflowList);
                    break;
                case DataUtil.PROPERTY_CLASS_LAND:
                    DOLand land = daoLand.get(pid);
                    outpuPath = pdfCreator.landReport(reportId, land, workflowList);
                    break;
                case DataUtil.PROPERTY_CLASS_COMMERCIAL_PROPERTY:
                    throw new NotImplementedException();
                default:
                    throw new InvalidInputException("Invalid property class. Property Class : " + property.getPropertyClass());
            }
            
            return outpuPath;
            
        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }
    
    @Override
    public ArrayList<DOWorkflow> getWorkflowList(DOWorkflow workflow) throws CustomException {
        daoProperty = daoFactory.getPropertyDAO();
        IDAOBuyer daoBuyer = daoFactory.getBuyerDAO();
        
        try {
            
            if (workflow == null) {
                throw new InvalidInputException("Invalid input request");
            }
            String name = InputValidatorUtil.fillDefaultPropertyValues(workflow.getName());
            String pid = InputValidatorUtil.validateStringProperty("Pid", workflow.getPid());
            String buyerId = InputValidatorUtil.validateStringProperty("Buyer Id", workflow.getBuyerId());
            
            if (!daoProperty.isExistsById(pid)) {
                throw new DoesNotExistException("Pid does not exist. pid : " + pid);
            }
            
            if (!daoBuyer.isExistsById(buyerId)) {
                throw new DoesNotExistException("Buyer Id does not exist. Buyer Id : " + buyerId);
            }
            
            return daoProperty.getWorkflowList(pid, buyerId, name);
            
        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }
    
    @Override
    public DOWorkflow getWorkflow(String id) throws CustomException {
        daoProperty = daoFactory.getPropertyDAO();
        try {
            id = InputValidatorUtil.validateStringProperty("Workflow Id", id);
            
            if (!daoProperty.isExistsWorkflow(id)) {
                throw new DoesNotExistException("Workflow Id does not exist. Workflow Id : " + id);
            }
            
            return daoProperty.getWorkflow(id);
            
        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }
    
    @Override
    public void deleteWorkflow(String id) throws CustomException {
        daoProperty = daoFactory.getPropertyDAO();
        try {
            id = InputValidatorUtil.validateStringProperty("Workflow Id", id);
            
            if (!daoProperty.isExistsWorkflow(id)) {
                throw new DoesNotExistException("Workflow Id does not exist. Workflow Id : " + id);
            }
            
            daoProperty.deleteWorkflow(id);
            
        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }
    
    @Override
    public DOWorkflow setWorkflow(String userId, DOWorkflow workflow) throws CustomException {
        
        daoProperty = daoFactory.getPropertyDAO();
        IDAOBuyer daoBuyer = daoFactory.getBuyerDAO();
        IDAOSeller daoSeller = daoFactory.getSellerDAO();
        try {
            
            if (workflow == null) {
                throw new InvalidInputException("Invalid input request");
            }
            String id = InputValidatorUtil.fillDefaultPropertyValues(workflow.getId());
            String pid = InputValidatorUtil.validateStringProperty("Pid", workflow.getPid());
            String buyerId = InputValidatorUtil.validateStringProperty("Buyer Id", workflow.getBuyerId());
            String sellerId = InputValidatorUtil.validateStringProperty("Seller Id", workflow.getSellerId());
            String name = InputValidatorUtil.validateStringProperty("Name", workflow.getName());
            userId = InputValidatorUtil.validateStringProperty("userId", userId);
            
            if (workflow.getData() == null) {
                throw new InvalidInputException("Invalid input request data");
            }
            
            if (!daoProperty.isExistsById(pid)) {
                throw new DoesNotExistException("Pid does not exist. pid : " + pid);
            }
            
            if (!daoBuyer.isExistsById(buyerId)) {
                throw new DoesNotExistException("Buyer Id does not exist. Buyer Id : " + buyerId);
            }
            
            if (!daoSeller.isExistsById(sellerId)) {
                throw new DoesNotExistException("Seller Id does not exist. Seller Id : " + sellerId);
            }
            if (id.isEmpty()) {
                id = daoProperty.addWorkflow(userId, workflow);
            } else {
                
                if (!daoProperty.isExistsWorkflow(id, pid, buyerId)) {
                    throw new DoesNotExistException("Workflow Id does not exist. Workflow Id : " + id);
                }
                
                daoProperty.updateWorkflow(userId, workflow);
            }
            
            return daoProperty.getWorkflow(id);
            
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
    public void setStatus(String pid, String status) throws CustomException {
        
        daoProperty = daoFactory.getPropertyDAO();
        IDAOSeller daoSeller = daoFactory.getSellerDAO();
        IDAOHouse daoHouse = daoFactory.getHouseDAO();
        IDAOCommunicationTrail daoCommunicationTrail = daoFactory.getCommunicationTrailDAO();
       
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
            
            if (status.equals(DataUtil.STATUS_READY_TO_SELL)) {
                
                DOProperty property = daoProperty.getProperty(pid);
                DOSeller seller = daoSeller.get(property.getSellerId());
                String fullName = InputValidatorUtil.fillDefaultPropertyValues(seller.getFullName());
                
                String commissionAgreementStatus = InputValidatorUtil.fillDefaultPropertyValues(property.getCommissionAgreementStatus());
                String propertyInspectionStatus = InputValidatorUtil.fillDefaultPropertyValues(property.getPropertyInspectionStatus());
//                String propertyGrade = InputValidatorUtil.fillDefaultPropertyValues(property.getPropertyGrade());
                //double promotionalTargetBudget = property.getPromotionalTargetBudget();
                //long promotionDeadline = property.getPromotionDeadline();

                if (!seller.getStatus().equals(DataUtil.STATUS_ACTIVE)) {
                    throw new CustomException(519, "Action not allowed. Seller is not active.", "ValidationFailed", "Validation Failed");
                }
                if (fullName.isEmpty()) {
                    throw new CustomException(520, "Action not allowed. Seller Name is empty.", "ValidationFailed", "Validation Failed");
                }
                
                if (commissionAgreementStatus.isEmpty()) {
                    throw new CustomException(522, "Action not allowed. Commission Agreement Status is empty.", "ValidationFailed", "commissionAgreementStatus");
                }
                if (propertyInspectionStatus.isEmpty()) {
                    throw new CustomException(522, "Action not allowed. Property Inspection Status is empty.", "ValidationFailed", "propertyInspectionStatus");
                }
//                if (propertyGrade.isEmpty()) {
//                    throw new CustomException(522, "Action not allowed. Property Grade is empty.", "ValidationFailed", "propertyGrade");
//                }
                if (!property.getPropertyClass().equals(DataUtil.PROPERTY_CLASS_APARTMENT) && !property.isLocationVerified() ) {
                    throw new CustomException(522, "Action not allowed.  Location is not verified.", "ValidationFailed", "LocationVerified");
                }

//                if (promotionalTargetBudget <= 0) {
//                    throw new CustomException(522, "Action not allowed. Promotional Target Budget is empty.", "ValidationFailed", "promotionalTargetBudget");
//                }
//                if (promotionDeadline <= 0) {
//                    throw new CustomException(522, "Action not allowed. Promotion Deadline is empty.", "ValidationFailed", "promotionDeadline");
//                }
                if (property.getPropertyClass().equals(DataUtil.PROPERTY_CLASS_HOUSE)) {
                    
                    DOHouse house = daoHouse.get(pid);
                    
                    if (house.getAddressAssessmentNo().isEmpty()) {
                        
                        throw new CustomException(521, "Action not allowed. Address Assessment No is empty.", "ValidationFailed", "Validation Failed");
                        
                    }
                }
                
            }
            
            daoProperty.setStatus(pid, status);
            DOCommunicationTrail communicationTrail = new DOCommunicationTrail();
            communicationTrail.setPropertyId(pid);
            communicationTrail.setOwnerId("System");
            communicationTrail.setType(DataUtil.PROPERTY_STATE);
            communicationTrail.setAction(DataUtil.ACTION_STATE);
            communicationTrail.setComment("");
            communicationTrail.setOwnerName(status);
            communicationTrail.setActionAt(Instant.now().getEpochSecond());
            daoCommunicationTrail.create(communicationTrail);
            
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
        daoProperty = daoFactory.getPropertyDAO();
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

    /**
     * Create Predefined Document
     *
     * @param predefinedDocument
     * @return Predefined Document details
     * @throws CustomException
     */
    @Override
    public DOPredefinedDocument createPredefinedDocument(DOPredefinedDocument predefinedDocument) throws CustomException {
        daoProperty = daoFactory.getPropertyDAO();
        try {
            if (predefinedDocument == null) {
                throw new InvalidInputException("Invalid input data");
            }
            
            String propertyClass = InputValidatorUtil.validateStringProperty("Property Class", predefinedDocument.getPropertyClass());
            predefinedDocument.setPropertyClass(propertyClass);
            
            String transactionType = InputValidatorUtil.validateStringProperty("Transaction Type", predefinedDocument.getTransactionType());
            predefinedDocument.setTransactionType(transactionType);
            
            String name = InputValidatorUtil.fillDefaultPropertyValues(predefinedDocument.getDocumentName());
            predefinedDocument.setDocumentName(name);
            
            String documentType = InputValidatorUtil.validateStringProperty("Document Type", predefinedDocument.getDocumentType());
            predefinedDocument.setDocumentType(documentType);
            
            String description = InputValidatorUtil.fillDefaultPropertyValues(predefinedDocument.getDocumentDescription());
            predefinedDocument.setDocumentDescription(description);
            
            String predefinedDocumentId = daoProperty.createPredefinedDocument(predefinedDocument);
            
            return daoProperty.getPredefinedDocument(predefinedDocumentId);
            
        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }
    
    @Override
    public DOPromotionPlan createPromotionPlan(DOPromotionPlan promotionPlan) throws CustomException {
        IDAOPromotion daoPromotion = daoFactory.getPromotionDAO();
        daoProperty = daoFactory.getPropertyDAO();
        try {
            String pid = InputValidatorUtil.validateStringProperty("Pid", promotionPlan.getPid());
            
            if (!daoProperty.isExistsById(pid)) {
                throw new DoesNotExistException("Pid does not exist. pid : " + pid);
            }
            String promotionPlanId = daoPromotion.promotionPlanCreate(promotionPlan);
            
            daoPromotion.updatePropertyPromotionPlanStatus(pid, DataUtil.STATUS_PENDING);
            
            return daoPromotion.promotionPlanGet(promotionPlanId);
            
        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }
    
    @Override
    public DOPromotionPlan updatePromotionPlan(DOPromotionPlan promotionPlan) throws CustomException {
        IDAOPromotion daoPromotion = daoFactory.getPromotionDAO();
        
        try {
            
            String promotionPlanId = InputValidatorUtil.validateStringProperty("promotionPlanId", promotionPlan.getPromotionPlanId());
            
            if (!daoPromotion.isExistsByPromotionPlanId(promotionPlanId)) {
                throw new DoesNotExistException("PromotionPlan does not exist. promotionPlanId : " + promotionPlanId);
            }
            
            daoPromotion.promotionPlanUpdate(promotionPlan);
            
            return daoPromotion.promotionPlanGet(promotionPlanId);
            
        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }
    
    @Override
    public DOPromotionPlan getPromotionPlan(String promotionPlanId) throws CustomException {
        IDAOPromotion daoPromotion = daoFactory.getPromotionDAO();
        try {
            promotionPlanId = InputValidatorUtil.validateStringProperty("promotionPlanId", promotionPlanId);
            if (!daoPromotion.isExistsByPromotionPlanId(promotionPlanId)) {
                throw new DoesNotExistException("PromotionPlan does not exist. promotionPlanId : " + promotionPlanId);
            }
            return daoPromotion.promotionPlanGet(promotionPlanId);
            
        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }
    
    @Override
    public void deletePromotionPlan(String promotionPlanId) throws CustomException {
        IDAOPromotion daoPromotion = daoFactory.getPromotionDAO();
        try {
            promotionPlanId = InputValidatorUtil.validateStringProperty("promotionPlanId", promotionPlanId);
            if (!daoPromotion.isExistsByPromotionPlanId(promotionPlanId)) {
                throw new DoesNotExistException("PromotionPlan does not exist. promotionPlanId : " + promotionPlanId);
            }
            DOPromotionPlan promotionPlan = daoPromotion.promotionPlanGet(promotionPlanId);
            
            daoPromotion.promotionPlanDelete(promotionPlanId);
            
            int count = daoPromotion.promotionPlanCount(promotionPlan.getPid());
            if (count > 0) {
                daoPromotion.updatePropertyPromotionPlanStatus(promotionPlan.getPid(), DataUtil.STATUS_DONE);
            } else {
                daoPromotion.updatePropertyPromotionPlanStatus(promotionPlan.getPid(), DataUtil.STATUS_NEW);
            }
            
        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }
    
    @Override
    public void donePromotionPlan(String promotionPlanId, boolean done) throws CustomException {
        IDAOPromotion daoPromotion = daoFactory.getPromotionDAO();
        try {
            promotionPlanId = InputValidatorUtil.validateStringProperty("promotionPlanId", promotionPlanId);
            if (!daoPromotion.isExistsByPromotionPlanId(promotionPlanId)) {
                throw new DoesNotExistException("PromotionPlan does not exist. promotionPlanId : " + promotionPlanId);
            }
            DOPromotionPlan promotionPlan = daoPromotion.promotionPlanGet(promotionPlanId);
            
            if (done) {
                daoPromotion.updatePromotionPlanStatus(promotionPlanId, DataUtil.STATUS_DONE);
                daoPromotion.updatePropertyPromotionPlanStatus(promotionPlan.getPid(), DataUtil.STATUS_DONE);
            } else {
                daoPromotion.updatePromotionPlanStatus(promotionPlanId, DataUtil.STATUS_INPROGRESS);
                daoPromotion.updatePropertyPromotionPlanStatus(promotionPlan.getPid(), DataUtil.STATUS_INPROGRESS);
            }
            
        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }
    
    @Override
    public ArrayList<DOPromotionPlan> promotionPlanList(String pid) throws CustomException {
        daoProperty = daoFactory.getPropertyDAO();
        
        IDAOPromotion daoPromotion = daoFactory.getPromotionDAO();
        try {
            
            pid = InputValidatorUtil.validateStringProperty("Pid", pid);
            
            if (!daoProperty.isExistsById(pid)) {
                throw new DoesNotExistException("Pid does not exist. pid : " + pid);
            }
            return daoPromotion.promotionPlanList(pid);
            
        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * Create Promotion
     *
     * @param pid
     * @param promotion
     * @return Promotion details
     * @throws CustomException
     */
    @Override
    public com.google.gson.JsonObject createPromotion(String pid, JsonObject promotion) throws CustomException {
        daoProperty = daoFactory.getPropertyDAO();
        IDAOPromotion daoPromotion = daoFactory.getPromotionDAO();
        IDAODocument daoDocument = daoFactory.getDocumentDAO();
        try {
            if (promotion == null) {
                throw new InvalidInputException("Invalid input data");
            }
            pid = InputValidatorUtil.validateStringProperty("Pid", pid);
            
            if (!daoProperty.isExistsById(pid)) {
                throw new DoesNotExistException("Pid does not exist. pid : " + pid);
            }
            
            String promotionPlanId = promotion.getString("promotionPlanId");
            promotionPlanId = InputValidatorUtil.validateStringProperty("promotionPlanId", promotionPlanId);
            
            if (!daoPromotion.isExistsByPromotionPlanId(promotionPlanId)) {
                throw new DoesNotExistException("PromotionPlan does not exist. promotionPlanId : " + promotionPlanId);
            }
            
            DOPromotionPlan promotionPlan = daoPromotion.promotionPlanGet(promotionPlanId);
            if (promotionPlan.getStatus().equals(DataUtil.STATUS_DONE)) {
                throw new InvalidInputException("Action not allowed");
            }
            
            String promotionType = promotion.getString("promotionType");
            promotionType = InputValidatorUtil.validateStringProperty("Promotion Type", promotionType);
            
            if (!promotion.containsKey("designCost")) {
                throw new DoesNotExistException("designCost does not exist.");
            }
            if (!promotion.containsKey("publisingCost")) {
                throw new DoesNotExistException("publisingCost does not exist.");
            }
            
            JsonObject checklist = new JsonObject();
            
            switch (promotionType) {
                case DataUtil.PROMOTION_PAPER_ADVERTISEMENT: {
                    if (!promotion.containsKey("paperName")) {
                        throw new DoesNotExistException("paperName does not exist.");
                    }
                    if (!promotion.containsKey("durationWeeks")) {
                        throw new DoesNotExistException("duration does not exist.");
                    }
                    if (!promotion.containsKey("adSchedule")) {
                        throw new DoesNotExistException("ad Schedule does not exist.");
                    }
                    if (!promotion.containsKey("adSize")) {
                        throw new DoesNotExistException("adSize does not exist.");
                    }
                    
                    JsonArray advertisedWeeks = new JsonArray();
                    for (int i = 0; i < promotion.getInteger("durationWeeks"); i++) {
                        advertisedWeeks.add(false);
                    }
                    checklist.put("contentApproved", false);
                    checklist.put("artworkPrepared", false);
                    checklist.put("emailed", false);
                    checklist.put("readyToPublish", false);
                    checklist.put("advertisedWeeks", advertisedWeeks);
                    checklist.put("completed", false);
                    
                }
                break;
                
                case DataUtil.PROMOTION_WEBSITE_ADVERTISEMENT: {
                    
                    if (!promotion.containsKey("siteName")) {
                        throw new DoesNotExistException("siteName does not exist.");
                    }
                    if (!promotion.containsKey("adLink")) {
                        throw new DoesNotExistException("adLink does not exist.");
                    }
                    checklist.put("headingApproved", false);
                    checklist.put("contentApproved", false);
                    checklist.put("photographsSelected", false);
                    checklist.put("readyToPublish", false);
                    checklist.put("published", false);
                    checklist.put("emailed", false);
                    checklist.put("removeRequired", false);
                    checklist.put("adRemoved", false);
                    
                }
                break;
                
                case DataUtil.PROMOTION_SOCIAL_MEDIA: {
                    if (!promotion.containsKey("platformName")) {
                        throw new DoesNotExistException("platformName does not exist.");
                    }
                    if (!promotion.containsKey("duration")) {
                        throw new DoesNotExistException("duration does not exist.");
                    }
                    if (!promotion.containsKey("frequency")) {
                        throw new DoesNotExistException("frequency does not exist.");
                    }
                    if (!promotion.containsKey("demographics")) {
                        throw new DoesNotExistException("demographics does not exist.");
                    }
                    if (!promotion.containsKey("socialMediaFrequency")) {
                        throw new DoesNotExistException("socialMediaFrequency does not exist.");
                    }
                    
                    if (!promotion.containsKey("adLink")) {
                        throw new DoesNotExistException("adLink does not exist.");
                    }
                    
                    checklist.put("budgetChecked", false);
                    checklist.put("duratinDefined", false);
                    checklist.put("FrequencySet", false);
                    checklist.put("demographicsDecided", false);
                    checklist.put("contentApproved", false);
                    checklist.put("photographsSelected", false);
                    checklist.put("artworkApproved", false);
                    checklist.put("readyToPost", false);
                    checklist.put("Posted", false);
                    checklist.put("campaignStarted", false);
                    checklist.put("emailed", false);
                    checklist.put("adRemoved", false);
                }
                break;
                case DataUtil.PROMOTION_ONSITE_SIGN_BOARD: {
                    if (!promotion.containsKey("boardNumber")) {
                        throw new DoesNotExistException("boardNumber does not exist.");
                    }
                    if (!promotion.containsKey("adSize")) {
                        throw new DoesNotExistException("adSize does not exist.");
                    }
                    
                    checklist.put("siteInspected", false);
                    checklist.put("measurementsTaken", false);
                    checklist.put("numberAndSizeDecided", false);
                    checklist.put("wordingApproved", false);
                    checklist.put("artworkApproved", false);
                    checklist.put("quotationApproved", false);
                    checklist.put("readyToPublish", false);
                    checklist.put("orderGiven", false);
                    checklist.put("installed", false);
                    checklist.put("emailed", false);
                    checklist.put("boardsRemoved", false);
                    checklist.put("completed", false);
                    checklist.put("weatherResistantMaterialConsidered", false);
                    checklist.put("StandardsComplied", false);
                    checklist.put("linesEvaluated", false);
                }
                break;
                
                case DataUtil.PROMOTION_BROCHURE: {
                    if (!promotion.containsKey("adSize")) {
                        throw new DoesNotExistException("adSize does not exist.");
                    }
                    if (!promotion.containsKey("destributionMethod")) {
                        throw new DoesNotExistException("destributionMethod does not exist.");
                    }
                    if (!promotion.containsKey("targetAudience")) {
                        throw new DoesNotExistException("targetAudience does not exist.");
                    }
                    if (!promotion.containsKey("quantity")) {
                        throw new DoesNotExistException("quantity does not exist.");
                    }
                    
                    checklist.put("targetedAudienceDecided", false);
                    checklist.put("quantityDecided", false);
                    checklist.put("quotationCalled", false);
                    checklist.put("contentApproved", false);
                    checklist.put("photographsSelected", false);
                    checklist.put("artworkApproved", false);
                    checklist.put("readyToPublish", false);
                    checklist.put("orderGiven", false);
                    checklist.put("distributionPlanFinished", false);
                    checklist.put("distributionStarted", false);
                    checklist.put("ownersInformed", false);
                    checklist.put("completed", false);
                }
                break;
                
                case DataUtil.PROMOTION_E_FLYER: {
                    if (!promotion.containsKey("adSchedule")) {
                        throw new DoesNotExistException("adSchedule does not exist.");
                    }
                    if (!promotion.containsKey("publishTime")) {
                        throw new DoesNotExistException("publishTime does not exist.");
                    }
                    if (!promotion.containsKey("carrier")) {
                        throw new DoesNotExistException("carrier does not exist.");
                    }
                    if (!promotion.containsKey("adLink")) {
                        throw new DoesNotExistException("adLink does not exist.");
                    }
                    JsonArray carrier = promotion.getJsonArray("carrier");
                    
                    JsonArray carrierDecided = new JsonArray();
                    for (int i = 0; i < carrier.size(); i++) {
                        carrierDecided.add(false);
                    }
                    
                    checklist.put("adScheduled", false);
                    checklist.put("quotationCalled", false);
                    checklist.put("carrierDecided", carrierDecided);
                    checklist.put("wordingApproved", false);
                    checklist.put("photographsSelected", false);
                    checklist.put("artworkApproved", false);
                    checklist.put("readyToPublish", false);
                    checklist.put("published", false);
                    checklist.put("paidAndConfirmed", false);
                    checklist.put("emailed", false);
                    checklist.put("campaignEnded", false);
                }
                break;
                case DataUtil.PROMOTION_WEBSITE_ADVERTISEMENT_PROMOTIONS: {
                    if (!promotion.containsKey("siteName")) {
                        throw new DoesNotExistException("siteName does not exist.");
                    }
                    if (!promotion.containsKey("duration")) {
                        throw new DoesNotExistException("duration does not exist.");
                    }
                    if (!promotion.containsKey("frequency")) {
                        throw new DoesNotExistException("frequency does not exist.");
                    }
                    
                    checklist.put("headingApproved", false);
                    checklist.put("contentApproved", false);
                    checklist.put("photographsSelected", false);
                    checklist.put("durationFrequencySet", false);
                    checklist.put("readyToPublish", false);
                    checklist.put("published", false);
                    checklist.put("campaignStarted", false);
                    checklist.put("campaignBoosted", false);
                    checklist.put("emailed", false);
                    checklist.put("completed", false);
                }
                break;
                case DataUtil.PROMOTION_GOOGLE_ADS: {
                    if (!promotion.containsKey("adLink")) {
                        throw new DoesNotExistException("adLink does not exist.");
                    }
                    checklist.put("contentApproved", false);
                    checklist.put("photographsSelected", false);
                    checklist.put("conversionTrackingSet", false);
                    checklist.put("keywordTargetingSet", false);
                    checklist.put("readyToPublish", false);
                    checklist.put("published", false);
                    checklist.put("campaignStarted", false);
                    checklist.put("emailed", false);
                    checklist.put("soldStatusUpdated", false);
                    checklist.put("googleReviewIncluded", false);
                    checklist.put("campaignEnded", false);
                }
                break;
                default:
                    throw new InvalidInputException("Invalid Promotion Type. Promotion Type : " + promotionType);
            }

//            checklist.put("comment", false);
            promotion.put("checklist", checklist);
            
            if (promotion.containsKey("adContent")) {
                JsonObject adContent = promotion.getJsonObject("adContent");
                if (adContent != null) {
                    if (adContent.containsKey("attachments")) {
                        JsonArray attachments = adContent.getJsonArray("attachments");
                        if (attachments != null) {
                            for (int i = 0; i < attachments.size(); i++) {
                                JsonObject document = attachments.getJsonObject(i);
                                String documentId = InputValidatorUtil.validateStringProperty("Document Id", document.getString("documentId"));
                                if (!daoDocument.isExistsById(documentId)) {
                                    throw new DoesNotExistException("Document Id does not exist in attachments. Document Id : " + documentId);
                                }
                            }
                        }
                    }
                    
                }
            }
            
            if (promotion.containsKey("finalAdImages")) {
                JsonArray finalAdImages = promotion.getJsonArray("finalAdImages");
                if (finalAdImages != null) {
                    for (int i = 0; i < finalAdImages.size(); i++) {
                        JsonObject document = finalAdImages.getJsonObject(i);
                        String documentId = InputValidatorUtil.validateStringProperty("Document Id", document.getString("documentId"));
                        if (!daoDocument.isExistsById(documentId)) {
                            throw new DoesNotExistException("Document Id does not exist in finalAdImage. Document Id : " + documentId);
                        }
                    }
                }
            }
            
            String promotionId = daoPromotion.createPromotion(pid, promotion);
            if (promotionPlan.getStatus().equals(DataUtil.STATUS_PENDING)) {
                daoPromotion.updatePromotionPlanStatus(promotionPlanId, DataUtil.STATUS_INPROGRESS);
                daoPromotion.updatePropertyPromotionPlanStatus(pid, DataUtil.STATUS_INPROGRESS);
            }
            
            return daoPromotion.getPromotion(pid, promotionId);
            
        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * Update Promotion
     *
     * @param pid
     * @param promotion
     * @return Promotion details
     * @throws CustomException
     */
    @Override
    public com.google.gson.JsonObject updatePromotion(String pid, JsonObject promotion) throws CustomException {
        
        daoProperty = daoFactory.getPropertyDAO();
        IDAOPromotion daoPromotion = daoFactory.getPromotionDAO();
        IDAODocument daoDocument = daoFactory.getDocumentDAO();
        try {
            
            if (promotion == null) {
                throw new InvalidInputException("Invalid input data");
            }
            
            pid = InputValidatorUtil.validateStringProperty("Pid", pid);
            
            if (!daoProperty.isExistsById(pid)) {
                throw new DoesNotExistException("Pid does not exist. pid : " + pid);
            }
            
            String promotionPlanId = promotion.getString("promotionPlanId");
            promotionPlanId = InputValidatorUtil.validateStringProperty("promotionPlanId", promotionPlanId);
            
            if (!daoPromotion.isExistsByPromotionPlanId(promotionPlanId)) {
                throw new DoesNotExistException("PromotionPlan does not exist. promotionPlanId : " + promotionPlanId);
            }
            
            String promotionId = promotion.getString("promotionId");
            promotionId = InputValidatorUtil.validateStringProperty("promotionId", promotionId);
            
            if (!daoPromotion.isExistsByPromotionId(pid, promotionId)) {
                throw new DoesNotExistException("promotionId does not exist. promotionId : " + promotionId);
            }

            //com.google.gson.JsonObject currentPromotion = daoPromotion.getPromotion(pid, promotionId);
            String promotionType = promotion.getString("promotionType");
            promotionType = InputValidatorUtil.validateStringProperty("Promotion Type", promotionType);
            
            if (!promotion.containsKey("designCost")) {
                throw new DoesNotExistException("designCost does not exist.");
            }
            if (!promotion.containsKey("publisingCost")) {
                throw new DoesNotExistException("publisingCost does not exist.");
            }

            /*
            if (promotion.containsKey("checklist")) {
                promotion.remove("checklist");
            }
            JsonObject checklist = new JsonObject();

            switch (promotionType) {
                case DataUtil.PROMOTION_PAPER_ADVERTISEMENT: {
                    if (!promotion.containsKey("paperName")) {
                        throw new DoesNotExistException("paperName does not exist.");
                    }
                    if (!promotion.containsKey("durationWeeks")) {
                        throw new DoesNotExistException("duration does not exist.");
                    }
                    if (!promotion.containsKey("adSchedule")) {
                        throw new DoesNotExistException("ad Schedule does not exist.");
                    }
                    if (!promotion.containsKey("adSize")) {
                        throw new DoesNotExistException("adSize does not exist.");
                    }

                    JsonArray advertisedWeeks = new JsonArray();
                    for (int i = 0; i < promotion.getInteger("durationWeeks"); i++) {
                        advertisedWeeks.add(false);
                    }
                    checklist.put("contentApproved", false);
                    checklist.put("artworkPrepared", false);
                    checklist.put("emailed", false);
                    checklist.put("readyToPublish", false);
                    checklist.put("advertisedWeeks", advertisedWeeks);
                    checklist.put("completed", false);

                }
                break;

                case DataUtil.PROMOTION_WEBSITE_ADVERTISEMENT: {

                    if (!promotion.containsKey("siteName")) {
                        throw new DoesNotExistException("siteName does not exist.");
                    }
                    if (!promotion.containsKey("adLink")) {
                        throw new DoesNotExistException("adLink does not exist.");
                    }
                    checklist.put("headingApproved", false);
                    checklist.put("contentApproved", false);
                    checklist.put("photographsSelected", false);
                    checklist.put("readyToPublish", false);
                    checklist.put("published", false);
                    checklist.put("emailed", false);
                    checklist.put("removeRequired", false);
                    checklist.put("adRemoved", false);

                }
                break;

                case DataUtil.PROMOTION_SOCIAL_MEDIA: {
                    if (!promotion.containsKey("platformName")) {
                        throw new DoesNotExistException("platformName does not exist.");
                    }
                    if (!promotion.containsKey("duration")) {
                        throw new DoesNotExistException("duration does not exist.");
                    }
                    if (!promotion.containsKey("frequency")) {
                        throw new DoesNotExistException("frequency does not exist.");
                    }
                    if (!promotion.containsKey("demographics")) {
                        throw new DoesNotExistException("demographics does not exist.");
                    }
                    if (!promotion.containsKey("socialMediaFrequency")) {
                        throw new DoesNotExistException("socialMediaFrequency does not exist.");
                    }
                    if (!promotion.containsKey("adLink")) {
                        throw new DoesNotExistException("adLink does not exist.");
                    }

                    checklist.put("budgetChecked", false);
                    checklist.put("duratinDefined", false);
                    checklist.put("FrequencySet", false);
                    checklist.put("demographicsDecided", false);
                    checklist.put("contentApproved", false);
                    checklist.put("photographsSelected", false);
                    checklist.put("artworkApproved", false);
                    checklist.put("readyToPost", false);
                    checklist.put("Posted", false);
                    checklist.put("campaignStarted", false);
                    checklist.put("emailed", false);
                    checklist.put("adRemoved", false);
                }
                break;
                case DataUtil.PROMOTION_ONSITE_SIGN_BOARD: {
                    if (!promotion.containsKey("boardNumber")) {
                        throw new DoesNotExistException("boardNumber does not exist.");
                    }
                    if (!promotion.containsKey("adSize")) {
                        throw new DoesNotExistException("adSize does not exist.");
                    }

                    checklist.put("siteInspected", false);
                    checklist.put("measurementsTaken", false);
                    checklist.put("numberAndSizeDecided", false);
                    checklist.put("wordingApproved", false);
                    checklist.put("artworkApproved", false);
                    checklist.put("quotationApproved", false);
                    checklist.put("readyToPublish", false);
                    checklist.put("orderGiven", false);
                    checklist.put("installed", false);
                    checklist.put("emailed", false);
                    checklist.put("boardsRemoved", false);
                    checklist.put("completed", false);
                    checklist.put("weatherResistantMaterialConsidered", false);
                    checklist.put("StandardsComplied", false);
                    checklist.put("linesEvaluated", false);
                }
                break;

                case DataUtil.PROMOTION_BROCHURE: {
                    if (!promotion.containsKey("adSize")) {
                        throw new DoesNotExistException("adSize does not exist.");
                    }
                    if (!promotion.containsKey("destributionMethod")) {
                        throw new DoesNotExistException("destributionMethod does not exist.");
                    }
                    if (!promotion.containsKey("targetAudience")) {
                        throw new DoesNotExistException("targetAudience does not exist.");
                    }
                    if (!promotion.containsKey("quantity")) {
                        throw new DoesNotExistException("quantity does not exist.");
                    }

                    checklist.put("targetedAudienceDecided", false);
                    checklist.put("quantityDecided", false);
                    checklist.put("quotationCalled", false);
                    checklist.put("contentApproved", false);
                    checklist.put("photographsSelected", false);
                    checklist.put("artworkApproved", false);
                    checklist.put("readyToPublish", false);
                    checklist.put("orderGiven", false);
                    checklist.put("distributionPlanFinished", false);
                    checklist.put("distributionStarted", false);
                    checklist.put("ownersInformed", false);
                    checklist.put("completed", false);
                }
                break;

                case DataUtil.PROMOTION_E_FLYER: {
                    if (!promotion.containsKey("adSchedule")) {
                        throw new DoesNotExistException("adSchedule does not exist.");
                    }
                    if (!promotion.containsKey("publishTime")) {
                        throw new DoesNotExistException("publishTime does not exist.");
                    }
                    if (!promotion.containsKey("carrier")) {
                        throw new DoesNotExistException("carrier does not exist.");
                    }
                    if (!promotion.containsKey("adLink")) {
                        throw new DoesNotExistException("adLink does not exist.");
                    }
                    JsonArray carrier = promotion.getJsonArray("carrier");

                    JsonArray carrierDecided = new JsonArray();
                    for (int i = 0; i < carrier.size(); i++) {
                        carrierDecided.add(false);
                    }

                    checklist.put("adScheduled", false);
                    checklist.put("quotationCalled", false);
                    checklist.put("carrierDecided", carrierDecided);
                    checklist.put("wordingApproved", false);
                    checklist.put("photographsSelected", false);
                    checklist.put("artworkApproved", false);
                    checklist.put("readyToPublish", false);
                    checklist.put("published", false);
                    checklist.put("paidAndConfirmed", false);
                    checklist.put("emailed", false);
                    checklist.put("campaignEnded", false);
                }
                break;
                case DataUtil.PROMOTION_WEBSITE_ADVERTISEMENT_PROMOTIONS: {
                    if (!promotion.containsKey("siteName")) {
                        throw new DoesNotExistException("siteName does not exist.");
                    }
                    if (!promotion.containsKey("duration")) {
                        throw new DoesNotExistException("duration does not exist.");
                    }
                    if (!promotion.containsKey("frequency")) {
                        throw new DoesNotExistException("frequency does not exist.");
                    }

                    checklist.put("headingApproved", false);
                    checklist.put("contentApproved", false);
                    checklist.put("photographsSelected", false);
                    checklist.put("durationFrequencySet", false);
                    checklist.put("readyToPublish", false);
                    checklist.put("published", false);
                    checklist.put("campaignStarted", false);
                    checklist.put("campaignBoosted", false);
                    checklist.put("emailed", false);
                    checklist.put("completed", false);
                }
                break;
                case DataUtil.PROMOTION_GOOGLE_ADS: {
                    if (!promotion.containsKey("adLink")) {
                        throw new DoesNotExistException("adLink does not exist.");
                    }
                    checklist.put("contentApproved", false);
                    checklist.put("photographsSelected", false);
                    checklist.put("conversionTrackingSet", false);
                    checklist.put("keywordTargetingSet", false);
                    checklist.put("readyToPublish", false);
                    checklist.put("published", false);
                    checklist.put("campaignStarted", false);
                    checklist.put("emailed", false);
                    checklist.put("soldStatusUpdated", false);
                    checklist.put("googleReviewIncluded", false);
                    checklist.put("campaignEnded", false);
                }
                break;
                default:
                    throw new InvalidInputException("Invalid Promotion Type. Promotion Type : " + promotionType);
            }*/
            if (promotion.containsKey("adContent")) {
                JsonObject adContent = promotion.getJsonObject("adContent");
                if (adContent != null) {
                    if (adContent.containsKey("attachments")) {
                        JsonArray attachments = adContent.getJsonArray("attachments");
                        if (attachments != null) {
                            for (int i = 0; i < attachments.size(); i++) {
                                JsonObject document = attachments.getJsonObject(i);
                                String documentId = InputValidatorUtil.validateStringProperty("Document Id", document.getString("documentId"));
                                if (!daoDocument.isExistsById(documentId)) {
                                    throw new DoesNotExistException("Document Id does not exist in attachments. Document Id : " + documentId);
                                }
                            }
                        }
                    }
                    
                }
            }
            
            if (promotion.containsKey("finalAdImages")) {
                JsonArray finalAdImages = promotion.getJsonArray("finalAdImages");
                if (finalAdImages != null) {
                    for (int i = 0; i < finalAdImages.size(); i++) {
                        JsonObject document = finalAdImages.getJsonObject(i);
                        String documentId = InputValidatorUtil.validateStringProperty("Document Id", document.getString("documentId"));
                        if (!daoDocument.isExistsById(documentId)) {
                            throw new DoesNotExistException("Document Id does not exist in finalAdImage. Document Id : " + documentId);
                        }
                    }
                }
            }
            
            com.google.gson.JsonObject currentPromotion = daoPromotion.getPromotion(pid, promotionId);
            
            com.google.gson.JsonObject currentChecklist = currentPromotion.getAsJsonObject("checklist");
            
            JsonObject checklist = new JsonObject(gson.toJson(currentChecklist));
            
            promotion.put("checklist", checklist);
            
            daoPromotion.updatePromotion(pid, promotion);
            
            return daoPromotion.getPromotion(pid, promotionId);
            
        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * get Promotion details
     *
     * @param pid
     * @param promotionId
     * @return property details
     * @throws CustomException
     */
    @Override
    public com.google.gson.JsonObject getPromotion(String pid, String promotionId) throws CustomException {
        
        daoProperty = daoFactory.getPropertyDAO();
        IDAOPromotion daoPromotion = daoFactory.getPromotionDAO();
        try {
            
            pid = InputValidatorUtil.validateStringProperty("Pid", pid);
            
            if (!daoProperty.isExistsById(pid)) {
                throw new DoesNotExistException("Pid does not exist. pid : " + pid);
            }
            
            promotionId = InputValidatorUtil.validateStringProperty("promotionId", promotionId);
            
            if (!daoPromotion.isExistsByPromotionId(pid, promotionId)) {
                throw new DoesNotExistException("promotionId does not exist. promotionId : " + promotionId);
            }
            
            return daoPromotion.getPromotion(pid, promotionId);
            
        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * delete Promotion
     *
     * @param pid
     * @param promotionId
     * @throws CustomException
     */
    @Override
    public void deletePromotion(String pid, String promotionId) throws CustomException {
        
        daoProperty = daoFactory.getPropertyDAO();
        IDAOPromotion daoPromotion = daoFactory.getPromotionDAO();
        try {
            
            pid = InputValidatorUtil.validateStringProperty("Pid", pid);
            
            if (!daoProperty.isExistsById(pid)) {
                throw new DoesNotExistException("Pid does not exist. pid : " + pid);
            }
            
            promotionId = InputValidatorUtil.validateStringProperty("promotionId", promotionId);
            
            if (!daoPromotion.isExistsByPromotionId(pid, promotionId)) {
                throw new DoesNotExistException("promotionId does not exist. promotionId : " + promotionId);
            }
            
            com.google.gson.JsonObject currentPromotion = daoPromotion.getPromotion(pid, promotionId);
            
            daoPromotion.deletePromotion(pid, promotionId);

            //addToCommunicationTrailByPromotion(pid, promotionId, currentPromotion.getString("promotionType"), "Promo item deleted.", DataUtil.STATUS_PUBLISHED, 0);
        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }

    /**
     * get Promotion list
     *
     * @param pid
     * @return property list
     * @throws CustomException
     */
    @Override
    public com.google.gson.JsonArray promotionList(String pid) throws CustomException {
        
        daoProperty = daoFactory.getPropertyDAO();
        IDAOPromotion daoPromotion = daoFactory.getPromotionDAO();
        try {
            
            pid = InputValidatorUtil.validateStringProperty("Pid", pid);
            
            if (!daoProperty.isExistsById(pid)) {
                throw new DoesNotExistException("Pid does not exist. pid : " + pid);
            }
            
            return daoPromotion.promotionList(pid);
            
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
     * get promotion count
     *
     * @param pid
     * @return promotion count
     * @throws CustomException
     */
    @Override
    public DOListCountResult promotionCount(String pid) throws CustomException {
        
        daoProperty = daoFactory.getPropertyDAO();
        IDAOPromotion daoPromotion = daoFactory.getPromotionDAO();
        
        DOListCountResult countResult = new DOListCountResult();
        try {
            pid = InputValidatorUtil.validateStringProperty("Pid", pid);
            
            if (!daoProperty.isExistsById(pid)) {
                throw new DoesNotExistException("Pid does not exist. pid : " + pid);
            }
            countResult.setCount(daoPromotion.promotionCount(pid));
            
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
     * get Closest location details
     *
     * @param request
     * @return property details
     * @throws CustomException
     */
    @Override
    public DOAgent getClosestLocation(JsonObject request) throws CustomException {
        
        daoProperty = daoFactory.getPropertyDAO();
        try {
            
            if (request == null) {
                throw new InvalidInputException("Invalid input data");
            }
            
            String propertyClass = InputValidatorUtil.validateStringProperty("Property Class", request.getString("propertyClass")).toUpperCase();
            
            String transactionType = InputValidatorUtil.validateStringProperty("Transaction Type", request.getString("transactionType")).toUpperCase();
            
            if (!propertyClass.equals(DataUtil.PROPERTY_CLASS_APARTMENT) && !propertyClass.equals(DataUtil.PROPERTY_CLASS_LAND) && !propertyClass.equals(DataUtil.PROPERTY_CLASS_HOUSE) && !propertyClass.equals(DataUtil.PROPERTY_CLASS_COMMERCIAL_PROPERTY)) {
                throw new InvalidInputException("Invalid Property Class.");
            }
            
            if (!transactionType.equals(DataUtil.TRANSACTION_TYPE_SELL) && !transactionType.equals(DataUtil.TRANSACTION_TYPE_RENT)) {
                throw new InvalidInputException("Invalid Transaction Type.");
            }
            if (!request.containsKey("categories")) {
                throw new InvalidInputException("Invalid categories.");
            }
            
            JsonArray category = request.getJsonArray("categories");
            
            if (category == null) {
                throw new InvalidInputException("Invalid categories.");
            }
            
            String dsDivision = InputValidatorUtil.validateStringProperty("dsDivision", request.getString("dsDivision"));
            String district = InputValidatorUtil.validateStringProperty("district", request.getString("district"));
            String province = InputValidatorUtil.validateStringProperty("province", request.getString("province"));
            double price = request.getDouble("price");
            
            return daoProperty.getClosestAgent(propertyClass, transactionType, province, district, dsDivision, price, category.encode());
            
        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }
    
    @Override
    public ArrayList<DOBuyer> buyerList(String pid) throws CustomException {
        
        daoProperty = daoFactory.getPropertyDAO();
        try {
            
            pid = InputValidatorUtil.validateStringProperty("Pid", pid);
            
            if (!daoProperty.isExistsById(pid)) {
                throw new DoesNotExistException("Pid does not exist. pid : " + pid);
            }
            
            return daoProperty.buyerList(pid);
            
        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }
    
    @Override
    public JsonObject getProperty(String pid) throws CustomException {
        daoProperty = daoFactory.getPropertyDAO();
        IDAOApartmentUnit daoApartment = daoFactory.getApartmentUnitDAO();
        IDAOHouse daoHouse = daoFactory.getHouseDAO();
        IDAOLand daoLand = daoFactory.getLandDAO();
        try {
            
            pid = InputValidatorUtil.validateStringProperty("Pid", pid);
            
            DOProperty property = daoProperty.getProperty(pid);
            
            if (property == null) {
                throw new DoesNotExistException("Pid does not exist. Pid : " + pid);
            }
            
            JsonObject result = new JsonObject();
            switch (property.getPropertyClass()) {
                case DataUtil.PROPERTY_CLASS_APARTMENT: {
                    result = new JsonObject(gson.toJson(daoApartment.get(pid)));
                    break;
                }
                case DataUtil.PROPERTY_CLASS_HOUSE:
                    result = new JsonObject(gson.toJson(daoHouse.get(pid)));
                    break;
                case DataUtil.PROPERTY_CLASS_LAND:
                    result = new JsonObject(gson.toJson(daoLand.get(pid)));
                    break;
                case DataUtil.PROPERTY_CLASS_COMMERCIAL_PROPERTY:
                    throw new NotImplementedException();
//                    break;
                default:
                //throw new InvalidInputException("Invalid property class. Property Class : " + buyerRequirement.getPropertyClass());
            }
            
            return result;
            
        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }
    
    @Override
    public void promotionChecklist(String pid, String promotionId, JsonArray jsonArray) throws CustomException {
        daoProperty = daoFactory.getPropertyDAO();
        IDAOPromotion daoPromotion = daoFactory.getPromotionDAO();
        //JsonObject data
        try {
            
            pid = InputValidatorUtil.validateStringProperty("Pid", pid);
            promotionId = InputValidatorUtil.validateStringProperty("promotionId", promotionId);
            
            if (!daoProperty.isExistsById(pid)) {
                throw new DoesNotExistException("Pid does not exist. pid : " + pid);
            }
            
            if (!daoPromotion.isExistsByPromotionId(pid, promotionId)) {
                throw new DoesNotExistException("promotionId does not exist. promotionId : " + promotionId);
            }
            
            com.google.gson.JsonObject promotion = daoPromotion.getPromotion(pid, promotionId);
            
            com.google.gson.JsonObject checklist = promotion.getAsJsonObject("checklist");
            boolean hasChange = false;
            for (int i = 0; i < jsonArray.size(); i++) {
                JsonObject data = jsonArray.getJsonObject(i);
                
                if (!data.containsKey("key")) {
                    throw new DoesNotExistException("key does not exist.");
                }
                if (!data.containsKey("value")) {
                    throw new DoesNotExistException("value does not exist.");
                }
                if (!data.containsKey("index")) {
                    throw new DoesNotExistException("index does not exist.");
                }
                
                String key = InputValidatorUtil.validateStringProperty("key", data.getString("key"));
                boolean value = data.getBoolean("value");
                int index = data.getInteger("index");
                
                if (checklist.has(key)) {
                    JsonElement jsonElement = checklist.get(key);
                    if (index == 0) {
                        if (jsonElement.isJsonPrimitive()) {
                            boolean v = jsonElement.getAsBoolean();
                            if (value != v) {
                                checklist.remove(key);
                                checklist.addProperty(key, value);
                                hasChange = true;
                            }
                        } else {
                            throw new InvalidInputException("Invalid key or index.");
                        }
                        
                    } else {
                        if (jsonElement.isJsonArray()) {
                            com.google.gson.JsonArray vList = jsonElement.getAsJsonArray();
                            if (index <= vList.size()) {
                                boolean v = vList.get(index - 1).getAsBoolean();
                                if (value != v) {
                                    vList.set(index - 1, new JsonPrimitive(value));
                                    hasChange = true;
                                }
                            } else {
                                throw new InvalidInputException("Invalid index.");
                            }
                        } else {
                            throw new InvalidInputException("Invalid key or index.");
                        }
                        
                    }
                } else {
                    throw new InvalidInputException("Invalid key. key : " + key);
                }
            }
            
            if (hasChange) {
                promotion.remove("checklist");
                promotion.add("checklist", checklist);
                daoPromotion.updatePromotion(pid, new JsonObject(gson.toJson(promotion)));
            }
            
        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }
    
    @Override
    public void publishPromotion(String pid, String promotionId) throws CustomException {
//        daoProperty = daoFactory.getPropertyDAO();
//        IDAOPromotion daoPromotion = daoFactory.getPromotionDAO();
//        try {
//
//            pid = InputValidatorUtil.validateStringProperty("Pid", pid);
//
//            if (!daoProperty.isExistsById(pid)) {
//                throw new DoesNotExistException("Pid does not exist. pid : " + pid);
//            }
//
//            promotionId = InputValidatorUtil.validateStringProperty("promotionId", promotionId);
//
//            if (!daoPromotion.isExistsByPromotionId(pid, promotionId)) {
//                throw new DoesNotExistException("promotionId does not exist. promotionId : " + promotionId);
//            }
//
//            JsonObject currentPromotion = daoPromotion.getPromotion(pid, promotionId);
//            if (!currentPromotion.getString("status").equals(DataUtil.STATUS_IN_PROGRESS)) {
//                throw new InvalidInputException("Action not allowed in current status.");
//            }
//
//            double publisingCost = currentPromotion.getDouble("publisingCost", 0.0);
//            //double designCost = currentPromotion.getDouble("designCost", 0.0);
//            //double totalCost = publisingCost + designCost;
//            long actionAt = 0;
//            if (currentPromotion.containsKey("publishDate")) {
//                actionAt = currentPromotion.getLong("publishDate");
//            } else {
//                actionAt = Instant.now().getEpochSecond();
//            }
//
//            daoPromotion.publishPromotion(pid, promotionId);
//
//            double totalCost = daoPromotion.getPromotionTotalCost(pid);
//
//            String comment = "Advertiesment published. Cost: " + publisingCost + " Total Cost: " + totalCost;
//
//            addToCommunicationTrailByPromotion(pid, promotionId, currentPromotion.getString("promotionType"), comment, DataUtil.STATUS_PUBLISHED, actionAt);
//
//        } catch (CustomException ex) {
//            logger.error(ex.getMessage());
//            throw ex;
//        } catch (Exception ex) {
//            logger.error(ex.getMessage());
//            throw new UnknownException(ex.getMessage());
//        }
    }
    
    @Override
    public void republishPromotionData(String pid, JsonObject promotion) throws CustomException {
//        daoProperty = daoFactory.getPropertyDAO();
//        IDAOPromotion daoPromotion = daoFactory.getPromotionDAO();
//
//        try {
//
//            pid = InputValidatorUtil.validateStringProperty("Pid", pid);
//
//            if (!daoProperty.isExistsById(pid)) {
//                throw new DoesNotExistException("Pid does not exist. pid : " + pid);
//            }
//
//            String promotionId = InputValidatorUtil.validateStringProperty("promotionId", promotion.getString("promotionId"));
//
//            if (!daoPromotion.isExistsByPromotionId(pid, promotionId)) {
//                throw new DoesNotExistException("promotionId does not exist. promotionId : " + promotionId);
//            }
//
//            com.google.gson.JsonObject currentPromotion = daoPromotion.getPromotion(pid, promotionId);
//            if (currentPromotion.getString("status").equals(DataUtil.STATUS_PLANNING) || currentPromotion.getString("status").equals(DataUtil.STATUS_REPUBLISH_IN_PROGRESS)) {
//                throw new InvalidInputException("Action not allowed in current status.");
//            }
//            daoPromotion.republishPromotionData(promotion);
//
//        } catch (CustomException ex) {
//            logger.error(ex.getMessage());
//            throw ex;
//        } catch (Exception ex) {
//            logger.error(ex.getMessage());
//            throw new UnknownException(ex.getMessage());
//        }
    }
    
    @Override
    public void republishPromotion(String pid, String promotionId) throws CustomException {
//        daoProperty = daoFactory.getPropertyDAO();
//        IDAOPromotion daoPromotion = daoFactory.getPromotionDAO();
//
//        try {
//
//            pid = InputValidatorUtil.validateStringProperty("Pid", pid);
//
//            if (!daoProperty.isExistsById(pid)) {
//                throw new DoesNotExistException("Pid does not exist. pid : " + pid);
//            }
//
//            promotionId = InputValidatorUtil.validateStringProperty("promotionId", promotionId);
//
//            if (!daoPromotion.isExistsByPromotionId(pid, promotionId)) {
//                throw new DoesNotExistException("promotionId does not exist. promotionId : " + promotionId);
//            }
//
//            JsonObject currentPromotion = daoPromotion.getPromotion(pid, promotionId);
//            if (!currentPromotion.getString("status").equals(DataUtil.STATUS_REPUBLISH_IN_PROGRESS)) {
//                throw new InvalidInputException("Action not allowed in current status.");
//            }
//
//            JsonArray republish = currentPromotion.getJsonArray("republish");
//            double publisingCost = 0;
//            long actionAt = 0;
//            if (republish != null && !republish.isEmpty()) {
//                int size = republish.size();
//                JsonObject promotion = republish.getJsonObject(size - 1);
//                publisingCost = promotion.getDouble("publisingCost", 0.0);
//                //actionAt = promotion.getLong("republishDate");
//                if (promotion.containsKey("publishDate")) {
//                    actionAt = promotion.getLong("publishDate");
//                } else {
//                    actionAt = Instant.now().getEpochSecond();
//                }
//            }
//
//            //double currentPublisingCost = currentPromotion.getDouble("publisingCost", 0.0);
//            //double currentDesignCost = currentPromotion.getDouble("designCost", 0.0);
//            //double currentRepublishCost = currentPromotion.getDouble("republishCost", 0.0);
//            // double totalCost = publisingCost + currentPublisingCost + currentDesignCost + currentRepublishCost;
//            daoPromotion.republishPromotion(pid, promotionId);
//
//            double totalCost = daoPromotion.getPromotionTotalCost(pid);
//            String comment = "Advertisement  Re-published. Cost: " + publisingCost + " Total Cost: " + totalCost;
//
//            addToCommunicationTrailByPromotion(pid, promotionId, currentPromotion.getString("promotionType"), comment, DataUtil.STATUS_REPUBLISHED, actionAt);
//
//        } catch (CustomException ex) {
//            logger.error(ex.getMessage());
//            throw ex;
//        } catch (Exception ex) {
//            logger.error(ex.getMessage());
//            throw new UnknownException(ex.getMessage());
//        }
    }
    
    private void addToCommunicationTrailByPromotion(String pid, String promotionId, String promotionType, String comment, String state, long actionAt) throws CustomException {
        IDAOCommunicationTrail daoCommunicationTrail = daoFactory.getCommunicationTrailDAO();
        DOCommunicationTrail communicationTrail = new DOCommunicationTrail();
        communicationTrail.setPropertyId(pid);
        communicationTrail.setOwnerId("System");
        communicationTrail.setType(DataUtil.PROMOTION);
        communicationTrail.setAction(state);
        communicationTrail.setComment(comment);
        communicationTrail.setOwnerName(promotionType);
        communicationTrail.setActionAt(actionAt);
        communicationTrail.setReferenceId(promotionId);
        daoCommunicationTrail.create(communicationTrail);
    }
    
    @Override
    public JsonObject propertyClone(String userId, String pid, long availableAt) throws CustomException {
        daoProperty = daoFactory.getPropertyDAO();
        IDAOApartmentUnit daoApartment = daoFactory.getApartmentUnitDAO();
        IDAOHouse daoHouse = daoFactory.getHouseDAO();
        IDAOLand daoLand = daoFactory.getLandDAO();
        try {
            
            pid = InputValidatorUtil.validateStringProperty("Pid", pid);
            
            DOProperty property = daoProperty.getProperty(pid);
            
            if (property == null) {
                throw new DoesNotExistException("Pid does not exist. Pid : " + pid);
            }
            String propertyId = getClonePropertyId(property.getPropertyId());
            //ArrayList<DOPredefinedDocument> predefinedDocuments = daoProperty.predefinedDocumentListByClassAndType(property.getPropertyClass(), property.getRentOrSell());
            JsonObject result = new JsonObject();
            String id = "";
            int noOfBathrooms = 0;
            int noOfRooms = 0;
            switch (property.getPropertyClass()) {
                case DataUtil.PROPERTY_CLASS_APARTMENT:
                    DOApartmentUnit apartmentUnit = daoApartment.get(pid);
                    apartmentUnit.setPropertyId(propertyId);
                    apartmentUnit.setAvailableAt(availableAt);
                    apartmentUnit.setStatus(DataUtil.STATUS_READY_TO_SELL);
                    id = daoApartment.create(userId, apartmentUnit, null);
                    result = new JsonObject(gson.toJson(daoApartment.get(id)));
                    break;
                case DataUtil.PROPERTY_CLASS_HOUSE:
                    DOHouse house = daoHouse.get(pid);
                    house.setPropertyId(propertyId);
                    house.setAvailableAt(availableAt);
                    for (DOHouseFloor floor : house.getFloors()) {
                        noOfBathrooms += floor.getNoOfAttachedBathrooms();
                        noOfRooms += floor.getNoOfBedRooms();
                    }
                    house.setStatus(DataUtil.STATUS_READY_TO_SELL);
                    id = daoHouse.create(userId, house, null, noOfRooms, noOfBathrooms);
                    result = new JsonObject(gson.toJson(daoHouse.get(id)));
                    break;
                case DataUtil.PROPERTY_CLASS_LAND:
                    DOLand land = daoLand.get(pid);
                    land.setPropertyId(propertyId);
                    land.setAvailableAt(availableAt);
                    land.setStatus(DataUtil.STATUS_READY_TO_SELL);
                    id = daoLand.create(userId, land, null);
                    result = new JsonObject(gson.toJson(daoLand.get(id)));
                    break;
                case DataUtil.PROPERTY_CLASS_COMMERCIAL_PROPERTY:
                    throw new NotImplementedException();
                default:
                    throw new InvalidInputException("Invalid property class.");
            }
            
            return result;
            
        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }
    
    private String getClonePropertyId(String propertyId) throws CustomException {
        
        String pValue = "";
        String[] propertyData = propertyId.split("-");
        int value = 0;
        boolean isExists = true;
        if (propertyData.length > 1) {
            try {
                value = Integer.parseInt(propertyData[1]);
                value++;
                pValue = propertyData[0];
            } catch (Exception e) {
                throw new InvalidInputException("Invalid property Id.");
            }
        } else {
            value++;
            pValue = propertyId;
        }
        propertyId = pValue + "-" + value;
        
        while (isExists) {
            isExists = daoProperty.isExistsByPropertyId(propertyId);
            if (isExists) {
                value++;
                propertyId = pValue + "-" + value;
            } else {
                break;
            }
        }
        
        return propertyId;
    }
    
    @Override
    public DOTask createTask(DOTask task) throws CustomException {
        daoProperty = daoFactory.getPropertyDAO();
        
        String prefix = "";
        
        try {
            
            if (task == null) {
                throw new InvalidInputException("Invalid input request");
            }
            
            String pid = InputValidatorUtil.validateStringProperty("Pid", task.getPid());
            if (!daoProperty.isExistsById(pid)) {
                throw new DoesNotExistException("Pid does not exist. pid : " + pid);
                
            }            
            task.setPid(pid);
            if (task.getParentTaskId() != null && !task.getParentTaskId().isEmpty()) {
                String parentPid = InputValidatorUtil.validateStringProperty("Parent Pid", task.getParentTaskId());
                if (!daoProperty.isTaskExistsById(parentPid)) {
                    throw new DoesNotExistException("Parent Task Id does not exist. taskId : " + parentPid);
                } else {
                    
                   
                    DOTask parentTask = daoProperty.getTask(parentPid);
                    prefix = parentTask.getTid() + "-";
                    String tid = prefix + (parentTask.getSubTasks().size() + 1);
                    task.setTid(tid);
                    
                }
                task.setParentTaskId(parentPid);
                
            } else {
                prefix = DataUtil.PREFIX_TASK;               
                String tid = DAOIDGenerator.getId("task", prefix, DataUtil.FORMAT_5);
                task.setTid(tid);
            }
            
            String taskName = InputValidatorUtil.validateStringProperty("Task Name", task.getTaskName());
            task.setTaskName(taskName);
            
            String taskAssignor = InputValidatorUtil.validateStringProperty("Task Assignor", task.getTaskAssignor());
            task.setTaskAssignor(taskAssignor);
            
            String taskAssignee = InputValidatorUtil.validateStringProperty("Task Assignee", task.getTaskAssignee());
            task.setTaskAssignee(taskAssignee);
            
            String taskId = daoProperty.createTask(task);
            
            return daoProperty.getTask(taskId);
            
        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }
    
    @Override
    public DOTask updateTask(DOTask task) throws CustomException {
        daoProperty = daoFactory.getPropertyDAO();
        
        try {
            
            if (task == null) {
                throw new InvalidInputException("Invalid input request");
            }
            String taskId = InputValidatorUtil.validateStringProperty("Task Id", task.getTaskId());
            if (!daoProperty.isTaskExistsById(taskId)) {
                throw new DoesNotExistException("Task Id does not exist. Task Id : " + taskId);
            }
            task.setTaskId(taskId);
            
            String pid = InputValidatorUtil.validateStringProperty("Pid", task.getPid());
            if (!daoProperty.isExistsById(pid)) {
                throw new DoesNotExistException("Pid does not exist. pid : " + pid);
            }
            task.setPid(pid);
            String taskName = InputValidatorUtil.validateStringProperty("Task Name", task.getTaskName());
            task.setTaskName(taskName);
            
            String taskAssignor = InputValidatorUtil.validateStringProperty("Task Assignor", task.getTaskAssignor());
            task.setTaskAssignor(taskAssignor);
            
            String taskAssignee = InputValidatorUtil.validateStringProperty("Task Assignee", task.getTaskAssignee());
            task.setTaskAssignee(taskAssignee);
            
            String Id = daoProperty.updateTask(task);
            
            return daoProperty.getTask(Id);
            
        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }
    
    @Override
    public DOTask getTask(String id) throws CustomException {
        daoProperty = daoFactory.getPropertyDAO();
        
        try {
            
            String taskId = InputValidatorUtil.validateStringProperty("Task Id", id);
            if (!daoProperty.isTaskExistsById(taskId)) {
                throw new DoesNotExistException("Task Id does not exist. Task Id : " + taskId);
            }
            
            return daoProperty.getTask(taskId);
            
        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }
    
    @Override
    public void deleteTask(String id) throws CustomException {
        daoProperty = daoFactory.getPropertyDAO();
        try {
            id = InputValidatorUtil.validateStringProperty("Task Id", id);
            
            if (!daoProperty.isTaskExistsById(id)) {
                throw new DoesNotExistException("Task Id does not exist. Task Id : " + id);
            }
            
            daoProperty.deleteTask(id);
            
        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }
    
    @Override
    public ArrayList<DOTask> taskList(int skip, int limit, List<DOPropertyFilter> filterData, ArrayList<String> orderFields, boolean isDescending) throws CustomException {
        
        daoProperty = daoFactory.getPropertyDAO();
        try {
            
            if (skip <= 0) {
                skip = 0;
            }
            if (limit <= 0) {
                limit = 20;
            }
            
            return daoProperty.getTaskList(skip, limit, filterData, orderFields, isDescending);
            
        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }
    
    @Override
    public DOListCountResult taskCount(List<DOPropertyFilter> filterData) throws CustomException {
        
        daoProperty = daoFactory.getPropertyDAO();
        DOListCountResult countResult = new DOListCountResult();
        try {
            
            countResult.setCount(daoProperty.getTaskCount(filterData));
            
            return countResult;
            
        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }
    
    public DOStaffTaskLabel createTaskLabel(DOStaffTaskLabel staffTaskLabel) throws CustomException {
        daoProperty = daoFactory.getPropertyDAO();
        IDAOStaff daoStaff = daoFactory.getStaffDAO();
        IDAOAgent daoAgent = daoFactory.getAgentDAO();
        
        try {
            
            if (staffTaskLabel == null) {
                throw new InvalidInputException("Invalid input request");
            }
            
            String staffId = InputValidatorUtil.validateStringProperty("Staff Id", staffTaskLabel.getStaffId());
            if (!daoStaff.isExistsById(staffId) || !daoAgent.isExistsById(staffId)) {
                throw new DoesNotExistException("Staff ID does not exist. staffId : " + staffId);
            }
            if (daoProperty.isStaffTaskLabelStaffId(staffId)) {
                throw new AlreadyExistException(" Staff Lables alredy exist by Staff ID. staffId : " + staffId);
            }
            
            staffTaskLabel.setStaffId(staffId);
            
            String id = daoProperty.addStaffTaskLabel(staffTaskLabel);
            
            return daoProperty.getStaffTaskLabel(id);
            
        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }
    
    public DOStaffTaskLabel updateTaskLabel(DOStaffTaskLabel staffTaskLabel) throws CustomException {
        daoProperty = daoFactory.getPropertyDAO();
        IDAOStaff daoStaff = daoFactory.getStaffDAO();
        IDAOAgent daoAgent = daoFactory.getAgentDAO();
        
        try {
            
            if (staffTaskLabel == null) {
                throw new InvalidInputException("Invalid input request");
            }
            
            String staffId = InputValidatorUtil.validateStringProperty("Staff Id", staffTaskLabel.getStaffId());
            if (!daoStaff.isExistsById(staffId) && !daoAgent.isExistsById(staffId)) {
                throw new DoesNotExistException("Staff ID does not exist. staffId : " + staffId);
            }
            
            staffTaskLabel.setStaffId(staffId);
            String id = "";
            
            if (daoProperty.isStaffTaskLabelStaffId(staffId)) {
                id = daoProperty.updateStaffTaskLabel(staffTaskLabel);
                
            } else {
                id = daoProperty.addStaffTaskLabel(staffTaskLabel);
                
            }
            return daoProperty.getStaffTaskLabel(id);
            
        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }
    
    public DOStaffTaskLabel getTaskLabel(String id) throws CustomException {
        daoProperty = daoFactory.getPropertyDAO();
        IDAOStaff daoStaff = daoFactory.getStaffDAO();
        IDAOAgent daoAgent = daoFactory.getAgentDAO();
        
        try {
            
            String staffId = InputValidatorUtil.validateStringProperty("Staff Id", id);
            if (!daoStaff.isExistsById(staffId) && !daoAgent.isExistsById(staffId)) {
                throw new DoesNotExistException("Staff ID does not exist. staffId : " + staffId);
            }
            if (!daoProperty.isStaffTaskLabelStaffId(staffId)) {
                throw new DoesNotExistException(" Staff Lables does not exist by Staff ID. staffId : " + staffId);
            }
            
            return daoProperty.getStaffTaskLabel(staffId);
            
        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }
    
    public void deleteTaskLabel(String id) throws CustomException {
        daoProperty = daoFactory.getPropertyDAO();
        IDAOStaff daoStaff = daoFactory.getStaffDAO();
        IDAOAgent daoAgent = daoFactory.getAgentDAO();
        
        try {
            
            String staffId = InputValidatorUtil.validateStringProperty("Staff Id", id);
            if (!daoStaff.isExistsById(staffId) && !daoAgent.isExistsById(staffId)) {
                throw new DoesNotExistException("Staff ID does not exist. staffId : " + staffId);
            }
            if (!daoProperty.isStaffTaskLabelStaffId(staffId)) {
                throw new DoesNotExistException(" Staff Lables does not exist by Staff ID. staffId : " + staffId);
            }
            
            daoProperty.deleteStaffTaskLabel(staffId);
            
        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
        
    }
    
    public DOListCountResult taskLabelCount(ArrayList<DOPropertyFilter> filterData) throws CustomException {
        daoProperty = daoFactory.getPropertyDAO();
        DOListCountResult countResult = new DOListCountResult();
        try {
            
            countResult.setCount(daoProperty.getStaffTaskLabelCount());
            
            return countResult;
            
        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }
    
    public ArrayList<DOStaffTaskLabel> taskLabelList(int skip, int limit) throws CustomException {
        daoProperty = daoFactory.getPropertyDAO();
        try {
            
            if (skip <= 0) {
                skip = 0;
            }
            if (limit <= 0) {
                limit = 20;
            }
            
            return daoProperty.getStaffTaskLabelList(skip, limit);
            
        } catch (CustomException ex) {
            logger.error(ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            throw new UnknownException(ex.getMessage());
        }
    }
}
